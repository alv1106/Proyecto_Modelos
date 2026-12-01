package cine.src.main.java.edu.modelos.cine.dominio;
public class TarifaPorDia implements Tarifa {

    @Override
    public double aplicar(double subtotal) {
        return subtotal * 0.50;
    }

    @Override
    public String nombre() {
        return "diadelcine";
    }
}