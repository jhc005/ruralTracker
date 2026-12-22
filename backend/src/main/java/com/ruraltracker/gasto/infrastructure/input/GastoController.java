package com.ruraltracker.gasto.infrastructure.input;

import com.ruraltracker.gasto.application.dto.GastoDTO;
import com.ruraltracker.gasto.application.service.GastoService;
import com.ruraltracker.gasto.mapper.GastoMapper;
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
@RequestMapping("/api/gastos")
@RequiredArgsConstructor
public class GastoController {

    private final GastoService gastoService;
    private final GastoMapper mapper;

    /** `desde` incluido y `hasta` excluido. */
    @GetMapping
    public List<GastoDTO.Response> listar(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return gastoService.listar(authUserId(jwt), email(jwt), desde, hasta).stream().map(mapper::toResponse).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GastoDTO.Response crear(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody GastoDTO.Request datos) {
        return mapper.toResponse(gastoService.crear(authUserId(jwt), email(jwt), datos));
    }

    @PutMapping("/{id}")
    public GastoDTO.Response actualizar(
            @AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @Valid @RequestBody GastoDTO.Request datos) {
        return mapper.toResponse(gastoService.actualizar(authUserId(jwt), email(jwt), id, datos));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        gastoService.eliminar(authUserId(jwt), email(jwt), id);
    }

    @GetMapping("/recurrentes")
    public List<GastoDTO.RecurrenteResponse> listarRecurrentes(@AuthenticationPrincipal Jwt jwt) {
        return gastoService.listarRecurrentes(authUserId(jwt), email(jwt)).stream().map(mapper::toResponse).toList();
    }

    @PostMapping("/recurrentes")
    @ResponseStatus(HttpStatus.CREATED)
    public GastoDTO.RecurrenteResponse crearRecurrente(
            @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody GastoDTO.RecurrenteRequest datos) {
        return mapper.toResponse(gastoService.crearRecurrente(authUserId(jwt), email(jwt), datos));
    }

    @PutMapping("/recurrentes/{id}")
    public GastoDTO.RecurrenteResponse actualizarRecurrente(
            @AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
            @Valid @RequestBody GastoDTO.RecurrenteRequest datos) {
        return mapper.toResponse(gastoService.actualizarRecurrente(authUserId(jwt), email(jwt), id, datos));
    }

    @DeleteMapping("/recurrentes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarRecurrente(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        gastoService.eliminarRecurrente(authUserId(jwt), email(jwt), id);
    }

    private static UUID authUserId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }

    private static String email(Jwt jwt) {
        return jwt.getClaimAsString("email");
    }
}
