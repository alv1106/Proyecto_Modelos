package edu.modelos.cine.web;

import edu.modelos.cine.dominio.ReglaNegocioException;
import edu.modelos.cine.web.dto.ErrorResponse;
import java.util.NoSuchElementException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

// Traduce las excepciones del dominio a codigos HTTP, asi el controller no tiene try/catch.
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Una regla de negocio rechazo la accion (silla ocupada, estado invalido, pago rechazado...)
    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<ErrorResponse> reglaNegocio(ReglaNegocioException e) {
        return responder(HttpStatus.CONFLICT, e.getMessage());
    }

    // Compra, funcion, pelicula o sala inexistente
    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ErrorResponse> noEncontrado(NoSuchElementException e) {
        return responder(HttpStatus.NOT_FOUND, e.getMessage());
    }

    // Datos invalidos: silla inexistente, combo o tipo de cliente desconocido, edad negativa...
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> datosInvalidos(IllegalArgumentException e) {
        return responder(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    // JSON mal formado o parametro con formato incorrecto (por ejemplo ?dia=hoy)
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErrorResponse> peticionInvalida(Exception e) {
        return responder(HttpStatus.BAD_REQUEST, "Peticion mal formada");
    }

    private ResponseEntity<ErrorResponse> responder(HttpStatus estado, String mensaje) {
        return ResponseEntity.status(estado)
                .body(new ErrorResponse(estado.value(), estado.getReasonPhrase(), mensaje));
    }
}
