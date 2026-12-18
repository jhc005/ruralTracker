package com.ruraltracker.usuario.mapper;

import com.ruraltracker.usuario.application.dto.UsuarioDTO;
import com.ruraltracker.usuario.domain.model.Usuario;
import com.ruraltracker.usuario.infrastructure.output.jpa.UsuarioJpaEntity;
import org.springframework.stereotype.Component;

/** Convierte entre la entidad JPA, el modelo de dominio y el DTO de la API. */
@Component
public class UsuarioMapper {

    public Usuario toDomain(UsuarioJpaEntity e) {
        return new Usuario(e.getId(), e.getAuthUserId(), e.getEmail(), e.getNombre());
    }

    public UsuarioDTO toDto(Usuario u) {
        return new UsuarioDTO(u.id(), u.email(), u.nombre());
    }
}
