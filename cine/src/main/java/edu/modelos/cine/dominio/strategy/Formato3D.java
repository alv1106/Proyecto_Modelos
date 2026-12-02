package edu.modelos.cine.dominio.strategy;

public class Formato3D implements Formato {

    @Override
    public double recargo() {
        return 2000;
    }

    @Override
    public String nombre() {
        return "3D";
    }
}