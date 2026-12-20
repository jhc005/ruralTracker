package com.ruraltracker;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import java.io.IOException;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/** Endpoints de propiedades contra un PostgreSQL temporal. No toca Supabase. */
@SpringBootTest(properties = {"spring.config.import=", "SUPABASE_URL=http://localhost:9"})
@AutoConfigureMockMvc
class PropiedadControllerTest {

    @DynamicPropertySource
    static void baseDeDatos(DynamicPropertyRegistry r) throws IOException {
        EmbeddedPostgres pg = EmbeddedPostgres.start();
        r.add("DB_URL", () -> pg.getJdbcUrl("postgres", "postgres"));
        r.add("DB_USER", () -> "postgres");
        r.add("DB_PASSWORD", () -> "postgres");
    }

    @Autowired MockMvc mvc;

    private static RequestPostProcessor como(UUID sub) {
        return jwt().jwt(j -> j.subject(sub.toString()).claim("email", sub + "@example.test"));
    }

    private String crear(UUID sub, String nombre) throws Exception {
        String json = mvc.perform(post("/api/propiedades").with(como(sub)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"" + nombre + "\",\"capacidad\":6,\"localidad\":\"Ávila\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value(nombre))
                .andExpect(jsonPath("$.activa").value(true))
                .andReturn().getResponse().getContentAsString();
        return json.replaceAll(".*\"id\":\"([^\"]+)\".*", "$1");
    }

    @Test
    void sinTokenDevuelve401() throws Exception {
        mvc.perform(get("/api/propiedades")).andExpect(status().isUnauthorized());
    }

    @Test
    void creaListaYEditaLasCasasDelPropietario() throws Exception {
        UUID ana = UUID.randomUUID();
        String id = crear(ana, "Los Cerezos");
        crear(ana, "Los Cerezos Dos");

        mvc.perform(get("/api/propiedades").with(como(ana)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nombre").value("Los Cerezos"));

        mvc.perform(put("/api/propiedades/" + id).with(como(ana)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Los Cerezos\",\"capacidad\":8,\"activa\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.capacidad").value(8))
                .andExpect(jsonPath("$.activa").value(false));
    }

    @Test
    void unPropietarioNoVeNiEditaLasCasasDeOtro() throws Exception {
        UUID ana = UUID.randomUUID(), luis = UUID.randomUUID();
        String casaDeAna = crear(ana, "Casa de Ana");

        mvc.perform(get("/api/propiedades").with(como(luis)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/api/propiedades/" + casaDeAna).with(como(luis))).andExpect(status().isNotFound());
        mvc.perform(put("/api/propiedades/" + casaDeAna).with(como(luis)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Robada\",\"capacidad\":2}"))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/propiedades/" + casaDeAna).with(como(ana)))
                .andExpect(jsonPath("$.nombre").value("Casa de Ana"));
    }

    @Test
    void sePuedeEliminarUnaCasaPeroSoloLaPropia() throws Exception {
        UUID ana = UUID.randomUUID(), luis = UUID.randomUUID();
        String casa = crear(ana, "Casa de Ana");

        // Otro propietario no puede borrarla ni saber que existe
        mvc.perform(delete("/api/propiedades/" + casa).with(como(luis))).andExpect(status().isNotFound());
        mvc.perform(get("/api/propiedades/" + casa).with(como(ana))).andExpect(status().isOk());

        // Su dueña sí, y después ya no existe
        mvc.perform(delete("/api/propiedades/" + casa).with(como(ana))).andExpect(status().isNoContent());
        mvc.perform(get("/api/propiedades/" + casa).with(como(ana))).andExpect(status().isNotFound());
        mvc.perform(delete("/api/propiedades/" + casa).with(como(ana))).andExpect(status().isNotFound());
    }

    @Test
    void rechazaNombreVacioOCapacidadCero() throws Exception {
        UUID ana = UUID.randomUUID();
        for (String malo : new String[] {"{\"nombre\":\"\",\"capacidad\":4}", "{\"nombre\":\"X\",\"capacidad\":0}"}) {
            mvc.perform(post("/api/propiedades").with(como(ana)).contentType(MediaType.APPLICATION_JSON).content(malo))
                    .andExpect(status().isBadRequest());
        }
    }
}
