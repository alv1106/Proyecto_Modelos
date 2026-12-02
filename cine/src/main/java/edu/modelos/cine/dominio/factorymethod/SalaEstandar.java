package edu.modelos.cine.dominio.factorymethod;
// SalaEstandar.java

public class SalaEstandar extends Sala {
    public SalaEstandar(String id, int capacidad) {
        super(id, capacidad);
    }

    @Override
    public String categoria() {
        return "estandar";
    }

    @Override
    public String tipoSilla() {
        return "regular";
    }

    @Override
    public double recargo() {
        return 8000;
    }
}
