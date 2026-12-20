package com.ruraltracker.huesped.infrastructure.input;

import com.ruraltracker.huesped.application.dto.HuespedDTO;
import com.ruraltracker.huesped.application.service.HuespedService;
import com.ruraltracker.huesped.mapper.HuespedMapper;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Adaptador de entrada: traduce HTTP a llamadas al servicio. */
@RestController
@RequestMapping("/api/huespedes")
@RequiredArgsConstructor
public class HuespedController {

    private final HuespedService huespedService;
    private final HuespedMapper mapper;

    /** Sin parámetro devuelve todos; con `q` filtra por nombre, email o DNI. */
    @GetMapping
    public List<HuespedDTO.Response> buscar(@AuthenticationPrincipal Jwt jwt, @RequestParam(required = false) String q) {
        return huespedService.buscar(authUserId(jwt), email(jwt), q).stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    public HuespedDTO.Response obtener(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return mapper.toResponse(huespedService.obtener(authUserId(jwt), email(jwt), id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HuespedDTO.Response crear(@AuthenticationPrincipal Jwt jwt, @RequestBody HuespedDTO.Request datos) {
        return mapper.toResponse(huespedService.crear(authUserId(jwt), email(jwt), datos));
    }

    @PutMapping("/{id}")
    public HuespedDTO.Response actualizar(
            @AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @RequestBody HuespedDTO.Request datos) {
        return mapper.toResponse(huespedService.actualizar(authUserId(jwt), email(jwt), id, datos));
    }

    private static UUID authUserId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }

    private static String email(Jwt jwt) {
        return jwt.getClaimAsString("email");
    }
}
