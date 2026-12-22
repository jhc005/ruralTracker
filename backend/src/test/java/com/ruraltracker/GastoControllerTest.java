package com.ruraltracker;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/** Gastos puntuales y recurrentes contra un PostgreSQL temporal. No toca Supabase. */
@SpringBootTest(properties = {"spring.config.import=", "SUPABASE_URL=http://localhost:9"})
@AutoConfigureMockMvc
class GastoControllerTest {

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

    private ResultActions enviar(UUID sub, String metodo, String url, String json) throws Exception {
        var peticion = switch (metodo) {
            case "POST" -> post(url);
            case "PUT" -> put(url);
            default -> throw new IllegalArgumentException(metodo);
        };
        return mvc.perform(peticion.with(como(sub)).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private String idDe(ResultActions respuesta) throws Exception {
        return JsonPath.read(respuesta.andReturn().getResponse().getContentAsString(), "$.id");
    }

    private String nuevaCasa(UUID sub) throws Exception {
        return idDe(enviar(sub, "POST", "/api/propiedades", "{\"nombre\":\"Casa\",\"capacidad\":6}").andExpect(status().isCreated()));
    }

    private static final LocalDate HOY = LocalDate.now(ZoneId.of("Europe/Madrid"));
    private static final String TODO = "/api/gastos?desde=2000-01-01&hasta=2100-01-01";

    private static String gasto(String concepto, String importe, String fecha, String extra) {
        return "{\"categoria\":\"LUZ\",\"concepto\":\"" + concepto + "\",\"importe\":" + importe
                + ",\"fecha\":\"" + fecha + "\"" + extra + "}";
    }

    private static String recurrente(LocalDate inicio, String extra) {
        return "{\"categoria\":\"INTERNET\",\"concepto\":\"Fibra\",\"importe\":30,\"periodicidad\":\"MENSUAL\",\"fechaInicio\":\""
                + inicio + "\"" + extra + "}";
    }

    @Test
    void seCreanEditanFiltranPorFechaYBorran() throws Exception {
        UUID ana = UUID.randomUUID();
        String casa = nuevaCasa(ana);

        String id = idDe(enviar(ana, "POST", "/api/gastos",
                gasto("Luz enero", "45.50", "2027-01-10", ",\"propiedadId\":\"" + casa + "\"")).andExpect(status().isCreated()));
        enviar(ana, "POST", "/api/gastos", gasto("Luz febrero", "50", "2027-02-01", "")).andExpect(status().isCreated());

        mvc.perform(get("/api/gastos?desde=2027-01-01&hasta=2027-02-01").with(como(ana)))
                .andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].importe").value(45.50));

        enviar(ana, "PUT", "/api/gastos/" + id, gasto("Luz", "40", "2027-01-11", ""))
                .andExpect(status().isOk()).andExpect(jsonPath("$.importe").value(40));
        mvc.perform(delete("/api/gastos/" + id).with(como(ana))).andExpect(status().isNoContent());
        mvc.perform(get(TODO).with(como(ana))).andExpect(jsonPath("$.length()").value(1));

        enviar(ana, "POST", "/api/gastos", gasto("Mal", "0", "2027-01-10", "")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/gastos?desde=2027-02-01&hasta=2027-01-01").with(como(ana))).andExpect(status().isBadRequest());
    }

    @Test
    void unPropietarioNoVeNiTocaLosGastosDeOtro() throws Exception {
        UUID ana = UUID.randomUUID();
        UUID luis = UUID.randomUUID();
        String casa = nuevaCasa(ana);
        String id = idDe(enviar(ana, "POST", "/api/gastos", gasto("Luz", "10", "2027-01-10", "")));
        String rec = idDe(enviar(ana, "POST", "/api/gastos/recurrentes", recurrente(HOY.plusMonths(1), "")));

        mvc.perform(get(TODO).with(como(luis))).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/api/gastos/recurrentes").with(como(luis))).andExpect(jsonPath("$.length()").value(0));
        enviar(luis, "PUT", "/api/gastos/" + id, gasto("X", "1", "2027-01-10", "")).andExpect(status().isNotFound());
        mvc.perform(delete("/api/gastos/" + id).with(como(luis))).andExpect(status().isNotFound());
        enviar(luis, "PUT", "/api/gastos/recurrentes/" + rec, recurrente(HOY, "")).andExpect(status().isNotFound());
        mvc.perform(delete("/api/gastos/recurrentes/" + rec).with(como(luis))).andExpect(status().isNotFound());
        enviar(luis, "POST", "/api/gastos", gasto("X", "1", "2027-01-10", ",\"propiedadId\":\"" + casa + "\""))
                .andExpect(status().isNotFound());
    }

    @Test
    void unRecurrenteApuntaLosMesesVencidosUnaSolaVez() throws Exception {
        UUID ana = UUID.randomUUID();
        LocalDate inicio = HOY.minusMonths(2);
        String rec = idDe(enviar(ana, "POST", "/api/gastos/recurrentes", recurrente(inicio, "")).andExpect(status().isCreated()));

        // Dos meses atrás, el anterior y el de hoy; consultar otra vez no duplica
        mvc.perform(get(TODO).with(como(ana))).andExpect(jsonPath("$.length()").value(3));
        String json = mvc.perform(get(TODO).with(como(ana))).andExpect(jsonPath("$.length()").value(3))
                .andReturn().getResponse().getContentAsString();

        // Un apunte borrado no vuelve a aparecer
        mvc.perform(delete("/api/gastos/" + JsonPath.read(json, "$[0].id")).with(como(ana))).andExpect(status().isNoContent());
        mvc.perform(get(TODO).with(como(ana))).andExpect(jsonPath("$.length()").value(2));

        // No se puede mover un apunte encima de otro del mismo recurrente
        enviar(ana, "PUT", "/api/gastos/" + JsonPath.read(json, "$[1].id"), gasto("Fibra", "30", HOY.toString(), ""))
                .andExpect(status().isConflict());

        // Cambiar el importe no toca lo ya apuntado
        enviar(ana, "PUT", "/api/gastos/recurrentes/" + rec, recurrente(inicio, ",\"activo\":false"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.activo").value(false));
        mvc.perform(get(TODO).with(como(ana))).andExpect(jsonPath("$.length()").value(2));

        // Borrar la plantilla conserva los gastos
        mvc.perform(delete("/api/gastos/recurrentes/" + rec).with(como(ana))).andExpect(status().isNoContent());
        mvc.perform(get(TODO).with(como(ana))).andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void reactivarNoApuntaLoPausadoYElFinNoPuedeSerAnteriorAlInicio() throws Exception {
        UUID ana = UUID.randomUUID();
        LocalDate inicio = HOY.minusMonths(3).minusDays(1);
        String rec = idDe(enviar(ana, "POST", "/api/gastos/recurrentes", recurrente(inicio, ",\"activo\":false")));
        mvc.perform(get(TODO).with(como(ana))).andExpect(jsonPath("$.length()").value(0));

        enviar(ana, "PUT", "/api/gastos/recurrentes/" + rec, recurrente(inicio, ",\"activo\":true")).andExpect(status().isOk());
        mvc.perform(get(TODO).with(como(ana))).andExpect(jsonPath("$.length()").value(0));

        enviar(ana, "POST", "/api/gastos/recurrentes", recurrente(HOY, ",\"fechaFin\":\"" + HOY.minusDays(1) + "\""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void losApuntesDeUnRecurrenteConservanSuCasa() throws Exception {
        UUID ana = UUID.randomUUID();
        String casa = nuevaCasa(ana);
        enviar(ana, "POST", "/api/gastos/recurrentes", recurrente(HOY, ",\"propiedadId\":\"" + casa + "\""))
                .andExpect(status().isCreated());
        mvc.perform(get(TODO).with(como(ana)))
                .andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].propiedadId").value(casa));
    }
}
