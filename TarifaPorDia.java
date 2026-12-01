public class TarifaDiaDelCine implements Tarifa {

    @Override
    public double aplicar(double subtotal) {
        return subtotal * 0.50;
    }

    @Override
    public String nombre() {
        return "diadelcine";
    }
}