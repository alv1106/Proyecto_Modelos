package cine.src.main.java.edu.modelos.cine.dominio;

public class ComboPareja extends ExtraCombo {

    private static final double valor = 28000;

    public ComboPareja(Combo combo) {
        super(combo);
    }

    @Override
    public String descripcion() {
        return combo.descripcion() + " + Combo pareja";
    }

    @Override
    public double precio() {
        return combo.precio() + valor;
    }
}