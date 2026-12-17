package com.ruraltracker.usuario;

import java.util.UUID;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final UsuarioRepository repositorio;

    public UsuarioService(UsuarioRepository repositorio) {
        this.repositorio = repositorio;
    }

    /** Devuelve el propietario dueño del token, creándolo en su primer acceso. */
    @Transactional
    public Usuario actual(Jwt jwt) {
        UUID authUserId = UUID.fromString(jwt.getSubject());
        repositorio.crearOActualizar(authUserId, jwt.getClaimAsString("email"));
        return repositorio.findByAuthUserId(authUserId).orElseThrow();
    }
}
