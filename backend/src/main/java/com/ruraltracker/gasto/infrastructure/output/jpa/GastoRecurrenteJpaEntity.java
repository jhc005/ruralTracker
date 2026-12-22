package com.ruraltracker.gasto.infrastructure.output.jpa;

import com.ruraltracker.gasto.domain.model.CategoriaGasto;
import com.ruraltracker.gasto.domain.model.Periodicidad;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Fila de la tabla gasto_recurrente. */
@Entity
@Table(name = "gasto_recurrente")
@Getter
@Setter
@NoArgsConstructor
public class GastoRecurrenteJpaEntity {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "usuario_id", nullable = false, updatable = false)
    private UUID usuarioId;

    @Column(name = "propiedad_id")
    private UUID propiedadId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "text")
    private CategoriaGasto categoria;

    @Column(nullable = false, columnDefinition = "text")
    private String concepto;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal importe;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "text")
    private Periodicidad periodicidad;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin")
    private LocalDate fechaFin;

    @Column(nullable = false)
    private boolean activo;

    @Column(name = "generado_hasta")
    private LocalDate generadoHasta;
}
