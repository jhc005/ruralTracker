package com.ruraltracker.copia.domain.outport;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** Lo que hace falta de la base de datos y del disco para copiar y recuperar. */
public interface CopiaRepositoryPort {

    /** Todas las tablas con datos, en el orden en que se pueden volver a cargar. */
    List<String> tablas();

    /** Número de la última migración aplicada: identifica la forma de la base de datos. */
    int versionEsquema();

    /** Contenido de una tabla en CSV, con los nombres de las columnas en la primera línea. */
    byte[] exportar(String tabla);

    void vaciar();

    void importar(String tabla, byte[] csv);

    Optional<Instant> ultimaCopia();

    void anotarCopia(Instant momento);

    void guardarCopiaPrevia(String nombre, byte[] copia);
}
