package com.ruraltracker.reserva.infrastructure.input;

import com.ruraltracker.reserva.application.dto.ReservaDTO;
import com.ruraltracker.reserva.application.service.ReservaService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Adaptador de entrada: traduce HTTP a llamadas al servicio. */
@RestController
@RequestMapping("/api/reservas")
@RequiredArgsConstructor
public class ReservaController {

    private final ReservaService reservaService;

    /** Para el calendario: `desde` incluido y `hasta` excluido (p. ej. 2027-06-01 a 2027-07-01). */
    @GetMapping
    public List<ReservaDTO.Response> listar(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) UUID propiedadId) {
        return reservaService.listar(authUserId(jwt), email(jwt), desde, hasta, propiedadId);
    }

    @GetMapping("/{id}")
    public ReservaDTO.Response obtener(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return reservaService.obtener(authUserId(jwt), email(jwt), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservaDTO.Response crear(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ReservaDTO.Request datos) {
        return reservaService.crear(authUserId(jwt), email(jwt), datos);
    }

    @PutMapping("/{id}")
    public ReservaDTO.Response actualizar(
            @AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @Valid @RequestBody ReservaDTO.Request datos) {
        return reservaService.actualizar(authUserId(jwt), email(jwt), id, datos);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        reservaService.eliminar(authUserId(jwt), email(jwt), id);
    }

    private static UUID authUserId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }

    private static String email(Jwt jwt) {
        return jwt.getClaimAsString("email");
    }
}
