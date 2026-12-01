package cine.src.main.java.edu.modelos.cine.dominio;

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