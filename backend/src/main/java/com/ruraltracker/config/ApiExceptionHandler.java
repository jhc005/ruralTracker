package com.ruraltracker.config;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

/**
 * Los errores de la API llevan siempre un campo `message` con un texto que el frontend
 * puede enseñar tal cual. Solo se escriben aquí mensajes pensados para el usuario.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> estado(ResponseStatusException e) {
        String mensaje = e.getReason() == null ? "No se ha podido completar la operación" : e.getReason();
        return ResponseEntity.status(e.getStatusCode()).body(Map.of("message", mensaje));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> datosNoValidos(MethodArgumentNotValidException e) {
        String campo = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField()).findFirst().orElse(null);
        String mensaje = campo == null ? "Revisa los datos enviados" : "Revisa el campo «" + campo + "»";
        return ResponseEntity.badRequest().body(Map.of("message", mensaje));
    }
}
