package com.ruraltracker.usuario.infrastructure.output.adapter;

import com.ruraltracker.usuario.domain.model.Usuario;
import com.ruraltracker.usuario.domain.outport.UsuarioRepositoryPort;
import com.ruraltracker.usuario.infrastructure.output.jpa.UsuarioJpaRepository;
import com.ruraltracker.usuario.mapper.UsuarioMapper;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Implementa el puerto de salida del dominio usando JPA. */
@Component
@RequiredArgsConstructor
public class UsuarioAdapter implements UsuarioRepositoryPort {

    private final UsuarioJpaRepository repository;
    private final UsuarioMapper mapper;

    @Override
    public Usuario crearOActualizar(UUID authUserId, String email) {
        repository.crearOActualizar(authUserId, email);
        return mapper.toDomain(repository.findByAuthUserId(authUserId).orElseThrow());
    }

    @Override
    public Optional<Usuario> buscar(UUID authUserId) {
        return repository.findByAuthUserId(authUserId).map(mapper::toDomain);
    }
}
