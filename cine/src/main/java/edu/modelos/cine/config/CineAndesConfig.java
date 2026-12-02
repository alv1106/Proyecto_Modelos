package edu.modelos.cine.config;

import edu.modelos.cine.dominio.Cartelera;
import edu.modelos.cine.dominio.CineAndes;
import edu.modelos.cine.dominio.Pelicula;
import edu.modelos.cine.dominio.Taquilla;
import edu.modelos.cine.dominio.adapter.PasarelaExterna;
import edu.modelos.cine.dominio.adapter.PasarelaInterna;
import edu.modelos.cine.dominio.adapter.PasarelaPago;
import edu.modelos.cine.dominio.adapter.PasarelaPagoAdapter;
import edu.modelos.cine.dominio.observer.ResumenVentas;
import edu.modelos.cine.dominio.strategy.Formato2D;
import edu.modelos.cine.dominio.strategy.Formato3D;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.function.Supplier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// ENSAMBLAJE: reemplaza al main de App.java. Crea y conecta los objetos del dominio.
// Cada decision (hora, pasarela, dia del cine) sale de application.properties.
//
// @Configuration: "esta clase es un libro de recetas para Spring".
// @Bean: "ejecuta este metodo una vez, guarda el objeto y entregaselo a quien lo pida".
@Configuration
public class CineAndesConfig {

    // 1. Crear la cartelera y cargar los datos iniciales
    @Bean
    public Cartelera cartelera() {

        Cartelera cartelera = new Cartelera();

        // Crear salas
        cartelera.crearSala("estandar", "E1", 100);
        cartelera.crearSala("estandar", "E2", 80);
        cartelera.crearSala("vip", "V1", 40);

        // Crear películas
        cartelera.agregarPelicula("P1",
                new Pelicula("Interestelar", 169, 12));

        cartelera.agregarPelicula("P2",
                new Pelicula("Avatar", 162, 12));

        cartelera.agregarPelicula("P3",
                new Pelicula("El Conjuro", 112, 18));

        // Programar funciones
        LocalDate manana = LocalDate.now().plusDays(1);

        cartelera.programarFuncion(
                "F1", "P1", "E1",
                new Formato2D(),
                manana.atTime(14, 0));

        cartelera.programarFuncion(
                "F2", "P2", "E2",
                new Formato3D(),
                manana.atTime(17, 0));

        cartelera.programarFuncion(
                "F3", "P3", "V1",
                new Formato2D(),
                manana.atTime(19, 0));

        cartelera.programarFuncion(
                "F4", "P1", "V1",
                new Formato3D(),
                manana.plusDays(1).atTime(20, 0));

        return cartelera;
    }

    // 2. Proporcionar el reloj del sistema
    @Bean
    public Supplier<LocalDateTime> reloj() {
        return LocalDateTime::now;
    }

    // 3. Crear la taquilla
    @Bean
    public Taquilla taquilla(
            Cartelera cartelera,
            Supplier<LocalDateTime> reloj,
            @Value("${cine.dia-especial:TUESDAY}") String diaEspecial) {

        return new Taquilla(
                cartelera,
                DayOfWeek.valueOf(diaEspecial.toUpperCase()),
                reloj);
    }

    // 4. Seleccionar la pasarela de pagos
    @Bean
    public PasarelaPago pasarelaPago(
            @Value("${cine.pasarela:externa}") String tipoPasarela) {

        if (tipoPasarela.equalsIgnoreCase("interna")) {
            return new PasarelaInterna();
        }

        if (tipoPasarela.equalsIgnoreCase("externa")) {
            return new PasarelaPagoAdapter(
                    new PasarelaExterna());
        }

        throw new IllegalArgumentException(
                "Pasarela no reconocida: " + tipoPasarela);
    }

    // 5. Crear el resumen de ventas
    @Bean
    public ResumenVentas resumenVentas() {
        return new ResumenVentas();
    }

    // 6. Construir el sistema principal
    @Bean
    public CineAndes cineAndes(
            Taquilla taquilla,
            PasarelaPago pasarelaPago,
            ResumenVentas resumenVentas) {

        CineAndes cine = new CineAndes(
                taquilla,
                pasarelaPago);

        cine.suscribir(resumenVentas);

        return cine;
    }
}
