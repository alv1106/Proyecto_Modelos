package edu.modelos.cine.dominio.factorymethod;

public class ConstruirSalaEstandar extends ConstruirSala {
    @Override
    protected int capacidadMaxima() {
        return 100;
    }

    @Override
    protected Sala construirSala(String id, int capacidad) {
        return new SalaEstandar(id, capacidad);
    }
}