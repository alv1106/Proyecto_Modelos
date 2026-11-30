public class ComboCrispetas extends ExtraCombo {

    private static final double PRECIO = 12000.0;

    public ComboCrispetas(Combo combo) {
        super(combo);
    }

    @Override
    public String descripcion() {
        return combo.descripcion() + " + Crispetas medianas";
    }

    @Override
    public double precio() {
        return combo.precio() + PRECIO;
    }

}
