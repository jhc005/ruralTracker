package com.ruraltracker.gasto.application.service;

import com.ruraltracker.gasto.application.dto.GastoDTO;
import com.ruraltracker.gasto.domain.model.Gasto;
import com.ruraltracker.gasto.domain.model.GastoRecurrente;
import com.ruraltracker.gasto.domain.outport.GastoRepositoryPort;
import com.ruraltracker.propiedad.application.service.PropiedadService;
import com.ruraltracker.usuario.application.service.UsuarioService;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

/**
 * Casos de uso de los gastos, puntuales y recurrentes. Los de un recurrente se generan al
 * consultar, hasta el día de hoy; no hace falta ninguna tarea programada.
 */
@Service
@RequiredArgsConstructor
public class GastoService {

    private static final ZoneId ZONA = ZoneId.of("Europe/Madrid");

    private final GastoRepositoryPort gastoPort;
    private final PropiedadService propiedadService;
    private final UsuarioService usuarioService;

    @Transactional
    public List<Gasto> listar(UUID authUserId, String email, LocalDate desde, LocalDate hasta) {
        if (!hasta.isAfter(desde)) {
            throw invalido("La fecha final debe ser posterior a la inicial");
        }
        UUID usuarioId = usuarioId(authUserId, email);
        generarPendientes(usuarioId);
        return gastoPort.listar(usuarioId, desde, hasta);
    }

    @Transactional
    public Gasto crear(UUID authUserId, String email, GastoDTO.Request datos) {
        Gasto gasto = new Gasto();
        gasto.setUsuarioId(usuarioId(authUserId, email));
        aplicar(authUserId, email, gasto, datos);
        return gastoPort.guardar(gasto);
    }

    @Transactional
    public Gasto actualizar(UUID authUserId, String email, UUID id, GastoDTO.Request datos) {
        Gasto gasto = gastoPort.buscarPorId(id, usuarioId(authUserId, email))
                .orElseThrow(() -> noEncontrado("Gasto no encontrado"));
        aplicar(authUserId, email, gasto, datos);
        if (gasto.getRecurrenteId() != null
                && gastoPort.existeGeneradoEnFecha(gasto.getRecurrenteId(), gasto.getFecha(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese gasto recurrente ya tiene un apunte en esa fecha");
        }
        return gastoPort.guardar(gasto);
    }

    @Transactional
    public void eliminar(UUID authUserId, String email, UUID id) {
        UUID usuarioId = usuarioId(authUserId, email);
        gastoPort.buscarPorId(id, usuarioId).orElseThrow(() -> noEncontrado("Gasto no encontrado"));
        gastoPort.eliminar(id, usuarioId);
    }

    @Transactional
    public List<GastoRecurrente> listarRecurrentes(UUID authUserId, String email) {
        UUID usuarioId = usuarioId(authUserId, email);
        generarPendientes(usuarioId);
        return gastoPort.listarRecurrentes(usuarioId);
    }

    @Transactional
    public GastoRecurrente crearRecurrente(UUID authUserId, String email, GastoDTO.RecurrenteRequest datos) {
        GastoRecurrente recurrente = new GastoRecurrente();
        recurrente.setUsuarioId(usuarioId(authUserId, email));
        aplicar(authUserId, email, recurrente, datos);
        GastoRecurrente guardado = gastoPort.guardarRecurrente(recurrente);
        generar(guardado);
        return guardado;
    }

    /** Los cambios valen para los gastos que aún no se han generado; los ya apuntados no se tocan. */
    @Transactional
    public GastoRecurrente actualizarRecurrente(
            UUID authUserId, String email, UUID id, GastoDTO.RecurrenteRequest datos) {
        GastoRecurrente recurrente = buscarRecurrente(id, usuarioId(authUserId, email));
        generar(recurrente); // lo vencido se apunta con los datos antiguos
        boolean estabaPausado = !recurrente.isActivo();
        aplicar(authUserId, email, recurrente, datos);
        if (estabaPausado && recurrente.isActivo()) {
            // Al reactivarlo no se apuntan los periodos en los que estuvo pausado
            recurrente.setGeneradoHasta(hoy().minusDays(1));
        }
        GastoRecurrente guardado = gastoPort.guardarRecurrente(recurrente);
        generar(guardado);
        return guardado;
    }

    /** Quita la plantilla; los gastos ya apuntados se conservan. */
    @Transactional
    public void eliminarRecurrente(UUID authUserId, String email, UUID id) {
        UUID usuarioId = usuarioId(authUserId, email);
        buscarRecurrente(id, usuarioId);
        gastoPort.eliminarRecurrente(id, usuarioId);
    }

    private void generarPendientes(UUID usuarioId) {
        // Una consulta de solo lectura (una IA por /mcp) no apunta nada; lo hará la web
        if (TransactionSynchronizationManager.isCurrentTransactionReadOnly()) return;
        gastoPort.listarRecurrentes(usuarioId).forEach(this::generar);
    }

    private void generar(GastoRecurrente recurrente) {
        List<LocalDate> fechas = recurrente.fechasPendientes(hoy());
        if (fechas.isEmpty()) return;
        fechas.forEach(fecha -> gastoPort.generar(recurrente, fecha));
        recurrente.setGeneradoHasta(fechas.get(fechas.size() - 1));
        gastoPort.guardarRecurrente(recurrente);
    }

    private GastoRecurrente buscarRecurrente(UUID id, UUID usuarioId) {
        return gastoPort.buscarRecurrente(id, usuarioId)
                .orElseThrow(() -> noEncontrado("Gasto recurrente no encontrado"));
    }

    private void aplicar(UUID authUserId, String email, Gasto gasto, GastoDTO.Request datos) {
        comprobarCasa(authUserId, email, datos.getPropiedadId());
        gasto.setPropiedadId(datos.getPropiedadId());
        gasto.setCategoria(datos.getCategoria());
        gasto.setConcepto(datos.getConcepto().trim());
        gasto.setImporte(datos.getImporte());
        gasto.setFecha(datos.getFecha());
        gasto.setNotas(datos.getNotas() == null || datos.getNotas().isBlank() ? null : datos.getNotas().trim());
    }

    private void aplicar(UUID authUserId, String email, GastoRecurrente r, GastoDTO.RecurrenteRequest datos) {
        comprobarCasa(authUserId, email, datos.getPropiedadId());
        if (datos.getFechaFin() != null && datos.getFechaFin().isBefore(datos.getFechaInicio())) {
            throw invalido("La fecha de fin no puede ser anterior a la de inicio");
        }
        r.setPropiedadId(datos.getPropiedadId());
        r.setCategoria(datos.getCategoria());
        r.setConcepto(datos.getConcepto().trim());
        r.setImporte(datos.getImporte());
        r.setPeriodicidad(datos.getPeriodicidad());
        r.setFechaInicio(datos.getFechaInicio());
        r.setFechaFin(datos.getFechaFin());
        r.setActivo(datos.getActivo() == null || datos.getActivo());
    }

    // 404 si la casa no es del propietario
    private void comprobarCasa(UUID authUserId, String email, UUID propiedadId) {
        if (propiedadId != null) propiedadService.obtener(authUserId, email, propiedadId);
    }

    private UUID usuarioId(UUID authUserId, String email) {
        return usuarioService.obtenerOCrear(authUserId, email).getId();
    }

    private static LocalDate hoy() {
        return LocalDate.now(ZONA);
    }

    private static ResponseStatusException noEncontrado(String mensaje) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, mensaje);
    }

    private static ResponseStatusException invalido(String mensaje) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensaje);
    }
}
