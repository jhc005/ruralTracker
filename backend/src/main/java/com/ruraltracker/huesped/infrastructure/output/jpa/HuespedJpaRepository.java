package com.ruraltracker.huesped.infrastructure.output.jpa;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface HuespedJpaRepository extends JpaRepository<HuespedJpaEntity, UUID> {

    Optional<HuespedJpaEntity> findByIdAndUsuarioId(UUID id, UUID usuarioId);

    List<HuespedJpaEntity> findByUsuarioIdAndIdIn(UUID usuarioId, Collection<UUID> ids);

    @Query("""
            select h from HuespedJpaEntity h
            where h.usuarioId = :usuarioId
              and (lower(coalesce(h.nombre, '')) like lower(concat('%', :texto, '%'))
                or lower(coalesce(h.email, '')) like lower(concat('%', :texto, '%'))
                or lower(coalesce(h.dni, '')) like lower(concat('%', :texto, '%')))
            order by h.nombre
            """)
    List<HuespedJpaEntity> buscar(UUID usuarioId, String texto);
}
