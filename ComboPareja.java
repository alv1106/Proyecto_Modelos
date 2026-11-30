public class ComboPareja extends ExtraCombo {

    private static final double PRECIO = 28000.0;

    protected ComboPareja(Combo combo) {
        super(combo);
        // TODO Auto-generated constructor stub
    }

    @Override
    public String descripcion() {
        return combo.descripcion() + " + Combo pareja";
    }

    @Override
    public double precio() {
        return combo.precio() + PRECIO;
    }

}
