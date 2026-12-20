package com.ruraltracker.pago.application.dto;

import com.ruraltracker.pago.domain.model.ConceptoPago;
import com.ruraltracker.pago.domain.model.MetodoPago;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

public class PagoDTO {

    @Getter
    @Setter
    @NoArgsConstructor
    public static class Request {
        @NotNull
        private ConceptoPago concepto;
        @NotNull
        @Positive
        private BigDecimal importe;
        /** Día en que se cobró. */
        @NotNull
        private LocalDate fecha;
        private MetodoPago metodo;
    }

    /** Dinero realmente cobrado en un periodo, sin contar fianzas (hay que devolverlas). */
    @Getter
    @Builder
    @AllArgsConstructor
    public static class Efectivo {
        private final BigDecimal total;
        private final List<Response> cobros;
    }

    @Getter
    @Builder
    @AllArgsConstructor
    public static class Response {
        private final UUID id;
        private final UUID reservaId;
        private final ConceptoPago concepto;
        private final BigDecimal importe;
        private final LocalDate fecha;
        private final MetodoPago metodo;
    }
}
