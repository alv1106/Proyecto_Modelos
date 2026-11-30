import java.time.DayOfWeek;
import java.time.LocalDateTime;

public class TarifaPorDia implements Tarifa {
    private final DayOfWeek dia;
    public TarifaPorDia(DayOfWeek dia) { 
        this.dia = dia; 
    }

    @Override public boolean aplica(String tipoCliente, LocalDateTime inicio) {
        return inicio.getDayOfWeek() == dia;
    }
    @Override public int aplicar(int subtotal) { 
        return subtotal * 50 / 100; 
    }
    @Override public String nombre() { 
        return "diadelcine"; 
    }
}