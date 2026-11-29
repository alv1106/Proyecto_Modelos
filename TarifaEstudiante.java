public class TarifaEstudiante implements Tarifa {

    @Override
    public double aplicar(double precio) {
        return precio * 0.80;
    }
}