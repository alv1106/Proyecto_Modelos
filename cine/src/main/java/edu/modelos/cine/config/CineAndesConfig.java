package cine.src.main.java.edu.modelos.cine.config;

import cine.src.main.java.edu.modelos.cine.dominio.Cartelera;
import cine.src.main.java.edu.modelos.cine.dominio.CineAndes;
import cine.src.main.java.edu.modelos.cine.dominio.Formato2D;
import cine.src.main.java.edu.modelos.cine.dominio.Formato3D;
import cine.src.main.java.edu.modelos.cine.dominio.PasarelaExterna;
import cine.src.main.java.edu.modelos.cine.dominio.PasarelaInterna;
import cine.src.main.java.edu.modelos.cine.dominio.PasarelaPago;
import cine.src.main.java.edu.modelos.cine.dominio.PasarelaPagoAdapter;
import cine.src.main.java.edu.modelos.cine.dominio.Pelicula;
import cine.src.main.java.edu.modelos.cine.dominio.ResumenVentas;
import cine.src.main.java.edu.modelos.cine.dominio.Taquilla;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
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

}