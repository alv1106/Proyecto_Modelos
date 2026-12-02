package edu.modelos.cine.web.dto;

import edu.modelos.cine.dominio.Funcion;
import java.time.LocalDateTime;
import java.util.List;

public record FuncionResponse(
        String id,
        String pelicula,
        int duracionMinutos,
        int edadMinima,
        String sala,
        String categoriaSala,
        String formato,
        LocalDateTime inicio,
        List<String> sillasDisponibles) {

    public static FuncionResponse desde(Funcion funcion) {
        return new FuncionResponse(
                funcion.getId(),
                funcion.getPelicula().titulo(),
                funcion.getPelicula().duracionMinutos(),
                funcion.getPelicula().edadMinima(),
                funcion.getSala().getId(),
                funcion.getSala().categoria(),
                funcion.getFormato().nombre(),
                funcion.getInicio(),
                funcion.disponibles());
    }
}
