package com.ruraltracker;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/** Modo local: sin Supabase ni inicio de sesión, pero cerrado a lo que venga de fuera. */
@SpringBootTest(properties = "spring.config.import=")
@AutoConfigureMockMvc
@ActiveProfiles("local")
class ModoLocalTest {

    @DynamicPropertySource
    static void baseDeDatos(DynamicPropertyRegistry r) throws IOException {
        EmbeddedPostgres pg = EmbeddedPostgres.start();
        r.add("LOCAL_DB_URL", () -> pg.getJdbcUrl("postgres", "postgres"));
        r.add("LOCAL_DB_USER", () -> "postgres");
        r.add("LOCAL_DB_PASSWORD", () -> "postgres");
    }

    private static final String CASA = "{\"nombre\":\"Casa de prueba\",\"capacidad\":4}";

    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;

    @Test
    void sinTokenSeEntraSiempreComoElMismoPropietario() throws Exception {
        mvc.perform(post("/api/propiedades").header("Origin", "http://localhost")
                        .contentType(MediaType.APPLICATION_JSON).content(CASA))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/propiedades"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Casa de prueba"));
        mvc.perform(get("/api/me")).andExpect(status().isOk());

        assertEquals(1, jdbc.queryForObject("select count(*) from usuario", Integer.class));
    }

    @Test
    void rechazaLoQueVieneDeOtraWeb() throws Exception {
        for (String origen : new String[] {
                "https://mala.example.test", "http://localhost.example.test", "null", "http://localhost:3000"}) {
            mvc.perform(post("/api/propiedades").header("Origin", origen)
                            .contentType(MediaType.APPLICATION_JSON).content(CASA))
                    .andExpect(status().isForbidden());
        }
        mvc.perform(get("/api/propiedades").header("Sec-Fetch-Site", "cross-site")).andExpect(status().isForbidden());
    }

    @Test
    void rechazaPeticionesDirigidasAOtroNombreDeEquipo() throws Exception {
        mvc.perform(get("/api/propiedades").with(peticion -> {
            peticion.setServerName("mala.example.test");
            return peticion;
        })).andExpect(status().isForbidden());
    }

    @Test
    void entregaLaPantallaAlAbrirORecargarCualquierRuta() throws Exception {
        for (String ruta : new String[] {"/gastos", "/reservas", "/oauth/consent"}) {
            mvc.perform(get(ruta))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("Pantalla de prueba")));
        }
    }

    @Test
    void loQueNoExisteNoSeConfundeConUnaPantalla() throws Exception {
        mvc.perform(get("/api/no-existe")).andExpect(status().isNotFound());
        mvc.perform(get("/assets/falta.js")).andExpect(status().isNotFound());
    }

    @Test
    void noHayMcp() throws Exception {
        mvc.perform(post("/mcp").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isNotFound());
    }
}
