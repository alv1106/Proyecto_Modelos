public class TarifaSocio implements Tarifa {

    @Override
    public double aplicar(double precio) {
        return precio * 0.90;
    }
}

