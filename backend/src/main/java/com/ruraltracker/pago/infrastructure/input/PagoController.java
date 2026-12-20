package com.ruraltracker.pago.infrastructure.input;

import com.ruraltracker.pago.application.dto.PagoDTO;
import com.ruraltracker.pago.application.service.PagoService;
import com.ruraltracker.pago.mapper.PagoMapper;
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

/** Adaptador de entrada: los cobros cuelgan de su reserva. */
@RestController
@RequestMapping("/api/reservas/{reservaId}/pagos")
@RequiredArgsConstructor
public class PagoController {

    private final PagoService pagoService;
    private final PagoMapper mapper;

    @GetMapping
    public List<PagoDTO.Response> listar(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID reservaId) {
        return pagoService.listar(authUserId(jwt), email(jwt), reservaId).stream().map(mapper::toResponse).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PagoDTO.Response crear(
            @AuthenticationPrincipal Jwt jwt, @PathVariable UUID reservaId, @Valid @RequestBody PagoDTO.Request datos) {
        return mapper.toResponse(pagoService.crear(authUserId(jwt), email(jwt), reservaId, datos));
    }

    @PutMapping("/{id}")
    public PagoDTO.Response actualizar(
            @AuthenticationPrincipal Jwt jwt, @PathVariable UUID reservaId, @PathVariable UUID id,
            @Valid @RequestBody PagoDTO.Request datos) {
        return mapper.toResponse(pagoService.actualizar(authUserId(jwt), email(jwt), reservaId, id, datos));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID reservaId, @PathVariable UUID id) {
        pagoService.eliminar(authUserId(jwt), email(jwt), reservaId, id);
    }

    private static UUID authUserId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }

    private static String email(Jwt jwt) {
        return jwt.getClaimAsString("email");
    }
}
