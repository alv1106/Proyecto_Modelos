package edu.modelos.cine.dominio;

public interface Tarifa {

    double aplicar(double subtotal);

    String nombre();

}