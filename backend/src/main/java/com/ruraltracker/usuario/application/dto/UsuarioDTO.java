package com.ruraltracker.usuario.application.dto;

import java.util.UUID;

/** Lo que se devuelve por la API. */
public record UsuarioDTO(UUID id, String email, String nombre) {
}
