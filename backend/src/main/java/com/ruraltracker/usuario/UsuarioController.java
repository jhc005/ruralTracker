package com.ruraltracker.usuario;

import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me")
public class UsuarioController {

    public record UsuarioDto(UUID id, String email, String nombre) {
    }

    private final UsuarioService servicio;

    public UsuarioController(UsuarioService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public UsuarioDto yo(@AuthenticationPrincipal Jwt jwt) {
        Usuario u = servicio.actual(jwt);
        return new UsuarioDto(u.getId(), u.getEmail(), u.getNombre());
    }
}
