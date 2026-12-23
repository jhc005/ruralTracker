package com.ruraltracker.config;

import java.util.UUID;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

/** Propietario que está usando una herramienta MCP, sacado del token de la petición. */
public record UsuarioMcp(UUID authUserId, String email) {

    public static UsuarioMcp actual() {
        Jwt jwt = (Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return new UsuarioMcp(UUID.fromString(jwt.getSubject()), jwt.getClaimAsString("email"));
    }
}
