package edu.modelos.cine.dominio.adapter;

// Interfaz propia: la que usa el dominio.
public interface PasarelaPago {
    boolean cobrar(String referencia, double monto);
}