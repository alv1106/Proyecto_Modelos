package cine.src.main.java.edu.modelos.cine.dominio;
// Interfaz propia: la que usa el dominio.
public interface PasarelaPago {
    boolean cobrar(String referencia, double monto);
}