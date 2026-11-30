// SalaEstandar.java
public class SalaEstandar extends Sala {
    public SalaEstandar(String id, int capacidad) { 
        super(id, capacidad); 
    }
    @Override 
    public String categoria() {
        return "estandar"; 
    }
    @Override 
    public int recargo() { 
        return 8000; 
    }
}
