import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class App {

    public static void main(String[] args) {
        Cartelera cartelera = new Cartelera();

        cartelera.crearSala("estandar", "S1", 40);
        cartelera.crearSala("vip", "S2", 20);

        cartelera.agregarPelicula("P1", new Pelicula("Dune: Parte Dos", 166, 12));
        cartelera.agregarPelicula("P2", new Pelicula("El Padrino", 175, 17));

        cartelera.programarFuncion("F1", "P1", "S1", new Formato2D(), LocalDateTime.of(2026, 12, 1, 18, 0));
        cartelera.programarFuncion("F2", "P2", "S2", new Formato3D(), LocalDateTime.of(2026, 12, 2, 20, 30));

        // Orden de prioridad: primero promocion por dia, luego perfiles, y al final general.
        List<Tarifa> tarifas = List.of(
            new TarifaPorDia(DayOfWeek.WEDNESDAY),
            new TarifaEstudiante(),
            new TarifaSocio(),
            new TarifaGeneral()
        );

        Funcion f1 = cartelera.funcion("F1");
        f1.ocupar(List.of("A1", "A2"));

        System.out.println("=== FUNCIONES DEL MES ===");
        for (Funcion f : cartelera.listarFunciones()) {
            System.out.println(f.getId() + " - " + f.getPelicula().titulo() + " - " + f.getInicio());
        }

        System.out.println("\n=== SALA F1 ===");
        System.out.print(f1.mostrarSala());

        List<String> boletasF1 = List.of("B1", "B2", "B3");
        f1.ocupar(boletasF1);
        imprimirCobro(f1, boletasF1.size(), "estudiante", tarifas);

        Funcion f2 = cartelera.funcion("F2");
        List<String> boletasF2 = List.of("A1", "A2");
        f2.ocupar(boletasF2);
        imprimirCobro(f2, boletasF2.size(), "general", tarifas);
        imprimirCobro(f2, boletasF2.size(), "socio", tarifas);

        System.out.println("\n=== FUNCIONES 2026-12-02 ===");
        for (Funcion f : cartelera.listarFunciones(LocalDate.of(2026, 12, 2))) {
            System.out.println(f.getId() + " - " + f.getPelicula().titulo());
        }
    }

    private static void imprimirCobro(Funcion funcion, int cantidad, String tipoCliente, List<Tarifa> tarifas) {
        int subtotal = funcion.precioUnitario(10000) * cantidad;
        Tarifa elegida = resolverTarifa(tarifas, tipoCliente, funcion.getInicio());
        int total = elegida.aplicar(subtotal);
        System.out.printf(
            "Funcion %s | Cliente: %s | Tarifa: %s | Subtotal: $%d | Total: $%d%n",
            funcion.getId(), tipoCliente, elegida.nombre(), subtotal, total
        );
    }

    private static Tarifa resolverTarifa(List<Tarifa> tarifas, String tipoCliente, LocalDateTime inicio) {
        for (Tarifa tarifa : tarifas) {
            if (tarifa.aplica(tipoCliente, inicio)) {
                return tarifa;
            }
        }
        return new TarifaGeneral();
    }
}