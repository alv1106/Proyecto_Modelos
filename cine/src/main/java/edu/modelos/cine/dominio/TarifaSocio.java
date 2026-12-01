package cine.src.main.java.edu.modelos.cine.dominio;
public class TarifaSocio implements Tarifa {

    @Override
    public double aplicar(double subtotal) {
        return subtotal * 0.80;
    }

    @Override
    public String nombre() {
        return "socio";
    }
}