package com.ruraltracker.pago.infrastructure.output.jpa;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PagoJpaRepository extends JpaRepository<PagoJpaEntity, UUID> {

    List<PagoJpaEntity> findByReservaIdOrderByFecha(UUID reservaId);

    List<PagoJpaEntity> findByReservaIdIn(Collection<UUID> reservaIds);

    Optional<PagoJpaEntity> findByIdAndReservaId(UUID id, UUID reservaId);

    void deleteByIdAndReservaId(UUID id, UUID reservaId);

    // Cobros por fecha de cobro, con el propietario sacado de la reserva; fianza y devolución no cuentan
    @Query(value = """
            select p.* from pago p join reserva r on r.id = p.reserva_id
            where r.usuario_id = :usuarioId and p.fecha >= :desde and p.fecha < :hasta
              and p.concepto not in ('FIANZA', 'DEVOLUCION')
              and (cast(:propiedadId as uuid) is null or r.propiedad_id = cast(:propiedadId as uuid))
            order by p.fecha, p.id
            """, nativeQuery = true)
    List<PagoJpaEntity> cobrosDelUsuario(UUID usuarioId, LocalDate desde, LocalDate hasta, UUID propiedadId);

    // El pago no guarda propietario: se comprueba en la tabla de reservas
    @Query(value = "select count(*) > 0 from reserva where id = :reservaId and usuario_id = :usuarioId", nativeQuery = true)
    boolean reservaEsDelUsuario(UUID reservaId, UUID usuarioId);
}
