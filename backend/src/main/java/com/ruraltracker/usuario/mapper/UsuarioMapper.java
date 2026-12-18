package com.ruraltracker.usuario.mapper;

import com.ruraltracker.usuario.application.dto.UsuarioDTO;
import com.ruraltracker.usuario.domain.model.Usuario;
import com.ruraltracker.usuario.infrastructure.output.jpa.UsuarioJpaEntity;
import org.springframework.stereotype.Component;

/** Convierte entre la entidad JPA, el modelo de dominio y el DTO de la API. */
@Component
public class UsuarioMapper {

    public Usuario toDomain(UsuarioJpaEntity entity) {
        Usuario domain = new Usuario();
        domain.setId(entity.getId());
        domain.setAuthUserId(entity.getAuthUserId());
        domain.setEmail(entity.getEmail());
        domain.setNombre(entity.getNombre());
        return domain;
    }

    public UsuarioJpaEntity toEntity(Usuario domain) {
        UsuarioJpaEntity entity = new UsuarioJpaEntity();
        entity.setId(domain.getId());
        entity.setAuthUserId(domain.getAuthUserId());
        entity.setEmail(domain.getEmail());
        entity.setNombre(domain.getNombre());
        return entity;
    }

    public UsuarioDTO.Response toResponse(Usuario usuario) {
        return UsuarioDTO.Response.builder()
                .id(usuario.getId())
                .email(usuario.getEmail())
                .nombre(usuario.getNombre())
                .build();
    }
}
