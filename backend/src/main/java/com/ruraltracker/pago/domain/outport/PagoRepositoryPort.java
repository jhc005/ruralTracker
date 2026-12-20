package com.ruraltracker.pago.domain.outport;

import com.ruraltracker.pago.domain.model.Pago;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Lo que el dominio necesita de la persistencia. */
public interface PagoRepositoryPort {

    /** Los pagos no guardan propietario: se sabe por la reserva a la que pertenecen. */
    boolean reservaEsDelUsuario(UUID reservaId, UUID usuarioId);

    List<Pago> listarPorReserva(UUID reservaId);

    List<Pago> listarPorReservas(Collection<UUID> reservaIds);

    /** Cobros de la estancia (sin fianzas) del propietario entre dos fechas; `hasta` excluido; casa opcional. */
    List<Pago> listarCobrosDelUsuario(UUID usuarioId, LocalDate desde, LocalDate hasta, UUID propiedadId);

    Optional<Pago> buscarPorId(UUID id, UUID reservaId);

    Pago guardar(Pago pago);

    void eliminar(UUID id, UUID reservaId);
}
