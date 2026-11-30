import java.time.LocalDateTime;

public class TarifaSocio implements Tarifa {
    @Override 
    public boolean aplica(String tipoCliente, LocalDateTime inicio) {
        return "socio".equals(tipoCliente);
    }
    @Override 
    public int aplicar(int subtotal) { 
        return subtotal * 90 / 100; 
    }
    @Override public String nombre() { 
        return "socio"; 
    }
}