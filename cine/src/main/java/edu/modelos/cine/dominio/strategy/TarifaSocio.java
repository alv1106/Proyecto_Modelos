package edu.modelos.cine.dominio.strategy;

public class TarifaSocio implements Tarifa {

    @Override
    public double aplicar(double subtotal) {
        return subtotal * 0.80;
    }

    @Override
    public String nombre() {
        return "socio";
    }
}