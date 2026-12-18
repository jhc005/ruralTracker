package com.ruraltracker.propiedad.application.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

public class PropiedadDTO {

    /** Datos para crear o editar una casa. */
    @Getter
    @Setter
    @NoArgsConstructor
    public static class Request {
        @NotBlank
        private String nombre;
        private String direccion;
        private String localidad;
        private String provincia;
        @Min(1)
        private int capacidad;
        private String registroTurismo;
        /** Si no se indica, la casa queda activa. */
        private Boolean activa;
    }

    /** Lo que se devuelve por la API. */
    @Getter
    @Builder
    @AllArgsConstructor
    public static class Response {
        private final UUID id;
        private final String nombre;
        private final String direccion;
        private final String localidad;
        private final String provincia;
        private final int capacidad;
        private final String registroTurismo;
        private final boolean activa;
    }
}
