package cine.src.main.java.edu.modelos.cine.dominio;

public class ComboCrispetas extends ExtraCombo {

    private static final double valor = 12000;

    public ComboCrispetas(Combo combo) {
        super(combo);
    }

    @Override
    public String descripcion() {
        return combo.descripcion() + " + Crispetas medianas";
    }

    @Override
    public double precio() {
        return combo.precio() + valor;
    }
}
