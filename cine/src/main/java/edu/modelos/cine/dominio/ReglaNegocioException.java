package cine.src.main.java.edu.modelos.cine.dominio;
// Una regla de negocio rechaza la accion. La capa web la vuelve un 409.
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}