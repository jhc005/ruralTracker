package com.ruraltracker.pago.application.service;

import com.ruraltracker.pago.application.dto.PagoDTO;
import com.ruraltracker.pago.domain.model.ConceptoPago;
import com.ruraltracker.pago.domain.model.Pago;
import com.ruraltracker.pago.domain.model.ResumenPagos;
import com.ruraltracker.pago.domain.outport.PagoRepositoryPort;
import com.ruraltracker.usuario.application.service.UsuarioService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Casos de uso de los cobros. Solo se tocan los de reservas del propio propietario. */
@Service
@RequiredArgsConstructor
public class PagoService {

    private final PagoRepositoryPort pagoPort;
    private final UsuarioService usuarioService;

    @Transactional
    public List<Pago> listar(UUID authUserId, String email, UUID reservaId) {
        comprobarReserva(authUserId, email, reservaId);
        return pagoPort.listarPorReserva(reservaId);
    }

    /** Dinero cobrado entre dos fechas (`hasta` excluido), sea cual sea la fecha de la estancia. */
    @Transactional
    public List<Pago> cobrosEntre(UUID authUserId, String email, LocalDate desde, LocalDate hasta, UUID propiedadId) {
        if (!hasta.isAfter(desde)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha final debe ser posterior a la inicial");
        }
        UUID usuarioId = usuarioService.obtenerOCrear(authUserId, email).getId();
        return pagoPort.listarCobrosDelUsuario(usuarioId, desde, hasta, propiedadId);
    }

    @Transactional
    public Pago crear(UUID authUserId, String email, UUID reservaId, PagoDTO.Request datos) {
        comprobarReserva(authUserId, email, reservaId);
        Pago pago = new Pago();
        pago.setReservaId(reservaId);
        aplicar(pago, datos);
        return pagoPort.guardar(pago);
    }

    @Transactional
    public Pago actualizar(UUID authUserId, String email, UUID reservaId, UUID id, PagoDTO.Request datos) {
        comprobarReserva(authUserId, email, reservaId);
        Pago pago = pagoPort.buscarPorId(id, reservaId).orElseThrow(PagoService::noEncontrado);
        aplicar(pago, datos);
        return pagoPort.guardar(pago);
    }

    @Transactional
    public void eliminar(UUID authUserId, String email, UUID reservaId, UUID id) {
        comprobarReserva(authUserId, email, reservaId);
        pagoPort.buscarPorId(id, reservaId).orElseThrow(PagoService::noEncontrado);
        pagoPort.eliminar(id, reservaId);
    }

    /**
     * Suma lo cobrado de varias reservas de una vez. Es para otros servicios que ya han
     * comprobado que las reservas son del propietario (no repite esa comprobación).
     */
    @Transactional
    public Map<UUID, ResumenPagos> resumir(Collection<UUID> reservaIds) {
        Map<UUID, ResumenPagos> resumenes = new HashMap<>();
        if (reservaIds.isEmpty()) return resumenes;

        Map<UUID, List<Pago>> porReserva = new HashMap<>();
        for (Pago pago : pagoPort.listarPorReservas(reservaIds)) {
            porReserva.computeIfAbsent(pago.getReservaId(), k -> new java.util.ArrayList<>()).add(pago);
        }
        porReserva.forEach((reservaId, pagos) -> resumenes.put(reservaId, resumir(pagos)));
        return resumenes;
    }

    private ResumenPagos resumir(List<Pago> pagos) {
        BigDecimal pagado = BigDecimal.ZERO;
        BigDecimal fianza = BigDecimal.ZERO;
        LocalDate ultimo = null;
        for (Pago pago : pagos) {
            switch (pago.getConcepto()) {
                case FIANZA -> fianza = fianza.add(pago.getImporte());
                case DEVOLUCION -> fianza = fianza.subtract(pago.getImporte());
                default -> {
                    pagado = pagado.add(pago.getImporte());
                    if (ultimo == null || pago.getFecha().isAfter(ultimo)) ultimo = pago.getFecha();
                }
            }
        }
        return new ResumenPagos(pagado, fianza, ultimo);
    }

    private void aplicar(Pago pago, PagoDTO.Request datos) {
        pago.setConcepto(datos.getConcepto());
        pago.setImporte(datos.getImporte());
        pago.setFecha(datos.getFecha());
        pago.setMetodo(datos.getMetodo());
    }

    // 404 también cuando la reserva es de otro propietario: no se revela que existe
    private void comprobarReserva(UUID authUserId, String email, UUID reservaId) {
        UUID usuarioId = usuarioService.obtenerOCrear(authUserId, email).getId();
        if (!pagoPort.reservaEsDelUsuario(reservaId, usuarioId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva no encontrada");
        }
    }

    private static ResponseStatusException noEncontrado() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Pago no encontrado");
    }
}
