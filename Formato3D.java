public class Formato3D implements Formato {

    @Override
    public double aplicar(double precio) {
        return precio + 5000;
    }

    @Override
    public String nombre() {
        return "3D";
    }
}