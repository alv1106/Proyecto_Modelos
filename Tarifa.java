import java.time.LocalDateTime;

public interface Tarifa {
    boolean aplica(String tipoCliente, LocalDateTime inicioFuncion);
    int aplicar(int subtotal);
    String nombre();
}