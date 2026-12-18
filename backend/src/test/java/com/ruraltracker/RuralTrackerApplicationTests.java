package com.ruraltracker;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import java.io.IOException;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/** Arranca la app contra un PostgreSQL temporal. No toca Supabase. */
@SpringBootTest(properties = {"spring.config.import=", "SUPABASE_URL=http://localhost:9"})
@AutoConfigureMockMvc
class RuralTrackerApplicationTests {

    @DynamicPropertySource
    static void baseDeDatos(DynamicPropertyRegistry r) throws IOException {
        EmbeddedPostgres pg = EmbeddedPostgres.start();
        r.add("DB_URL", () -> pg.getJdbcUrl("postgres", "postgres"));
        r.add("DB_USER", () -> "postgres");
        r.add("DB_PASSWORD", () -> "postgres");
    }

    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;

    @Test
    void sinTokenDevuelve401() throws Exception {
        mvc.perform(get("/api/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void elPrimerAccesoCreaElUsuarioUnaSolaVez() throws Exception {
        UUID sub = UUID.randomUUID();
        for (int i = 0; i < 2; i++) {
            mvc.perform(get("/api/me").with(jwt().jwt(j -> j.subject(sub.toString()).claim("email", "test@example.test"))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.email").value("test@example.test"));
        }
        assertEquals(1, jdbc.queryForObject("select count(*) from usuario where auth_user_id = ?", Integer.class, sub));
    }

    @Test
    void unGastoNoPuedeApuntarALaCasaDeOtro() {
        UUID ana = nuevoUsuario(), luis = nuevoUsuario();
        UUID casaDeAna = jdbc.queryForObject(
                "insert into propiedad (usuario_id, nombre, capacidad) values (?, 'Casa', 4) returning id", UUID.class, ana);
        assertThrows(DataIntegrityViolationException.class, () -> jdbc.update(
                "insert into gasto (usuario_id, propiedad_id, categoria, concepto, importe, fecha) values (?, ?, 'LUZ', 'x', 10, current_date)",
                luis, casaDeAna));
    }

    @Test
    void elMensajeDelPortalNoSeDuplicaYSoloEnlazaLoDelMismoPropietario() {
        UUID ana = nuevoUsuario(), luis = nuevoUsuario();
        UUID casa = jdbc.queryForObject(
                "insert into propiedad (usuario_id, nombre, capacidad) values (?, 'Casa', 4) returning id", UUID.class, ana);
        UUID reserva = jdbc.queryForObject(
                "insert into reserva (propiedad_id, usuario_id, fecha_entrada, fecha_salida) values (?, ?, '2027-06-01', '2027-06-03') returning id",
                UUID.class, casa, ana);
        String insertar = "insert into mensaje_portal (usuario_id, portal, id_externo, cuerpo, reserva_id) values (?, 'BOOKING', ?, 'Nueva reserva de Marta', ?)";

        // Cada portal puede llamar de forma distinta a la misma casa
        jdbc.update("insert into conexion_ical (propiedad_id, plataforma, url, nombre_anuncio) values (?, 'BOOKING', 'https://example.test/a.ics', 'Los Cerezos Dos')", casa);
        assertEquals("Los Cerezos Dos", jdbc.queryForObject(
                "select nombre_anuncio from conexion_ical where propiedad_id = ?", String.class, casa));

        // Entra como pendiente de analizar
        UUID mensaje = jdbc.queryForObject(insertar + " returning id", UUID.class, ana, "<abc@booking.test>", reserva);
        assertEquals("PENDIENTE", jdbc.queryForObject("select estado from mensaje_portal where id = ?", String.class, mensaje));

        // El mismo correo dos veces se rechaza, pero otro propietario puede tener el mismo Message-ID
        assertThrows(DataIntegrityViolationException.class, () -> jdbc.update(insertar, ana, "<abc@booking.test>", null));
        assertEquals(1, jdbc.update(insertar, luis, "<abc@booking.test>", null));

        // No se puede enlazar la reserva de otro propietario
        assertThrows(DataIntegrityViolationException.class, () -> jdbc.update(insertar, luis, "<otro@booking.test>", reserva));

        // Un estado inventado se rechaza
        assertThrows(DataIntegrityViolationException.class,
                () -> jdbc.update("update mensaje_portal set estado = 'HECHO' where id = ?", mensaje));

        // La propuesta de la IA se guarda como JSON y se puede consultar
        jdbc.update("update mensaje_portal set estado = 'ANALIZADO', datos_extraidos = ?::jsonb where id = ?",
                "{\"huesped\":{\"nombre\":\"Marta\"}}", mensaje);
        assertEquals("Marta", jdbc.queryForObject(
                "select datos_extraidos -> 'huesped' ->> 'nombre' from mensaje_portal where id = ?", String.class, mensaje));

        // Si se borra la reserva, el mensaje se conserva
        jdbc.update("delete from reserva where id = ?", reserva);
        assertNull(jdbc.queryForObject("select reserva_id from mensaje_portal where id = ?", UUID.class, mensaje));
    }

    private UUID nuevoUsuario() {
        return jdbc.queryForObject(
                "insert into usuario (auth_user_id, email) values (gen_random_uuid(), 'x@example.test') returning id", UUID.class);
    }
}
