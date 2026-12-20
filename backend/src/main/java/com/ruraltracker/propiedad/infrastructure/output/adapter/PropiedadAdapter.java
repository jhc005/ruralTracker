package com.ruraltracker.propiedad.infrastructure.output.adapter;

import com.ruraltracker.propiedad.domain.model.Propiedad;
import com.ruraltracker.propiedad.domain.outport.PropiedadRepositoryPort;
import com.ruraltracker.propiedad.infrastructure.output.jpa.PropiedadJpaRepository;
import com.ruraltracker.propiedad.mapper.PropiedadMapper;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Implementa el puerto de salida del dominio usando JPA. */
@Component
@RequiredArgsConstructor
public class PropiedadAdapter implements PropiedadRepositoryPort {

    private final PropiedadJpaRepository repository;
    private final PropiedadMapper mapper;

    @Override
    public List<Propiedad> listarPorUsuario(UUID usuarioId) {
        return repository.findByUsuarioIdOrderByNombre(usuarioId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Propiedad> buscarPorId(UUID id, UUID usuarioId) {
        return repository.findByIdAndUsuarioId(id, usuarioId).map(mapper::toDomain);
    }

    @Override
    public void eliminar(UUID id, UUID usuarioId) {
        repository.deleteByIdAndUsuarioId(id, usuarioId);
    }

    @Override
    public Propiedad guardar(Propiedad propiedad) {
        return mapper.toDomain(repository.save(mapper.toEntity(propiedad)));
    }
}
