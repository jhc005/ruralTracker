package com.ruraltracker.usuario.application.dto;

import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

public class UsuarioDTO {

    /** Lo que se devuelve por la API. */
    @Getter
    @Builder
    @AllArgsConstructor
    public static class Response {
        private final UUID id;
        private final String email;
        private final String nombre;
    }
}
