package com.ruraltracker.pago.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;

/** Lo cobrado de una reserva, ya sumado. */
@Getter
@AllArgsConstructor
public class ResumenPagos {

    /** Señal + resto + otros: lo que cuenta para saber si la reserva está pagada. */
    private final BigDecimal totalPagado;
    /** Fianza cobrada menos la devuelta: dinero que se tiene pero no es ingreso. */
    private final BigDecimal fianzaRetenida;
    /** Fecha del último cobro de la estancia; null si no hay ninguno. */
    private final LocalDate fechaUltimoPago;

    public static ResumenPagos vacio() {
        return new ResumenPagos(BigDecimal.ZERO, BigDecimal.ZERO, null);
    }
}
