package com.ruraltracker.usuario.infrastructure.output.adapter;

import com.ruraltracker.usuario.domain.model.Usuario;
import com.ruraltracker.usuario.domain.outport.UsuarioRepositoryPort;
import com.ruraltracker.usuario.infrastructure.output.jpa.UsuarioJpaRepository;
import com.ruraltracker.usuario.mapper.UsuarioMapper;
import java.util.UUID;
import org.springframework.stereotype.Component;

/** Implementa el puerto de salida del dominio usando JPA. */
@Component
public class UsuarioAdapter implements UsuarioRepositoryPort {

    private final UsuarioJpaRepository jpa;
    private final UsuarioMapper mapper;

    public UsuarioAdapter(UsuarioJpaRepository jpa, UsuarioMapper mapper) {
        this.jpa = jpa;
        this.mapper = mapper;
    }

    @Override
    public Usuario crearOActualizar(UUID authUserId, String email) {
        jpa.crearOActualizar(authUserId, email);
        return mapper.toDomain(jpa.findByAuthUserId(authUserId).orElseThrow());
    }
}
