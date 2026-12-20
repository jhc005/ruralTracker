package com.ruraltracker.reserva.infrastructure.output.jpa;

import com.ruraltracker.reserva.domain.model.EstadoReserva;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ReservaJpaRepository extends JpaRepository<ReservaJpaEntity, UUID> {

    @Query("""
            select r from ReservaJpaEntity r
            where r.usuarioId = :usuarioId and r.fechaEntrada < :hasta and r.fechaSalida > :desde
            order by r.fechaEntrada
            """)
    List<ReservaJpaEntity> listar(UUID usuarioId, LocalDate desde, LocalDate hasta);

    @Query("""
            select r from ReservaJpaEntity r
            where r.usuarioId = :usuarioId and r.propiedadId = :propiedadId
              and r.fechaEntrada < :hasta and r.fechaSalida > :desde
            order by r.fechaEntrada
            """)
    List<ReservaJpaEntity> listarDeCasa(UUID usuarioId, UUID propiedadId, LocalDate desde, LocalDate hasta);

    Optional<ReservaJpaEntity> findByIdAndUsuarioId(UUID id, UUID usuarioId);

    void deleteByIdAndUsuarioId(UUID id, UUID usuarioId);

    // Dos estancias chocan si cada una empieza antes de que acabe la otra
    @Query("""
            select count(r) > 0 from ReservaJpaEntity r
            where r.propiedadId = :propiedadId and r.id <> :excluir and r.estado <> :cancelada
              and r.fechaEntrada < :salida and r.fechaSalida > :entrada
            """)
    boolean haySolape(UUID propiedadId, LocalDate entrada, LocalDate salida, UUID excluir, EstadoReserva cancelada);

    @Query("""
            select r.huespedId, count(r) from ReservaJpaEntity r
            where r.usuarioId = :usuarioId and r.huespedId in :huespedIds and r.estado <> :cancelada
            group by r.huespedId
            """)
    List<Object[]> contarPorHuesped(UUID usuarioId, Collection<UUID> huespedIds, EstadoReserva cancelada);
}
