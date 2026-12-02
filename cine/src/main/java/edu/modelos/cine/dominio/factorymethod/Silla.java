package edu.modelos.cine.dominio.factorymethod;

public record Silla(char fila, int numero) {
    public String codigo() {
        return fila + Integer.toString(numero);
    }
}