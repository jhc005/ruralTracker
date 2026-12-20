package com.ruraltracker.reserva.application.dto;

import com.ruraltracker.huesped.application.dto.HuespedDTO;
import com.ruraltracker.reserva.domain.model.EstadoReserva;
import com.ruraltracker.reserva.domain.model.Origen;
import com.ruraltracker.reserva.domain.model.TipoReserva;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

public class ReservaDTO {

    /**
     * Ficha completa de la reserva. Solo la casa y las fechas son obligatorias. Al editar,
     * lo que no se envía queda sin valor: la ficha manda todos sus campos.
     */
    @Getter
    @Setter
    @NoArgsConstructor
    public static class Request {
        @NotNull
        private UUID propiedadId;
        private Origen origen;
        /** Por defecto RESERVA. */
        private TipoReserva tipo;
        /** Por defecto CONFIRMADA. */
        private EstadoReserva estado;
        @NotNull
        private LocalDate fechaEntrada;
        /** La noche de salida no se ocupa; tiene que ser posterior a la entrada. */
        @NotNull
        private LocalDate fechaSalida;

        /** Huésped ya existente. Si además se envía `huesped`, sus datos se actualizan. */
        private UUID huespedId;
        /** Datos del huésped. Sin `huespedId` se crea una persona nueva; con él se actualiza ese huésped. */
        @Valid
        private HuespedDTO.Request huesped;

        @Min(0)
        private Integer numAdultos;
        @Min(0)
        private Integer numNinos;
        private String comoNosConocio;
        private Boolean recomendado;
        @PositiveOrZero
        private BigDecimal precioNoche;
        @PositiveOrZero
        private BigDecimal suplemento;
        @PositiveOrZero
        private BigDecimal importeTotal;
        @PositiveOrZero
        private BigDecimal comision;
        @PositiveOrZero
        private BigDecimal fianza;
        private LocalDate fechaMensajePago;
        private String notas;
    }

    /** Ficha con lo calculado: noches, total, cobrado, resto, si repite y si está pagada. */
    @Getter
    @Builder
    @AllArgsConstructor
    public static class Response {
        private final UUID id;
        private final UUID propiedadId;
        private final Origen origen;
        private final TipoReserva tipo;
        private final EstadoReserva estado;
        private final LocalDate fechaEntrada;
        private final LocalDate fechaSalida;
        private final long noches;

        private final HuespedDTO.Response huesped;
        /** El huésped tiene más de una reserva. */
        private final boolean repite;

        private final Integer numAdultos;
        private final Integer numNinos;
        private final String comoNosConocio;
        private final boolean recomendado;
        private final BigDecimal precioNoche;
        private final BigDecimal suplemento;
        private final BigDecimal importeTotal;
        private final BigDecimal comision;
        private final BigDecimal fianza;
        private final LocalDate fechaMensajePago;
        private final String notas;

        /** Importe a cobrar (el fijado, o noches x precio + suplemento); null si aún no se sabe. */
        private final BigDecimal total;
        private final BigDecimal totalPagado;
        /** Lo que falta por pagar; null si aún no se sabe el total. */
        private final BigDecimal restoPorPagar;
        private final boolean pagada;
        /** Fecha del último cobro de la estancia; null si no hay ninguno. */
        private final LocalDate fechaUltimoPago;
        /** Fianza cobrada menos la devuelta. */
        private final BigDecimal fianzaRetenida;
    }
}
