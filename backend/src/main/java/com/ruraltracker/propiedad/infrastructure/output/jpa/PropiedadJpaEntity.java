package com.ruraltracker.propiedad.infrastructure.output.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Fila de la tabla propiedad. Solo la conoce la capa de infraestructura. */
@Entity
@Table(name = "propiedad")
@Getter
@Setter
@NoArgsConstructor
public class PropiedadJpaEntity {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "usuario_id", nullable = false, updatable = false)
    private UUID usuarioId;

    @Column(nullable = false, columnDefinition = "text")
    private String nombre;

    @Column(columnDefinition = "text")
    private String direccion;

    @Column(columnDefinition = "text")
    private String localidad;

    @Column(columnDefinition = "text")
    private String provincia;

    @Column(nullable = false)
    private int capacidad;

    @Column(name = "registro_turismo", columnDefinition = "text")
    private String registroTurismo;

    @Column(nullable = false)
    private boolean activa;
}
