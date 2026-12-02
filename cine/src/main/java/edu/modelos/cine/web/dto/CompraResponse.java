package edu.modelos.cine.web.dto;

import edu.modelos.cine.dominio.Compra;
import java.util.List;

public record CompraResponse(
        String id,
        String idFuncion,
        String pelicula,
        List<String> sillas,
        String tarifa,
        String combos,
        double total,
        String estado,
        boolean pagada) {

    // Convierte la entidad del dominio en lo que se expone por la API.
    public static CompraResponse desde(Compra compra) {
        return new CompraResponse(
                compra.getId(),
                compra.getFuncion().getId(),
                compra.getFuncion().getPelicula().titulo(),
                compra.getSillas(),
                compra.nombreTarifa(),
                compra.descripcionCombos(),
                compra.calcularTotal(),
                compra.getEstado(),
                compra.estaPagada());
    }
}
