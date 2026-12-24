package com.ruraltracker.copia.application.dto;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;

public class CopiaDTO {

    @Getter
    @AllArgsConstructor
    public static class Response {
        /** Cuándo se hizo la última copia en este ordenador; null si nunca. */
        private final Instant ultimaCopia;
    }

    @Getter
    @AllArgsConstructor
    public static class Archivo {
        private final String nombre;
        private final byte[] contenido;
    }
}
