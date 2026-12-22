package com.ruraltracker.gasto.mapper;

import com.ruraltracker.gasto.application.dto.GastoDTO;
import com.ruraltracker.gasto.domain.model.Gasto;
import com.ruraltracker.gasto.domain.model.GastoRecurrente;
import com.ruraltracker.gasto.infrastructure.output.jpa.GastoJpaEntity;
import com.ruraltracker.gasto.infrastructure.output.jpa.GastoRecurrenteJpaEntity;
import org.springframework.stereotype.Component;

/** Convierte entre las entidades JPA, el modelo de dominio y los DTO de la API. */
@Component
public class GastoMapper {

    public Gasto toDomain(GastoJpaEntity e) {
        return new Gasto(e.getId(), e.getUsuarioId(), e.getPropiedadId(), e.getRecurrenteId(), e.getCategoria(),
                e.getConcepto(), e.getImporte(), e.getFecha(), e.getNotas());
    }

    public GastoJpaEntity toEntity(Gasto d) {
        GastoJpaEntity e = new GastoJpaEntity();
        e.setId(d.getId());
        e.setUsuarioId(d.getUsuarioId());
        e.setPropiedadId(d.getPropiedadId());
        e.setRecurrenteId(d.getRecurrenteId());
        e.setCategoria(d.getCategoria());
        e.setConcepto(d.getConcepto());
        e.setImporte(d.getImporte());
        e.setFecha(d.getFecha());
        e.setNotas(d.getNotas());
        return e;
    }

    public GastoRecurrente toDomain(GastoRecurrenteJpaEntity e) {
        return new GastoRecurrente(e.getId(), e.getUsuarioId(), e.getPropiedadId(), e.getCategoria(), e.getConcepto(),
                e.getImporte(), e.getPeriodicidad(), e.getFechaInicio(), e.getFechaFin(), e.isActivo(), e.getGeneradoHasta());
    }

    public GastoRecurrenteJpaEntity toEntity(GastoRecurrente d) {
        GastoRecurrenteJpaEntity e = new GastoRecurrenteJpaEntity();
        e.setId(d.getId());
        e.setUsuarioId(d.getUsuarioId());
        e.setPropiedadId(d.getPropiedadId());
        e.setCategoria(d.getCategoria());
        e.setConcepto(d.getConcepto());
        e.setImporte(d.getImporte());
        e.setPeriodicidad(d.getPeriodicidad());
        e.setFechaInicio(d.getFechaInicio());
        e.setFechaFin(d.getFechaFin());
        e.setActivo(d.isActivo());
        e.setGeneradoHasta(d.getGeneradoHasta());
        return e;
    }

    public GastoDTO.Response toResponse(Gasto d) {
        return GastoDTO.Response.builder()
                .id(d.getId())
                .propiedadId(d.getPropiedadId())
                .recurrenteId(d.getRecurrenteId())
                .categoria(d.getCategoria())
                .concepto(d.getConcepto())
                .importe(d.getImporte())
                .fecha(d.getFecha())
                .notas(d.getNotas())
                .build();
    }

    public GastoDTO.RecurrenteResponse toResponse(GastoRecurrente d) {
        return GastoDTO.RecurrenteResponse.builder()
                .id(d.getId())
                .propiedadId(d.getPropiedadId())
                .categoria(d.getCategoria())
                .concepto(d.getConcepto())
                .importe(d.getImporte())
                .periodicidad(d.getPeriodicidad())
                .fechaInicio(d.getFechaInicio())
                .fechaFin(d.getFechaFin())
                .activo(d.isActivo())
                .build();
    }
}
