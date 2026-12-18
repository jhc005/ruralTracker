package com.ruraltracker.usuario.infrastructure.input;

import com.ruraltracker.usuario.application.dto.UsuarioDTO;
import com.ruraltracker.usuario.application.service.UsuarioService;
import com.ruraltracker.usuario.mapper.UsuarioMapper;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Adaptador de entrada: traduce la petición HTTP a una llamada al servicio. */
@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final UsuarioMapper mapper;

    @GetMapping
    public UsuarioDTO.Response yo(@AuthenticationPrincipal Jwt jwt) {
        var usuario = usuarioService.obtenerOCrear(UUID.fromString(jwt.getSubject()), jwt.getClaimAsString("email"));
        return mapper.toResponse(usuario);
    }
}
