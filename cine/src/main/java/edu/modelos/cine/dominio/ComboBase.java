package cine.src.main.java.edu.modelos.cine.dominio;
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
