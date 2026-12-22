package com.ruraltracker.gasto.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Un gasto real. Si viene de un recurrente lleva su id; sin casa es un gasto general. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Gasto {
    private UUID id;
    private UUID usuarioId;
    private UUID propiedadId;
    private UUID recurrenteId;
    private CategoriaGasto categoria;
    private String concepto;
    private BigDecimal importe;
    private LocalDate fecha;
    private String notas;
}
