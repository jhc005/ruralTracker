package com.ruraltracker.propiedad.infrastructure.output.jpa;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PropiedadJpaRepository extends JpaRepository<PropiedadJpaEntity, UUID> {

    List<PropiedadJpaEntity> findByUsuarioIdOrderByNombre(UUID usuarioId);

    Optional<PropiedadJpaEntity> findByIdAndUsuarioId(UUID id, UUID usuarioId);

    void deleteByIdAndUsuarioId(UUID id, UUID usuarioId);
}
