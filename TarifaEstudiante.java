import java.time.LocalDateTime;

public class TarifaEstudiante implements Tarifa {
    @Override public boolean aplica(String tipoCliente, LocalDateTime inicio) {
        return "estudiante".equals(tipoCliente);
    }
    @Override public int aplicar(int subtotal) { 
        return subtotal * 80 / 100; 
    }
    @Override public String nombre() { 
        return "estudiante"; 
    }
}