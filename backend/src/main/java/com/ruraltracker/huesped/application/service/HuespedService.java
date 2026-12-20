package com.ruraltracker.huesped.application.service;

import com.ruraltracker.huesped.application.dto.HuespedDTO;
import com.ruraltracker.huesped.domain.model.Huesped;
import com.ruraltracker.huesped.domain.outport.HuespedRepositoryPort;
import com.ruraltracker.usuario.application.service.UsuarioService;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Casos de uso de los huéspedes. Cada propietario solo ve los suyos. */
@Service
@RequiredArgsConstructor
public class HuespedService {

    private final HuespedRepositoryPort huespedPort;
    private final UsuarioService usuarioService;

    // ---- Para el controlador: identifican al propietario por su token ----

    @Transactional
    public List<Huesped> buscar(UUID authUserId, String email, String texto) {
        return huespedPort.buscar(usuarioId(authUserId, email), texto == null ? "" : texto.trim());
    }

    @Transactional
    public Huesped obtener(UUID authUserId, String email, UUID id) {
        return obtenerDeUsuario(usuarioId(authUserId, email), id);
    }

    @Transactional
    public Huesped crear(UUID authUserId, String email, HuespedDTO.Request datos) {
        return crearDeUsuario(usuarioId(authUserId, email), datos);
    }

    @Transactional
    public Huesped actualizar(UUID authUserId, String email, UUID id, HuespedDTO.Request datos) {
        return actualizarDeUsuario(usuarioId(authUserId, email), id, datos);
    }

    // ---- Para otros servicios que ya conocen al propietario (p. ej. el de reservas) ----

    @Transactional
    public Huesped obtenerDeUsuario(UUID usuarioId, UUID id) {
        return huespedPort.buscarPorId(id, usuarioId).orElseThrow(HuespedService::noEncontrado);
    }

    @Transactional
    public Huesped crearDeUsuario(UUID usuarioId, HuespedDTO.Request datos) {
        Huesped huesped = new Huesped();
        huesped.setUsuarioId(usuarioId);
        aplicar(huesped, datos);
        return huespedPort.guardar(huesped);
    }

    @Transactional
    public Huesped actualizarDeUsuario(UUID usuarioId, UUID id, HuespedDTO.Request datos) {
        Huesped huesped = obtenerDeUsuario(usuarioId, id);
        aplicar(huesped, datos);
        return huespedPort.guardar(huesped);
    }

    @Transactional
    public Map<UUID, Huesped> buscarPorIds(UUID usuarioId, Collection<UUID> ids) {
        if (ids.isEmpty()) return Map.of();
        return huespedPort.buscarPorIds(usuarioId, ids).stream()
                .collect(Collectors.toMap(Huesped::getId, Function.identity()));
    }

    private void aplicar(Huesped huesped, HuespedDTO.Request datos) {
        huesped.setNombre(limpiar(datos.getNombre()));
        huesped.setDni(limpiar(datos.getDni()));
        huesped.setEmail(limpiar(datos.getEmail()));
        huesped.setTelefono(limpiar(datos.getTelefono()));
        huesped.setLocalidad(limpiar(datos.getLocalidad()));
        huesped.setProvincia(limpiar(datos.getProvincia()));
        huesped.setPais(limpiar(datos.getPais()));
    }

    // Un texto en blanco se guarda como "sin valor"
    private static String limpiar(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }

    private UUID usuarioId(UUID authUserId, String email) {
        return usuarioService.obtenerOCrear(authUserId, email).getId();
    }

    // 404 también cuando es de otro propietario: no se revela que existe
    private static ResponseStatusException noEncontrado() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Huésped no encontrado");
    }
}
