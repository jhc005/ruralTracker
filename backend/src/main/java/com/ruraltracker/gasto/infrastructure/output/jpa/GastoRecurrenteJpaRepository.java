package com.ruraltracker.gasto.infrastructure.output.jpa;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GastoRecurrenteJpaRepository extends JpaRepository<GastoRecurrenteJpaEntity, UUID> {

    List<GastoRecurrenteJpaEntity> findByUsuarioIdOrderByConcepto(UUID usuarioId);

    Optional<GastoRecurrenteJpaEntity> findByIdAndUsuarioId(UUID id, UUID usuarioId);

    void deleteByIdAndUsuarioId(UUID id, UUID usuarioId);
}
