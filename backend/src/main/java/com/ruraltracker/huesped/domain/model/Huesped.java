package com.ruraltracker.huesped.domain.model;

import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Persona que se aloja. Se guarda una vez y puede tener varias reservas. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Huesped {

    private UUID id;
    private UUID usuarioId;
    private String nombre;
    private String dni;
    private String email;
    private String telefono;
    private String localidad;
    private String provincia;
    private String pais;
}
