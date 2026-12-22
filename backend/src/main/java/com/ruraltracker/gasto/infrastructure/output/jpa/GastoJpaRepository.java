package com.ruraltracker.gasto.infrastructure.output.jpa;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface GastoJpaRepository extends JpaRepository<GastoJpaEntity, UUID> {

    List<GastoJpaEntity> findByUsuarioIdAndFechaGreaterThanEqualAndFechaLessThanOrderByFecha(
            UUID usuarioId, LocalDate desde, LocalDate hasta);

    Optional<GastoJpaEntity> findByIdAndUsuarioId(UUID id, UUID usuarioId);

    void deleteByIdAndUsuarioId(UUID id, UUID usuarioId);

    boolean existsByRecurrenteIdAndFechaAndIdNot(UUID recurrenteId, LocalDate fecha, UUID id);

    // "on conflict": dos peticiones a la vez no duplican el gasto ni fallan
    @Modifying
    @Query(value = """
            insert into gasto (usuario_id, propiedad_id, recurrente_id, categoria, concepto, importe, fecha)
            values (:usuarioId, cast(:propiedadId as uuid), :recurrenteId, :categoria, :concepto, :importe, :fecha)
            on conflict (recurrente_id, fecha) do nothing
            """, nativeQuery = true)
    void insertarSiFalta(UUID usuarioId, UUID propiedadId, UUID recurrenteId, String categoria, String concepto,
            BigDecimal importe, LocalDate fecha);
}
