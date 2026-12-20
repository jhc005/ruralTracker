package com.ruraltracker.pago.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Cobro (o devolución) de una reserva. La fecha es la de cobro, no la de la estancia. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Pago {

    private UUID id;
    private UUID reservaId;
    private ConceptoPago concepto;
    private BigDecimal importe;
    private LocalDate fecha;
    private MetodoPago metodo;
}
