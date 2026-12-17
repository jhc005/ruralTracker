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

    private UUID nuevoUsuario() {
        return jdbc.queryForObject(
                "insert into usuario (auth_user_id, email) values (gen_random_uuid(), 'x@example.test') returning id", UUID.class);
    }
}
