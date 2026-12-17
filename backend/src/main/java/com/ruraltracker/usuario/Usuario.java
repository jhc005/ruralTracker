package com.ruraltracker.usuario;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    private UUID id;

    @Column(name = "auth_user_id", nullable = false, unique = true)
    private UUID authUserId;

    @Column(nullable = false, columnDefinition = "text")
    private String email;

    @Column(columnDefinition = "text")
    private String nombre;

    protected Usuario() {
    }

    public UUID getId() { return id; }
    public UUID getAuthUserId() { return authUserId; }
    public String getEmail() { return email; }
    public String getNombre() { return nombre; }
}
