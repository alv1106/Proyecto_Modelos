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

        cartelera.programarFuncion("F1", "P1", "S1", new Formato2D(), LocalDateTime.of(2026, 11, 30, 18, 0));
        cartelera.programarFuncion("F2", "P2", "S2", new Formato3D(), LocalDateTime.of(2026, 11, 30, 20, 30));

        Funcion f1 = cartelera.funcion("F1");
        f1.ocupar(List.of("A1", "A2"));
        f1.liberar(List.of("A2"));

        System.out.println("=== FUNCIONES DEL DIA ===");
        for (Funcion f : cartelera.listarFunciones(LocalDate.of(2026, 11, 30))) {
            System.out.println(f.getId() + " - " + f.getPelicula().titulo() + " - " + f.getInicio());
        }

        System.out.println("\n=== SALA F1 ===");
        System.out.print(f1.mostrarSala());
        System.out.println("Disponibles: " + f1.disponibles());

        List<String> boletas = List.of("B1", "B2", "B3");
        f1.ocupar(boletas);
        System.out.println("Total estudiante (3 sillas): $" + calcularTotal(f1, new TarifaEstudiante(), boletas.size()));

        Funcion f2 = cartelera.funcion("F2");
        System.out.println("Total VIP 3D general (2 sillas): $" + calcularTotal(f2, new TarifaGeneral(), 2));
        System.out.println("Total VIP 3D por dia (2 sillas): $" + calcularTotal(f2, new TarifaPorDia(), 2));
    }

    private static double calcularTotal(Funcion funcion, Tarifa tarifa, int cantidad) {
        double unitarioConTarifa = tarifa.aplicar(funcion.precioUnitario(10000));
        return unitarioConTarifa * cantidad;
    }
}