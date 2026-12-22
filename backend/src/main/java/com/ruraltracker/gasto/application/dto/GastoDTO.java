package com.ruraltracker.gasto.application.dto;

import com.ruraltracker.gasto.domain.model.CategoriaGasto;
import com.ruraltracker.gasto.domain.model.Periodicidad;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

public class GastoDTO {

    @Getter
    @Setter
    @NoArgsConstructor
    public static class Request {
        /** Sin casa es un gasto general. */
        private UUID propiedadId;
        @NotNull
        private CategoriaGasto categoria;
        @NotBlank
        private String concepto;
        @NotNull
        @Positive
        @Digits(integer = 8, fraction = 2)
        private BigDecimal importe;
        @NotNull
        private LocalDate fecha;
        private String notas;
    }

    @Getter
    @Builder
    @AllArgsConstructor
    public static class Response {
        private final UUID id;
        private final UUID propiedadId;
        private final UUID recurrenteId;
        private final CategoriaGasto categoria;
        private final String concepto;
        private final BigDecimal importe;
        private final LocalDate fecha;
        private final String notas;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    public static class RecurrenteRequest {
        private UUID propiedadId;
        @NotNull
        private CategoriaGasto categoria;
        @NotBlank
        private String concepto;
        @NotNull
        @Positive
        @Digits(integer = 8, fraction = 2)
        private BigDecimal importe;
        @NotNull
        private Periodicidad periodicidad;
        /** Día del primer pago; los siguientes se cuentan desde él. */
        @NotNull
        private LocalDate fechaInicio;
        private LocalDate fechaFin;
        private Boolean activo;
    }

    @Getter
    @Builder
    @AllArgsConstructor
    public static class RecurrenteResponse {
        private final UUID id;
        private final UUID propiedadId;
        private final CategoriaGasto categoria;
        private final String concepto;
        private final BigDecimal importe;
        private final Periodicidad periodicidad;
        private final LocalDate fechaInicio;
        private final LocalDate fechaFin;
        private final boolean activo;
    }
}
