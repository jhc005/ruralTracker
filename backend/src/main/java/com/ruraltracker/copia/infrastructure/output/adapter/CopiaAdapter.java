package com.ruraltracker.copia.infrastructure.output.adapter;

import com.ruraltracker.copia.domain.outport.CopiaRepositoryPort;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.postgresql.PGConnection;
import org.postgresql.copy.CopyManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/** Lee y escribe las tablas con COPY de PostgreSQL, dentro de la transacción del servicio. */
@Component
@Profile("local")
public class CopiaAdapter implements CopiaRepositoryPort {

    /** En orden de carga (primero las referenciadas). Una tabla nueva hay que añadirla aquí. */
    private static final List<String> TABLAS = List.of("usuario", "propiedad", "conexion_ical", "huesped",
            "reserva", "pago", "gasto_recurrente", "gasto", "mensaje_portal");

    private final DataSource datos;
    private final JdbcTemplate jdbc;
    private final Path carpeta;

    public CopiaAdapter(DataSource datos, JdbcTemplate jdbc,
                        @Value("${ruraltracker.local.carpeta-datos}") Path carpeta) {
        this.datos = datos;
        this.jdbc = jdbc;
        this.carpeta = carpeta;
    }

    @Override
    public List<String> tablas() {
        return TABLAS;
    }

    @Override
    public int versionEsquema() {
        return jdbc.queryForObject(
                "select coalesce(max(version::int), 0) from flyway_schema_history where success", Integer.class);
    }

    @Override
    public byte[] exportar(String tabla) {
        var salida = new ByteArrayOutputStream();
        copiar(copia -> copia.copyOut("copy " + tabla + " to stdout (format csv, header true)", salida));
        return salida.toByteArray();
    }

    @Override
    public void vaciar() {
        jdbc.execute("truncate table " + String.join(", ", TABLAS));
    }

    @Override
    public void importar(String tabla, byte[] csv) {
        String cabecera = new String(csv, StandardCharsets.UTF_8).lines().findFirst().orElse("");
        List<String> columnas = List.of(cabecera.split(","));
        // La cabecera viene del archivo: solo se aceptan columnas que la tabla tenga de verdad
        List<String> reales = jdbc.queryForList("select column_name from information_schema.columns "
                + "where table_schema = current_schema() and table_name = ?", String.class, tabla);
        if (!reales.containsAll(columnas)) throw noValida();

        copiar(copia -> copia.copyIn("copy " + tabla + " (" + String.join(", ", columnas)
                + ") from stdin (format csv, header true)", new ByteArrayInputStream(csv)));
    }

    @Override
    public Optional<Instant> ultimaCopia() {
        Path archivo = carpeta.resolve("ultima-copia.txt");
        if (!Files.exists(archivo)) return Optional.empty();
        try {
            return Optional.of(Instant.parse(Files.readString(archivo).trim()));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public void anotarCopia(Instant momento) {
        escribir("ultima-copia.txt", momento.toString().getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public void guardarCopiaPrevia(String nombre, byte[] copia) {
        escribir(nombre, copia);
    }

    private void escribir(String nombre, byte[] contenido) {
        try {
            Files.createDirectories(carpeta);
            Files.write(carpeta.resolve(nombre), contenido);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private interface Copia {
        void ejecutar(CopyManager copia) throws SQLException, IOException;
    }

    private void copiar(Copia operacion) {
        Connection conexion = DataSourceUtils.getConnection(datos);
        try {
            operacion.ejecutar(conexion.unwrap(PGConnection.class).getCopyAPI());
        } catch (SQLException e) {
            throw noValida();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } finally {
            DataSourceUtils.releaseConnection(conexion, datos);
        }
    }

    private static ResponseStatusException noValida() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se ha podido leer la copia: está dañada");
    }
}
