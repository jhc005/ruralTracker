package com.ruraltracker.usuario.domain.model;

import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Propietario de las casas. Sin Spring ni JPA. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {

    private UUID id;
    private UUID authUserId;
    private String email;
    private String nombre;
}
