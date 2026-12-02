package edu.modelos.cine.dominio.strategy;

public interface Tarifa {

    double aplicar(double subtotal);

    String nombre();

}