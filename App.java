public class App {
    public static void main(String[] args) {
        double precioBase = 15000;

        ConstruirSala fabricaEstandar = new ConstruirSalaEstandar();
        Sala sala1 = fabricaEstandar.crearSala("S-01", 80);
        Formato formato2D = new Formato2D();
        double total1 = formato2D.aplicar(precioBase) + sala1.recargo();

        System.out.println("Sala: " + sala1.getId()
                + " | Categoría: " + sala1.categoria()
                + " | Capacidad: " + sala1.getCapacidad()
                + " | Formato: " + formato2D.nombre()
                + " | Total: $" + total1);

        ConstruirSala fabricaVip = new ConstruirSalaVip();
        Sala sala2 = fabricaVip.crearSala("V-02", 30);
        Formato formato3D = new Formato3D();
        double total2 = formato3D.aplicar(precioBase) + sala2.recargo();

        System.out.println("Sala: " + sala2.getId()
                + " | Categoría: " + sala2.categoria()
                + " | Capacidad: " + sala2.getCapacidad()
                + " | Formato: " + formato3D.nombre()
                + " | Total: $" + total2);
    }
}