package com.ruraltracker.pago.infrastructure.output.jpa;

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

    // El pago no guarda propietario: se comprueba en la tabla de reservas
    @Query(value = "select count(*) > 0 from reserva where id = :reservaId and usuario_id = :usuarioId", nativeQuery = true)
    boolean reservaEsDelUsuario(UUID reservaId, UUID usuarioId);
}
