package edu.modelos.cine.web.dto;

import edu.modelos.cine.dominio.observer.ResumenVentas;

public record ResumenResponse(int compras, int boletas, double ingresos) {

    public static ResumenResponse desde(ResumenVentas resumen) {
        return new ResumenResponse(resumen.getCompras(), resumen.getBoletas(), resumen.getIngresos());
    }
}
