package cine.src.main.java.edu.modelos.cine.dominio;
public record Silla(char fila, int numero) {
    public String codigo() {
        return fila + Integer.toString(numero);
    }
}