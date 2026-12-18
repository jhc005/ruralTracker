package com.ruraltracker.usuario.infrastructure.input;

import com.ruraltracker.usuario.application.dto.UsuarioDTO;
import com.ruraltracker.usuario.domain.inport.ObtenerUsuarioActualUseCase;
import com.ruraltracker.usuario.mapper.UsuarioMapper;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Adaptador de entrada: traduce la petición HTTP a una llamada al caso de uso. */
@RestController
@RequestMapping("/api/me")
public class UsuarioController {

    private final ObtenerUsuarioActualUseCase obtenerUsuarioActual;
    private final UsuarioMapper mapper;

    public UsuarioController(ObtenerUsuarioActualUseCase obtenerUsuarioActual, UsuarioMapper mapper) {
        this.obtenerUsuarioActual = obtenerUsuarioActual;
        this.mapper = mapper;
    }

    @GetMapping
    public UsuarioDTO yo(@AuthenticationPrincipal Jwt jwt) {
        var usuario = obtenerUsuarioActual.obtenerOCrear(UUID.fromString(jwt.getSubject()), jwt.getClaimAsString("email"));
        return mapper.toDto(usuario);
    }
}
