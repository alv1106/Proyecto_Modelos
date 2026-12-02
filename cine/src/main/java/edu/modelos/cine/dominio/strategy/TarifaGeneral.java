package edu.modelos.cine.dominio.strategy;

public class TarifaGeneral implements Tarifa {

    @Override
    public double aplicar(double subtotal) {
        return subtotal;
    }

    @Override
    public String nombre() {
        return "general";
    }
}