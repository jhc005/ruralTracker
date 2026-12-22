package com.ruraltracker.gasto.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Plantilla de un gasto que se repite (seguro, internet...). */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GastoRecurrente {
    private UUID id;
    private UUID usuarioId;
    private UUID propiedadId;
    private CategoriaGasto categoria;
    private String concepto;
    private BigDecimal importe;
    private Periodicidad periodicidad;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private boolean activo;
    /** Último día ya revisado: los gastos hasta ahí están generados. */
    private LocalDate generadoHasta;

    /** Fechas que toca cobrar y aún no se han generado, hasta `hoy` incluido. */
    public List<LocalDate> fechasPendientes(LocalDate hoy) {
        List<LocalDate> fechas = new ArrayList<>();
        if (!activo) return fechas;
        LocalDate limite = fechaFin != null && fechaFin.isBefore(hoy) ? fechaFin : hoy;
        // Se cuenta siempre desde el inicio para que un día 31 no se quede en 28 tras febrero
        for (int n = 0; ; n++) {
            LocalDate fecha = fechaInicio.plusMonths((long) n * periodicidad.meses());
            if (fecha.isAfter(limite)) return fechas;
            if (generadoHasta == null || fecha.isAfter(generadoHasta)) fechas.add(fecha);
        }
    }
}
