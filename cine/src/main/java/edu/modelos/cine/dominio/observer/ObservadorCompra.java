package edu.modelos.cine.dominio.observer;

import edu.modelos.cine.dominio.builder.Compra;

public interface ObservadorCompra {
    void alCambiar(Compra compra, String evento);
}