public class ComboGaseosa extends ExtraCombo {

    private static final double PRECIO = 7000.0;

    protected ComboGaseosa(Combo combo) {
        super(combo);
    }

    @Override
    public String descripcion() {
        return combo.descripcion() + " + Gaseosa";
    }

    @Override
    public double precio() {
        return combo.precio() + PRECIO;
    }

}
