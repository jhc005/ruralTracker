package com.ruraltracker.propiedad.mapper;

import com.ruraltracker.propiedad.application.dto.PropiedadDTO;
import com.ruraltracker.propiedad.domain.model.Propiedad;
import com.ruraltracker.propiedad.infrastructure.output.jpa.PropiedadJpaEntity;
import org.springframework.stereotype.Component;

/** Convierte entre la entidad JPA, el modelo de dominio y el DTO de la API. */
@Component
public class PropiedadMapper {

    public Propiedad toDomain(PropiedadJpaEntity entity) {
        return new Propiedad(entity.getId(), entity.getUsuarioId(), entity.getNombre(), entity.getDireccion(),
                entity.getLocalidad(), entity.getProvincia(), entity.getCapacidad(), entity.getRegistroTurismo(),
                entity.isActiva());
    }

    public PropiedadJpaEntity toEntity(Propiedad domain) {
        PropiedadJpaEntity entity = new PropiedadJpaEntity();
        entity.setId(domain.getId());
        entity.setUsuarioId(domain.getUsuarioId());
        entity.setNombre(domain.getNombre());
        entity.setDireccion(domain.getDireccion());
        entity.setLocalidad(domain.getLocalidad());
        entity.setProvincia(domain.getProvincia());
        entity.setCapacidad(domain.getCapacidad());
        entity.setRegistroTurismo(domain.getRegistroTurismo());
        entity.setActiva(domain.isActiva());
        return entity;
    }

    public PropiedadDTO.Response toResponse(Propiedad domain) {
        return PropiedadDTO.Response.builder()
                .id(domain.getId())
                .nombre(domain.getNombre())
                .direccion(domain.getDireccion())
                .localidad(domain.getLocalidad())
                .provincia(domain.getProvincia())
                .capacidad(domain.getCapacidad())
                .registroTurismo(domain.getRegistroTurismo())
                .activa(domain.isActiva())
                .build();
    }
}
