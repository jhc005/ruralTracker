package com.ruraltracker.reserva.mapper;

import com.ruraltracker.huesped.domain.model.Huesped;
import com.ruraltracker.huesped.mapper.HuespedMapper;
import com.ruraltracker.pago.domain.model.ResumenPagos;
import com.ruraltracker.reserva.application.dto.ReservaDTO;
import com.ruraltracker.reserva.domain.model.Reserva;
import com.ruraltracker.reserva.infrastructure.output.jpa.ReservaJpaEntity;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Convierte entre la entidad JPA, el modelo de dominio y el DTO de la API. */
@Component
@RequiredArgsConstructor
public class ReservaMapper {

    private final HuespedMapper huespedMapper;

    public Reserva toDomain(ReservaJpaEntity e) {
        return new Reserva(e.getId(), e.getUsuarioId(), e.getPropiedadId(), e.getOrigen(), e.getTipo(), e.getEstado(),
                e.getFechaEntrada(), e.getFechaSalida(), e.getHuespedId(), e.getNumAdultos(), e.getNumNinos(),
                e.getComoNosConocio(), e.isRecomendado(), e.getPrecioNoche(), e.getSuplemento(), e.getImporteTotal(),
                e.getComision(), e.getFianza(), e.getFechaMensajePago(), e.getNotas());
    }

    public ReservaJpaEntity toEntity(Reserva d) {
        ReservaJpaEntity e = new ReservaJpaEntity();
        e.setId(d.getId());
        e.setUsuarioId(d.getUsuarioId());
        e.setPropiedadId(d.getPropiedadId());
        e.setOrigen(d.getOrigen());
        e.setTipo(d.getTipo());
        e.setEstado(d.getEstado());
        e.setFechaEntrada(d.getFechaEntrada());
        e.setFechaSalida(d.getFechaSalida());
        e.setHuespedId(d.getHuespedId());
        e.setNumAdultos(d.getNumAdultos());
        e.setNumNinos(d.getNumNinos());
        e.setComoNosConocio(d.getComoNosConocio());
        e.setRecomendado(d.isRecomendado());
        e.setPrecioNoche(d.getPrecioNoche());
        e.setSuplemento(d.getSuplemento());
        e.setImporteTotal(d.getImporteTotal());
        e.setComision(d.getComision());
        e.setFianza(d.getFianza());
        e.setFechaMensajePago(d.getFechaMensajePago());
        e.setNotas(d.getNotas());
        return e;
    }

    /** Une la reserva con lo que vive en otros módulos: su huésped, si repite y lo cobrado. */
    public ReservaDTO.Response toResponse(Reserva r, Huesped huesped, boolean repite, ResumenPagos pagos) {
        BigDecimal total = r.total();
        BigDecimal resto = total == null ? null : total.subtract(pagos.getTotalPagado()).max(BigDecimal.ZERO);
        return ReservaDTO.Response.builder()
                .id(r.getId())
                .propiedadId(r.getPropiedadId())
                .origen(r.getOrigen())
                .tipo(r.getTipo())
                .estado(r.getEstado())
                .fechaEntrada(r.getFechaEntrada())
                .fechaSalida(r.getFechaSalida())
                .noches(r.noches())
                .huesped(huesped == null ? null : huespedMapper.toResponse(huesped))
                .repite(repite)
                .numAdultos(r.getNumAdultos())
                .numNinos(r.getNumNinos())
                .comoNosConocio(r.getComoNosConocio())
                .recomendado(r.isRecomendado())
                .precioNoche(r.getPrecioNoche())
                .suplemento(r.getSuplemento())
                .importeTotal(r.getImporteTotal())
                .comision(r.getComision())
                .fianza(r.getFianza())
                .fechaMensajePago(r.getFechaMensajePago())
                .notas(r.getNotas())
                .total(total)
                .totalPagado(pagos.getTotalPagado())
                .restoPorPagar(resto)
                .pagada(total != null && pagos.getTotalPagado().compareTo(total) >= 0)
                .fechaUltimoPago(pagos.getFechaUltimoPago())
                .fianzaRetenida(pagos.getFianzaRetenida())
                .build();
    }
}
