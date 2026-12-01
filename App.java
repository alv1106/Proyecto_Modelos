import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class App {

    public static void main(String[] args) {
        LocalDateTime ahora = LocalDateTime.of(2026, 12, 1, 15, 0);   // martes

        // Ensamblaje (en Spring lo hara la clase de configuracion)
        Cartelera cartelera = new Cartelera();
        Taquilla taquilla = new Taquilla(cartelera, DayOfWeek.TUESDAY, () -> ahora);
        CineAndes cine = new CineAndes(taquilla, new PasarelaPagoAdapter(new PasarelaExterna()));
        ResumenVentas resumen = new ResumenVentas();
        cine.suscribir(resumen);

        // Datos de ejemplo
        cartelera.crearSala("estandar", "S1", 20);
        cartelera.crearSala("vip", "S2", 20);
        cartelera.agregarPelicula("P1", new Pelicula("Dune", 150, 0));
        cartelera.agregarPelicula("P2", new Pelicula("Terrifier", 90, 18));
        cartelera.programarFuncion("F1", "P1", "S1", new Formato2D(), ahora.plusDays(1));
        cartelera.programarFuncion("F2", "P1", "S2", new Formato3D(), ahora.plusHours(3));
        cartelera.programarFuncion("F3", "P2", "S1", new Formato2D(), ahora.plusDays(1).plusHours(2));
        cartelera.programarFuncion("F4", "P1", "S1", new Formato2D(), ahora.plusMinutes(10));

        // Compras exitosas
        mostrar(cine.crearCompra("F1", List.of("A1", "A2"), List.of("crispetas", "gaseosa"), null, null));
        mostrar(cine.crearCompra("F1", List.of("a3"), List.of(), "estudiante", 20));
        mostrar(cine.crearCompra("F2", List.of("B1"), List.of(), "estudiante", null));

        // Errores
        intentar(() -> cine.crearCompra("F1", List.of("A1"), List.of(), null, null));
        intentar(() -> cine.crearCompra("F1", List.of("A4", "A5", "A6", "A7", "A8"), List.of(), null, null));
        intentar(() -> cine.crearCompra("F4", List.of("A5"), List.of(), null, null));
        intentar(() -> cine.crearCompra("F3", List.of("A1"), List.of(), null, 15));
        intentar(() -> cine.crearCompra("F3", List.of("A1"), List.of(), null, null));
        intentar(() -> cine.crearCompra("F1", List.of("A9"), List.of("pizza"), null, null));
        intentar(() -> cine.crearCompra("F1", List.of("Z9"), List.of(), null, null));

        System.out.println("---");
        intentar(() -> cine.pagar("C1"));
        System.out.println(cine.confirmar("C1").getEstado());
        intentar(() -> cine.confirmar("C1"));
        intentar(() -> cine.pagar("C1"));
        cine.confirmar("C2");
        System.out.println("pagada: " + cine.pagar("C2").estaPagada());
        intentar(() -> cine.pagar("C2"));
        cine.cancelar("C3");
        System.out.println(cine.compra("C3").getEstado()
                + ", B1 libre: " + cartelera.funcion("F2").estaLibre("B1"));
        intentar(() -> cine.confirmar("C3"));

        System.out.println("Resumen: " + resumen.getCompras() + " compras, "
                + resumen.getBoletas() + " boletas, $" + String.format("%.0f", resumen.getIngresos()));

        System.out.print("Funciones del 2 dic:");
        for (Funcion f : cartelera.listarFunciones(LocalDate.of(2026, 12, 2))) {
            System.out.print(" " + f.getId());
        }
        System.out.print("\nFunciones de hoy:");
        for (Funcion f : cartelera.listarFunciones(ahora.toLocalDate())) {
            System.out.print(" " + f.getId());
        }
        System.out.println();
    }

    private static void mostrar(Compra compra) {
        System.out.println(compra.getId() + " " + compra.getEstado() + " total $"
                + String.format("%.0f", compra.calcularTotal()) + " (" + compra.nombreTarifa() + ")");
    }

    private static void intentar(Runnable accion) {
        try {
            accion.run();
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}