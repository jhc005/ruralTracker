package com.ruraltracker.reserva.domain.outport;

import com.ruraltracker.reserva.domain.model.Reserva;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Lo que el dominio necesita de la persistencia. Siempre acotado al propietario. */
public interface ReservaRepositoryPort {

    /** Reservas que ocupan alguna noche entre desde (incluido) y hasta (excluido), por fecha de entrada. */
    List<Reserva> listar(UUID usuarioId, UUID propiedadId, LocalDate desde, LocalDate hasta);

    Optional<Reserva> buscarPorId(UUID id, UUID usuarioId);

    /** Hay otra reserva no cancelada de esa casa que comparte alguna noche. */
    boolean haySolape(UUID propiedadId, LocalDate entrada, LocalDate salida, UUID excluirReservaId);

    /** Cuántas reservas no canceladas tiene cada huésped (para saber quién repite). */
    Map<UUID, Long> contarPorHuesped(UUID usuarioId, Collection<UUID> huespedIds);

    Reserva guardar(Reserva reserva);

    /** Borra la reserva y sus pagos (en cascada). */
    void eliminar(UUID id, UUID usuarioId);
}
