package com.ruraltracker.reserva.infrastructure.output.jpa;

import com.ruraltracker.reserva.domain.model.EstadoReserva;
import com.ruraltracker.reserva.domain.model.Origen;
import com.ruraltracker.reserva.domain.model.TipoReserva;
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

/** Fila de la tabla reserva. Solo la conoce la capa de infraestructura. */
@Entity
@Table(name = "reserva")
@Getter
@Setter
@NoArgsConstructor
public class ReservaJpaEntity {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "usuario_id", nullable = false, updatable = false)
    private UUID usuarioId;

    @Column(name = "propiedad_id", nullable = false)
    private UUID propiedadId;

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "text")
    private Origen origen;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "text")
    private TipoReserva tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "text")
    private EstadoReserva estado;

    @Column(name = "fecha_entrada", nullable = false)
    private LocalDate fechaEntrada;

    @Column(name = "fecha_salida", nullable = false)
    private LocalDate fechaSalida;

    @Column(name = "huesped_id")
    private UUID huespedId;

    @Column(name = "num_adultos")
    private Integer numAdultos;

    @Column(name = "num_ninos")
    private Integer numNinos;

    @Column(name = "como_nos_conocio", columnDefinition = "text")
    private String comoNosConocio;

    @Column(nullable = false)
    private boolean recomendado;

    @Column(name = "precio_noche", precision = 10, scale = 2)
    private BigDecimal precioNoche;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal suplemento;

    @Column(name = "importe_total", precision = 10, scale = 2)
    private BigDecimal importeTotal;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal comision;

    @Column(precision = 10, scale = 2)
    private BigDecimal fianza;

    @Column(name = "fecha_mensaje_pago")
    private LocalDate fechaMensajePago;

    @Column(columnDefinition = "text")
    private String notas;
}
