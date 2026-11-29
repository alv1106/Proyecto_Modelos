public class Formato2D implements Formato {

    @Override
    public double aplicar(double precio) {
        return precio;
    }

    @Override
    public String nombre() {
        return "2D";
    }
}