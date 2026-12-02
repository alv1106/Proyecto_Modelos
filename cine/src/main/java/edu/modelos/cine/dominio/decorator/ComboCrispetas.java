package edu.modelos.cine.dominio.decorator;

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
