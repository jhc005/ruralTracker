package com.ruraltracker.huesped.application.dto;

import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

public class HuespedDTO {

    /** Datos del huésped. Ninguno es obligatorio. */
    @Getter
    @Setter
    @NoArgsConstructor
    public static class Request {
        private String nombre;
        private String dni;
        private String email;
        private String telefono;
        private String localidad;
        private String provincia;
        private String pais;

        /** Verdadero si no se ha rellenado nada: entonces no hace falta crear un huésped. */
        public boolean sinDatos() {
            return vacio(nombre) && vacio(dni) && vacio(email) && vacio(telefono)
                    && vacio(localidad) && vacio(provincia) && vacio(pais);
        }

        private static boolean vacio(String texto) {
            return texto == null || texto.isBlank();
        }
    }

    /** Lo que se devuelve por la API. */
    @Getter
    @Builder
    @AllArgsConstructor
    public static class Response {
        private final UUID id;
        private final String nombre;
        private final String dni;
        private final String email;
        private final String telefono;
        private final String localidad;
        private final String provincia;
        private final String pais;
    }
}
