package com.ruraltracker.copia.application.service;

import com.ruraltracker.copia.application.dto.CopiaDTO;
import com.ruraltracker.copia.domain.outport.CopiaRepositoryPort;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Copia de seguridad manual de la versión local: un .zip con un CSV por tabla. Copia la base de datos
 * entera, por eso solo existe en local, donde hay un único propietario.
 */
@Service
@Profile("local")
@RequiredArgsConstructor
public class CopiaService {

    private static final String INDICE = "ruraltracker.txt";
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmmss");

    private final CopiaRepositoryPort copiaPort;

    public CopiaDTO.Response estado() {
        return new CopiaDTO.Response(copiaPort.ultimaCopia().orElse(null));
    }

    /** Todas las tablas se leen en la misma foto de la base de datos. */
    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public CopiaDTO.Archivo crear() {
        byte[] zip = empaquetar();
        copiaPort.anotarCopia(Instant.now());
        return new CopiaDTO.Archivo("ruraltracker-copia-" + FECHA.format(LocalDateTime.now()) + ".zip", zip);
    }

    /** Sustituye todos los datos por los de la copia. Si algo falla no cambia nada. */
    @Transactional
    public void restaurar(byte[] zip) {
        Map<String, byte[]> archivos = desempaquetar(zip);
        int version = version(archivos.get(INDICE));
        if (version > copiaPort.versionEsquema()) {
            throw error("Esta copia es de una versión más nueva de RuralTracker: actualiza el programa");
        }
        // Una copia antigua puede no traer tablas añadidas después; una de la versión actual, todas
        boolean completa = copiaPort.tablas().stream().allMatch(t -> archivos.containsKey(t + ".csv"));
        if (version == copiaPort.versionEsquema() && !completa) throw error("La copia está incompleta");

        // Por si se ha elegido un archivo equivocado, lo que había se guarda antes en este ordenador
        copiaPort.guardarCopiaPrevia("antes-de-restaurar-" + FECHA.format(LocalDateTime.now()) + ".zip", empaquetar());
        copiaPort.vaciar();
        for (String tabla : copiaPort.tablas()) {
            byte[] csv = archivos.get(tabla + ".csv");
            if (csv != null) copiaPort.importar(tabla, csv);
        }
    }

    private byte[] empaquetar() {
        var salida = new ByteArrayOutputStream();
        try (var zip = new ZipOutputStream(salida)) {
            anadir(zip, INDICE, ("version=" + copiaPort.versionEsquema()).getBytes(StandardCharsets.UTF_8));
            for (String tabla : copiaPort.tablas()) {
                anadir(zip, tabla + ".csv", copiaPort.exportar(tabla));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return salida.toByteArray();
    }

    private static void anadir(ZipOutputStream zip, String nombre, byte[] contenido) throws IOException {
        zip.putNextEntry(new ZipEntry(nombre));
        zip.write(contenido);
        zip.closeEntry();
    }

    private static Map<String, byte[]> desempaquetar(byte[] contenido) {
        var archivos = new HashMap<String, byte[]>();
        try (var zip = new ZipInputStream(new ByteArrayInputStream(contenido))) {
            for (ZipEntry entrada = zip.getNextEntry(); entrada != null; entrada = zip.getNextEntry()) {
                archivos.put(entrada.getName(), zip.readAllBytes());
            }
        } catch (IOException e) {
            throw error("El archivo está dañado");
        }
        return archivos;
    }

    private static int version(byte[] indice) {
        String texto = indice == null ? "" : new String(indice, StandardCharsets.UTF_8).trim();
        if (!texto.matches("version=\\d{1,6}")) throw error("El archivo no es una copia de RuralTracker");
        return Integer.parseInt(texto.substring("version=".length()));
    }

    private static ResponseStatusException error(String mensaje) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensaje);
    }
}
