
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class App {

    public static void main(String[] args) {

        // 1. CONSTRUIR EL SISTEMA
        LocalDateTime ahora = LocalDateTime.of(2026, 12, 1, 15, 0);

        Cartelera cartelera = new Cartelera();

        Taquilla taquilla = new Taquilla(
                cartelera,
                DayOfWeek.TUESDAY,
                () -> ahora
        );

        PasarelaPago pasarela = new PasarelaPagoAdapter(
                new PasarelaExterna()
        );

        CineAndes cine = new CineAndes(taquilla, pasarela);

        // Observer: registrar el resumen de ventas
        ResumenVentas resumen = new ResumenVentas();
        cine.suscribir(resumen);


        // 2. REGISTRAR DATOS DEL CINE
        System.out.println("\n========== DATOS DEL CINE ==========");

        cartelera.crearSala("estandar", "S1", 20);
        cartelera.crearSala("vip", "S2", 20);

        cartelera.agregarPelicula(
                "P1",
                new Pelicula("Dune", 150, 0)
        );

        cartelera.agregarPelicula(
                "P2",
                new Pelicula("Terrifier", 90, 18)
        );

        cartelera.programarFuncion(
                "F1", "P1", "S1",
                new Formato2D(), ahora.plusDays(1)
        );

        cartelera.programarFuncion(
                "F2", "P1", "S2",
                new Formato3D(), ahora.plusHours(3)
        );

        cartelera.programarFuncion(
                "F3", "P2", "S1",
                new Formato2D(), ahora.plusDays(1).plusHours(2)
        );

        cartelera.programarFuncion(
                "F4", "P1", "S1",
                new Formato2D(), ahora.plusMinutes(10)
        );

        System.out.println("Salas, peliculas y funciones registradas.");


        // 3. CONSULTAR FUNCIONES
        System.out.println("\n========== FUNCIONES ==========");

        mostrarFunciones(cartelera.listarFunciones());


        // 4. CREAR COMPRAS
        System.out.println("\n========== CREACION DE COMPRAS ==========");

        Compra c1 = cine.crearCompra(
                "F1",
                List.of("A1", "A2"),
                List.of("crispetas", "gaseosa"),
                "general",
                null
        );

        mostrarCompra(c1);

        Compra c2 = cine.crearCompra(
                "F1",
                List.of("A3"),
                List.of(),
                "estudiante",
                20
        );

        mostrarCompra(c2);

        Compra c3 = cine.crearCompra(
                "F2",
                List.of("B1"),
                List.of(),
                "estudiante",
                null
        );

        mostrarCompra(c3);


        // 5. PROBAR VALIDACIONES
        System.out.println("\n========== PRUEBAS DE VALIDACIONES ==========");

        // Una silla ya está ocupada
        intentar(() -> cine.crearCompra(
                "F1", List.of("A1"), List.of(), "general", null
        ));

        // Supera el máximo de cuatro boletas
        intentar(() -> cine.crearCompra(
                "F1",
                List.of("A4", "A5", "A6", "A7", "A8"),
                List.of(), "general", null
        ));

        // La venta ya está cerrada
        intentar(() -> cine.crearCompra(
                "F4", List.of("A5"), List.of(), "general", null
        ));

        // Cliente menor de la edad mínima
        intentar(() -> cine.crearCompra(
                "F3", List.of("A1"), List.of(), "general", 15
        ));

        // No informa la edad para una película restringida
        intentar(() -> cine.crearCompra(
                "F3", List.of("A1"), List.of(), "general", null
        ));

        // Combo inexistente
        intentar(() -> cine.crearCompra(
                "F1", List.of("A9"), List.of("pizza"), "general", null
        ));

        // Silla que no existe
        intentar(() -> cine.crearCompra(
                "F1", List.of("Z9"), List.of(), "general", null
        ));


        // 6. CONFIRMAR Y PAGAR COMPRAS
        System.out.println("\n========== ESTADOS Y PAGOS ==========");

        // No se puede pagar una compra pendiente
        intentar(() -> cine.pagar(c1.getId()));

        // Confirmar la primera compra
        cine.confirmar(c1.getId());
        System.out.println("C1: " + cine.compra(c1.getId()).getEstado());

        // No se puede confirmar dos veces
        intentar(() -> cine.confirmar(c1.getId()));

        // La pasarela rechaza pagos superiores a $50.000
        intentar(() -> cine.pagar(c1.getId()));

        // Confirmar y pagar la segunda compra
        cine.confirmar(c2.getId());

        System.out.println(
                "C2 pagada: " + cine.pagar(c2.getId()).estaPagada()
        );

        // No se puede pagar dos veces
        intentar(() -> cine.pagar(c2.getId()));

        // 7. CANCELAR UNA COMPRA
        cine.cancelar(c3.getId());

        System.out.println(
                "C3: " + cine.compra(c3.getId()).getEstado()
        );

        System.out.println(
                "Silla B1 libre nuevamente: "
                + cartelera.funcion("F2").estaLibre("B1")
        );

        // No se puede confirmar una compra cancelada
        intentar(() -> cine.confirmar(c3.getId()));


        // 8. CONSULTAR RESUMEN DE VENTAS
        System.out.println("\n========== RESUMEN DE VENTAS ==========");

        System.out.println("Compras creadas: " + resumen.getCompras());
        System.out.println("Boletas activas: " + resumen.getBoletas());

        System.out.println(
                "Ingresos recibidos: $"
                + String.format("%.0f", resumen.getIngresos())
        );


        // 9. CONSULTAR FUNCIONES POR FECHA
        System.out.println("\n========== FUNCIONES POR FECHA ==========");

        LocalDate manana = ahora.toLocalDate().plusDays(1);

        System.out.println("Funciones del " + manana + ":");
        mostrarFunciones(cartelera.listarFunciones(manana));

        System.out.println("Funciones de hoy:");
        mostrarFunciones(cartelera.listarFunciones(ahora.toLocalDate()));
    }


    // Muestra la información básica de una compra
    private static void mostrarCompra(Compra compra) {

        System.out.println(
                compra.getId()
                + " | Estado: " + compra.getEstado()
                + " | Tarifa: " + compra.nombreTarifa()
                + " | Sillas: " + compra.getSillas()
                + " | Combos: " + compra.descripcionCombos()
                + " | Total: $" + String.format("%.0f", compra.calcularTotal())
        );
    }


    // Muestra las funciones de una lista
    private static void mostrarFunciones(List<Funcion> funciones) {

        for (Funcion funcion : funciones) {

            System.out.println(
                    funcion.getId()
                    + " | Pelicula: " + funcion.getPelicula().titulo()
                    + " | Sala: " + funcion.getSala().categoria()
                    + " | Formato: " + funcion.getFormato().nombre()
                    + " | Inicio: " + funcion.getInicio()
                    + " | Sillas disponibles: " + funcion.disponibles().size()
            );
        }
    }


    // Ejecuta una operación y muestra los errores sin detener el programa
    private static void intentar(Runnable accion) {

        try {
            accion.run();

        } catch (RuntimeException e) {

            System.out.println("Error: " + e.getMessage());
        }
    }
}
