package com.ruraltracker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ruraltracker.copia.domain.outport.CopiaRepositoryPort;
import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/** Copia de seguridad y restauración de la versión local, con datos inventados. */
@SpringBootTest(properties = "spring.config.import=")
@AutoConfigureMockMvc
@ActiveProfiles("local")
class CopiaTest {

    @TempDir static Path carpeta;

    @DynamicPropertySource
    static void baseDeDatos(DynamicPropertyRegistry r) throws IOException {
        EmbeddedPostgres pg = EmbeddedPostgres.builder()
                .setLocaleConfig("encoding", "UTF8").setLocaleConfig("locale", "C").start();
        r.add("LOCAL_DB_URL", () -> pg.getJdbcUrl("postgres", "postgres"));
        r.add("LOCAL_DB_USER", () -> "postgres");
        r.add("LOCAL_DB_PASSWORD", () -> "postgres");
        r.add("ruraltracker.local.carpeta-datos", () -> carpeta.toString());
    }

    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired CopiaRepositoryPort copiaPort;

    /** Textos con comas, comillas, saltos de línea, tildes y la diferencia entre vacío y sin valor. */
    private static final String NOTAS = "Llega tarde, \"con perro\"\nAño ñandú €";

    @BeforeEach
    void datos() {
        jdbc.execute("truncate table usuario cascade");
        var usuario = jdbc.queryForObject("insert into usuario (auth_user_id, email, nombre) values "
                + "('00000000-0000-0000-0000-000000000001', 'propietario@example.test', '') returning id", java.util.UUID.class);
        var casa = jdbc.queryForObject("insert into propiedad (usuario_id, nombre, capacidad) "
                + "values (?, 'Casa de prueba', 4) returning id", java.util.UUID.class, usuario);
        var reserva = jdbc.queryForObject("insert into reserva (propiedad_id, usuario_id, fecha_entrada, fecha_salida, notas) "
                + "values (?, ?, '2027-06-01', '2027-06-03', ?) returning id", java.util.UUID.class, casa, usuario, NOTAS);
        jdbc.update("insert into pago (reserva_id, importe, fecha, metodo, concepto) "
                + "values (?, 100, '2027-05-01', 'EFECTIVO', 'SENAL')", reserva);
    }

    @Test
    void laListaDeTablasIncluyeTodasLasDeLaBaseDeDatos() {
        var reales = jdbc.queryForList("select table_name from information_schema.tables where table_schema = 'public' "
                + "and table_name <> 'flyway_schema_history'", String.class);
        assertEquals(new HashSet<>(reales), new HashSet<>(copiaPort.tablas()));
    }

    @Test
    void guardaUnaCopiaYRecuperaExactamenteLosMismosDatos() throws Exception {
        List<List<Map<String, Object>>> antes = contenido();
        byte[] copia = copiar();
        mvc.perform(get("/api/copias")).andExpect(status().isOk()).andExpect(jsonPath("$.ultimaCopia").isString());

        jdbc.update("delete from propiedad");
        jdbc.update("update usuario set nombre = 'Otro'");
        restaurar(copia, 204);

        assertEquals(antes, contenido());
        try (var archivos = Files.list(carpeta)) {
            assertTrue(archivos.anyMatch(a -> a.getFileName().toString().startsWith("antes-de-restaurar-")));
        }
    }

    @Test
    void unArchivoQueNoValeNoCambiaNada() throws Exception {
        byte[] copia = copiar();
        List<List<Map<String, Object>>> antes = contenido();

        restaurar("no es un zip".getBytes(StandardCharsets.UTF_8), 400);
        restaurar(cambiar(copia, "ruraltracker.txt", "version=999"), 400);
        // Falla a mitad de la carga, cuando las tablas ya se habían vaciado
        restaurar(cambiar(copia, "pago.csv", "id,reserva_id\nroto,roto\n"), 400);
        restaurar(cambiar(copia, "pago.csv", "columna_inventada\nx\n"), 400);

        assertEquals(antes, contenido());
    }

    private List<List<Map<String, Object>>> contenido() {
        return copiaPort.tablas().stream().map(t -> jdbc.queryForList("select * from " + t + " order by 1")).toList();
    }

    private byte[] copiar() throws Exception {
        return mvc.perform(post("/api/copias")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsByteArray();
    }

    private void restaurar(byte[] copia, int esperado) throws Exception {
        mvc.perform(post("/api/copias/restaurar").contentType("application/zip").content(copia))
                .andExpect(status().is(esperado));
    }

    private static byte[] cambiar(byte[] zip, String archivo, String nuevo) throws IOException {
        var salida = new ByteArrayOutputStream();
        try (var entrada = new ZipInputStream(new ByteArrayInputStream(zip));
             var copia = new ZipOutputStream(salida)) {
            for (ZipEntry e = entrada.getNextEntry(); e != null; e = entrada.getNextEntry()) {
                byte[] contenido = entrada.readAllBytes();
                copia.putNextEntry(new ZipEntry(e.getName()));
                copia.write(e.getName().equals(archivo) ? nuevo.getBytes(StandardCharsets.UTF_8) : contenido);
            }
        }
        return salida.toByteArray();
    }
}
