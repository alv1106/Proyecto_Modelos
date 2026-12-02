package edu.modelos.cine.web.dto;

import java.util.List;

// Cuerpo del POST /api/compras. Es un record para que Jackson lo deserialice sin getters/setters.
public record CrearCompraRequest(
        String idFuncion,
        List<String> sillas,
        List<String> combos,
        String tipoCliente,
        Integer edad) {
}
