package edu.modelos.cine.dominio.strategy;

public class TarifaEstudiante implements Tarifa {

    @Override
    public double aplicar(double subtotal) {
        return subtotal * 0.90;
    }

    @Override
    public String nombre() {
        return "estudiante";
    }
}