package com.ruraltracker.huesped.mapper;

import com.ruraltracker.huesped.application.dto.HuespedDTO;
import com.ruraltracker.huesped.domain.model.Huesped;
import com.ruraltracker.huesped.infrastructure.output.jpa.HuespedJpaEntity;
import org.springframework.stereotype.Component;

/** Convierte entre la entidad JPA, el modelo de dominio y el DTO de la API. */
@Component
public class HuespedMapper {

    public Huesped toDomain(HuespedJpaEntity entity) {
        return new Huesped(entity.getId(), entity.getUsuarioId(), entity.getNombre(), entity.getDni(),
                entity.getEmail(), entity.getTelefono(), entity.getLocalidad(), entity.getProvincia(), entity.getPais());
    }

    public HuespedJpaEntity toEntity(Huesped domain) {
        HuespedJpaEntity entity = new HuespedJpaEntity();
        entity.setId(domain.getId());
        entity.setUsuarioId(domain.getUsuarioId());
        entity.setNombre(domain.getNombre());
        entity.setDni(domain.getDni());
        entity.setEmail(domain.getEmail());
        entity.setTelefono(domain.getTelefono());
        entity.setLocalidad(domain.getLocalidad());
        entity.setProvincia(domain.getProvincia());
        entity.setPais(domain.getPais());
        return entity;
    }

    public HuespedDTO.Response toResponse(Huesped domain) {
        return HuespedDTO.Response.builder()
                .id(domain.getId())
                .nombre(domain.getNombre())
                .dni(domain.getDni())
                .email(domain.getEmail())
                .telefono(domain.getTelefono())
                .localidad(domain.getLocalidad())
                .provincia(domain.getProvincia())
                .pais(domain.getPais())
                .build();
    }
}
