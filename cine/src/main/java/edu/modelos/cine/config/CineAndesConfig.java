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

@Configuration
public class CineAndesConfig {

    // 1. Reloj del sistema. Vacio = hora real del equipo. Con valor = hora fija.
    @Bean
    public Supplier<LocalDateTime> reloj(@Value("${cine.fecha-hora:}") String fechaHora) {
        if (fechaHora.isBlank()) {
            return LocalDateTime::now;
        }
        LocalDateTime fija = LocalDateTime.parse(fechaHora);
        return () -> fija;
    }

    // 2. Cartelera con datos de ejemplo, programados RELATIVOS al reloj.
    @Bean
    public Cartelera cartelera(Supplier<LocalDateTime> reloj) {
        Cartelera cartelera = new Cartelera();
        LocalDateTime ahora = reloj.get();
        LocalDate manana = ahora.toLocalDate().plusDays(1);

        cartelera.crearSala("estandar", "E1", 100);
        cartelera.crearSala("estandar", "E2", 80);
        cartelera.crearSala("vip", "V1", 40);

        cartelera.agregarPelicula("P1", new Pelicula("Interestelar", 169, 12));
        cartelera.agregarPelicula("P2", new Pelicula("Avatar", 162, 12));
        cartelera.agregarPelicula("P3", new Pelicula("El Conjuro", 112, 18));

        cartelera.programarFuncion("F1", "P1", "E1", new Formato2D(), manana.atTime(14, 0));
        cartelera.programarFuncion("F2", "P2", "E2", new Formato3D(), manana.atTime(17, 0));
        cartelera.programarFuncion("F3", "P3", "V1", new Formato2D(), manana.atTime(19, 0));
        cartelera.programarFuncion("F4", "P1", "V1", new Formato3D(), manana.plusDays(1).atTime(20, 0));
        // Empieza en 10 minutos: siempre dentro de la ventana de cierre (venta cerrada)
        cartelera.programarFuncion("F5", "P1", "E1", new Formato2D(), ahora.plusMinutes(10));

        return cartelera;
    }

    // 3. Taquilla (fachada 1)
    @Bean
    public Taquilla taquilla(Cartelera cartelera, Supplier<LocalDateTime> reloj,
                             @Value("${cine.dia-especial:TUESDAY}") String diaEspecial) {
        return new Taquilla(cartelera, DayOfWeek.valueOf(diaEspecial.toUpperCase()), reloj);
    }

    // 4. Pasarela de pagos
    @Bean
    public PasarelaPago pasarelaPago(@Value("${cine.pasarela:externa}") String tipoPasarela) {
        if (tipoPasarela.equalsIgnoreCase("interna")) {
            return new PasarelaInterna();
        }
        if (tipoPasarela.equalsIgnoreCase("externa")) {
            return new PasarelaPagoAdapter(new PasarelaExterna());
        }
        throw new IllegalArgumentException("Pasarela no reconocida: " + tipoPasarela);
    }

    // 5. Resumen de ventas (bean compartido con el controlador)
    @Bean
    public ResumenVentas resumenVentas() {
        return new ResumenVentas();
    }

    // 6. Fachada 2 + suscripcion del Observer
    @Bean
    public CineAndes cineAndes(Taquilla taquilla, PasarelaPago pasarelaPago,
                               ResumenVentas resumenVentas) {
        CineAndes cine = new CineAndes(taquilla, pasarelaPago);
        cine.suscribir(resumenVentas);
        return cine;
    }
}