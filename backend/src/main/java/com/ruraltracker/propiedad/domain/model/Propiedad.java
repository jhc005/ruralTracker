package com.ruraltracker.propiedad.domain.model;

import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Casa rural de un propietario. Sin Spring ni JPA. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Propiedad {

    private UUID id;
    private UUID usuarioId;
    private String nombre;
    private String direccion;
    private String localidad;
    private String provincia;
    private int capacidad;
    private String registroTurismo;
    private boolean activa;
}
