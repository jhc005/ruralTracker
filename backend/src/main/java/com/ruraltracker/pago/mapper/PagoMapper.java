package com.ruraltracker.pago.mapper;

import com.ruraltracker.pago.application.dto.PagoDTO;
import com.ruraltracker.pago.domain.model.Pago;
import com.ruraltracker.pago.infrastructure.output.jpa.PagoJpaEntity;
import org.springframework.stereotype.Component;

/** Convierte entre la entidad JPA, el modelo de dominio y el DTO de la API. */
@Component
public class PagoMapper {

    public Pago toDomain(PagoJpaEntity entity) {
        return new Pago(entity.getId(), entity.getReservaId(), entity.getConcepto(), entity.getImporte(),
                entity.getFecha(), entity.getMetodo());
    }

    public PagoJpaEntity toEntity(Pago domain) {
        PagoJpaEntity entity = new PagoJpaEntity();
        entity.setId(domain.getId());
        entity.setReservaId(domain.getReservaId());
        entity.setConcepto(domain.getConcepto());
        entity.setImporte(domain.getImporte());
        entity.setFecha(domain.getFecha());
        entity.setMetodo(domain.getMetodo());
        return entity;
    }

    public PagoDTO.Response toResponse(Pago domain) {
        return PagoDTO.Response.builder()
                .id(domain.getId())
                .reservaId(domain.getReservaId())
                .concepto(domain.getConcepto())
                .importe(domain.getImporte())
                .fecha(domain.getFecha())
                .metodo(domain.getMetodo())
                .build();
    }
}
