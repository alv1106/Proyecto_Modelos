public class TarifaGeneral implements Tarifa {

    @Override
    public double aplicar(double precio) {
        return precio;
    }
}