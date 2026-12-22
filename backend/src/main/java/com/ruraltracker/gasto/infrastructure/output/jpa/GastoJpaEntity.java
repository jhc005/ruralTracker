package com.ruraltracker.gasto.infrastructure.output.jpa;

import com.ruraltracker.gasto.domain.model.CategoriaGasto;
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

/** Fila de la tabla gasto. Solo la conoce la capa de infraestructura. */
@Entity
@Table(name = "gasto")
@Getter
@Setter
@NoArgsConstructor
public class GastoJpaEntity {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "usuario_id", nullable = false, updatable = false)
    private UUID usuarioId;

    @Column(name = "propiedad_id")
    private UUID propiedadId;

    @Column(name = "recurrente_id")
    private UUID recurrenteId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "text")
    private CategoriaGasto categoria;

    @Column(nullable = false, columnDefinition = "text")
    private String concepto;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal importe;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(columnDefinition = "text")
    private String notas;
}
