package com.ruraltracker.pago.infrastructure.output.jpa;

import com.ruraltracker.pago.domain.model.ConceptoPago;
import com.ruraltracker.pago.domain.model.MetodoPago;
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

/** Fila de la tabla pago. Solo la conoce la capa de infraestructura. */
@Entity
@Table(name = "pago")
@Getter
@Setter
@NoArgsConstructor
public class PagoJpaEntity {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "reserva_id", nullable = false, updatable = false)
    private UUID reservaId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "text")
    private ConceptoPago concepto;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal importe;

    @Column(nullable = false)
    private LocalDate fecha;

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "text")
    private MetodoPago metodo;
}
