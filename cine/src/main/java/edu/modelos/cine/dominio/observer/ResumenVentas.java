package edu.modelos.cine.dominio.observer;

import edu.modelos.cine.dominio.builder.Compra;

public class ResumenVentas implements ObservadorCompra {

    private int compras = 0;
    private int boletas = 0;
    private double ingresos = 0;

    @Override
    public void alCambiar(Compra compra, String evento) {
        if (evento.equals("creada")) {
            compras++;
            boletas += compra.getSillas().size();
        } else if (evento.equals("cancelada")) {
            boletas -= compra.getSillas().size();
        } else if (evento.equals("pagada")) {
            ingresos += compra.calcularTotal();
        }
    }

    public int getCompras() {
        return compras;
    }

    public int getBoletas() {
        return boletas;
    }

    public double getIngresos() {
        return ingresos;
    }
}