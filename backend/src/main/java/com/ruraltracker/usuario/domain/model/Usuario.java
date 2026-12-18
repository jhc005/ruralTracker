package com.ruraltracker.usuario.domain.model;

import java.util.UUID;

/** Propietario de las casas. Clase de dominio pura: sin Spring ni JPA. */
public record Usuario(UUID id, UUID authUserId, String email, String nombre) {
}
