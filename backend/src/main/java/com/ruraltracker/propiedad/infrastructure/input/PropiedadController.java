package com.ruraltracker.propiedad.infrastructure.input;

import com.ruraltracker.propiedad.application.dto.PropiedadDTO;
import com.ruraltracker.propiedad.application.service.PropiedadService;
import com.ruraltracker.propiedad.mapper.PropiedadMapper;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Adaptador de entrada: traduce HTTP a llamadas al servicio. */
@RestController
@RequestMapping("/api/propiedades")
@RequiredArgsConstructor
public class PropiedadController {

    private final PropiedadService propiedadService;
    private final PropiedadMapper mapper;

    @GetMapping
    public List<PropiedadDTO.Response> listar(@AuthenticationPrincipal Jwt jwt) {
        return propiedadService.listar(authUserId(jwt), email(jwt)).stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    public PropiedadDTO.Response obtener(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return mapper.toResponse(propiedadService.obtener(authUserId(jwt), email(jwt), id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PropiedadDTO.Response crear(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody PropiedadDTO.Request datos) {
        return mapper.toResponse(propiedadService.crear(authUserId(jwt), email(jwt), datos));
    }

    @PutMapping("/{id}")
    public PropiedadDTO.Response actualizar(
            @AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @Valid @RequestBody PropiedadDTO.Request datos) {
        return mapper.toResponse(propiedadService.actualizar(authUserId(jwt), email(jwt), id, datos));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        propiedadService.eliminar(authUserId(jwt), email(jwt), id);
    }

    private static UUID authUserId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }

    private static String email(Jwt jwt) {
        return jwt.getClaimAsString("email");
    }
}
