import java.time.LocalDateTime;

// La de por defecto: aplica siempre, va de ultima en la lista.
public class TarifaGeneral implements Tarifa {
    @Override 
    public boolean aplica(String tipoCliente, LocalDateTime inicio) { 
        return true; 
    }
    @Override public int aplicar(int subtotal) { 
        return subtotal; 
    }
    @Override public String nombre() {
         return "general"; 
    }
}