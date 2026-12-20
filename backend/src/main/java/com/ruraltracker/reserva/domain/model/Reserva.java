package com.ruraltracker.reserva.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Estancia de una casa. La noche de salida no está ocupada: se puede entrar el mismo día
 * que otro sale. Sin Spring ni JPA.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Reserva {

    private UUID id;
    private UUID usuarioId;
    private UUID propiedadId;
    private Origen origen;
    private TipoReserva tipo;
    private EstadoReserva estado;
    private LocalDate fechaEntrada;
    private LocalDate fechaSalida;
    private UUID huespedId;
    private Integer numAdultos;
    private Integer numNinos;
    private String comoNosConocio;
    private boolean recomendado;
    private BigDecimal precioNoche;
    private BigDecimal suplemento;
    /** Total fijado a mano o recibido del portal. Si es null se calcula con el precio por noche. */
    private BigDecimal importeTotal;
    private BigDecimal comision;
    /** Fianza que se pide; lo cobrado de fianza se registra como pago. */
    private BigDecimal fianza;
    private LocalDate fechaMensajePago;
    private String notas;

    public long noches() {
        return ChronoUnit.DAYS.between(fechaEntrada, fechaSalida);
    }

    /** Importe a cobrar: el fijado, o noches x precio + suplemento; null si no se puede saber aún. */
    public BigDecimal total() {
        if (importeTotal != null) return importeTotal;
        if (precioNoche == null) return null;
        BigDecimal extra = suplemento == null ? BigDecimal.ZERO : suplemento;
        return precioNoche.multiply(BigDecimal.valueOf(noches())).add(extra);
    }
}
