package edu.modelos.cine.dominio.factorymethod;

public class ConstruirSalaVip extends ConstruirSala {
    @Override
    protected int capacidadMaxima() {
        return 40;
    }

    @Override
    protected Sala construirSala(String id, int capacidad) {
        return new SalaVip(id, capacidad);
    }
}