package com.ruraltracker.huesped.infrastructure.output.adapter;

import com.ruraltracker.huesped.domain.model.Huesped;
import com.ruraltracker.huesped.domain.outport.HuespedRepositoryPort;
import com.ruraltracker.huesped.infrastructure.output.jpa.HuespedJpaRepository;
import com.ruraltracker.huesped.mapper.HuespedMapper;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Implementa el puerto de salida del dominio usando JPA. */
@Component
@RequiredArgsConstructor
public class HuespedAdapter implements HuespedRepositoryPort {

    private final HuespedJpaRepository repository;
    private final HuespedMapper mapper;

    @Override
    public List<Huesped> buscar(UUID usuarioId, String texto) {
        return repository.buscar(usuarioId, texto).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Huesped> buscarPorId(UUID id, UUID usuarioId) {
        return repository.findByIdAndUsuarioId(id, usuarioId).map(mapper::toDomain);
    }

    @Override
    public List<Huesped> buscarPorIds(UUID usuarioId, Collection<UUID> ids) {
        return repository.findByUsuarioIdAndIdIn(usuarioId, ids).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Huesped guardar(Huesped huesped) {
        return mapper.toDomain(repository.save(mapper.toEntity(huesped)));
    }
}
