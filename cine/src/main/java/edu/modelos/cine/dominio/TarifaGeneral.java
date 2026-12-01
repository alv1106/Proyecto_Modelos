package cine.src.main.java.edu.modelos.cine.dominio;
public class TarifaGeneral implements Tarifa {

    @Override
    public double aplicar(double subtotal) {
        return subtotal;
    }

    @Override
    public String nombre() {
        return "general";
    }
}