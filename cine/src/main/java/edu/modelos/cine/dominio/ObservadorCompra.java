package edu.modelos.cine.dominio;

public interface ObservadorCompra {
    void alCambiar(Compra compra, String evento);
}