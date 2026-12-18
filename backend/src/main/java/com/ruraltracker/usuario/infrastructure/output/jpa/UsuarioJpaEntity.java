package com.ruraltracker.usuario.infrastructure.output.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

/** Fila de la tabla usuario. Solo la conoce la capa de infraestructura. */
@Entity
@Table(name = "usuario")
public class UsuarioJpaEntity {

    @Id
    private UUID id;

    @Column(name = "auth_user_id", nullable = false, unique = true)
    private UUID authUserId;

    @Column(nullable = false, columnDefinition = "text")
    private String email;

    @Column(columnDefinition = "text")
    private String nombre;

    protected UsuarioJpaEntity() {
    }

    public UUID getId() { return id; }
    public UUID getAuthUserId() { return authUserId; }
    public String getEmail() { return email; }
    public String getNombre() { return nombre; }
}
