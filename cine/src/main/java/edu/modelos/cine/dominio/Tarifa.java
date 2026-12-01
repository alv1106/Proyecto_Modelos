package cine.src.main.java.edu.modelos.cine.dominio;
public interface Tarifa {

    double aplicar(double subtotal);
    String nombre();
    
}