package edu.modelos.cine.dominio.decorator;

public class ComboGaseosa extends ExtraCombo {

    private static final double valor = 7000;

    public ComboGaseosa(Combo combo) {
        super(combo);
    }

    @Override
    public String descripcion() {
        return combo.descripcion() + " + Gaseosa";
    }

    @Override
    public double precio() {
        return combo.precio() + valor;
    }
}