package edu.modelos.cine.web.dto;

// Formato unico de error para toda la API.
public record ErrorResponse(int status, String error, String mensaje) {
}
