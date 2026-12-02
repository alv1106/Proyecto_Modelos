package edu.modelos.cine.dominio.strategy;

public class Formato2D implements Formato {

    @Override
    public double recargo() {
        return 0;
    }

    @Override
    public String nombre() {
        return "2D";
    }
}