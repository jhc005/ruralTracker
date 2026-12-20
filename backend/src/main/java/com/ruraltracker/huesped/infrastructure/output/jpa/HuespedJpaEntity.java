package com.ruraltracker.huesped.infrastructure.output.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Fila de la tabla huesped. Solo la conoce la capa de infraestructura. */
@Entity
@Table(name = "huesped")
@Getter
@Setter
@NoArgsConstructor
public class HuespedJpaEntity {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "usuario_id", nullable = false, updatable = false)
    private UUID usuarioId;

    @Column(columnDefinition = "text")
    private String nombre;

    @Column(columnDefinition = "text")
    private String dni;

    @Column(columnDefinition = "text")
    private String email;

    @Column(columnDefinition = "text")
    private String telefono;

    @Column(columnDefinition = "text")
    private String localidad;

    @Column(columnDefinition = "text")
    private String provincia;

    @Column(columnDefinition = "text")
    private String pais;
}
