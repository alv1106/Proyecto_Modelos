package edu.modelos.cine.dominio.decorator;

public class ComboBase implements Combo{

    @Override
    public String descripcion() {
        return "Sin combos";
    }

    @Override
    public double precio() {
        return 0.0; 
    }

    
}
