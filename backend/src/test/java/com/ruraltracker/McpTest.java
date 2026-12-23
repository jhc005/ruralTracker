package com.ruraltracker;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** El servidor MCP contra un PostgreSQL temporal. No toca Supabase. */
@SpringBootTest(properties = {"spring.config.import=", "SUPABASE_URL=http://localhost:9"})
@AutoConfigureMockMvc
class McpTest {

    @DynamicPropertySource
    static void baseDeDatos(DynamicPropertyRegistry r) throws IOException {
        EmbeddedPostgres pg = EmbeddedPostgres.start();
        r.add("DB_URL", () -> pg.getJdbcUrl("postgres", "postgres"));
        r.add("DB_USER", () -> "postgres");
        r.add("DB_PASSWORD", () -> "postgres");
    }

    /** Herramienta que solo existe en este test: intenta escribir, como haría un error futuro. */
    @TestConfiguration
    static class HerramientaQueEscribe {
        @Bean
        Escritora escritora(JdbcTemplate jdbc) {
            return new Escritora(jdbc);
        }
    }

    static class Escritora {
        private final JdbcTemplate jdbc;

        Escritora(JdbcTemplate jdbc) {
            this.jdbc = jdbc;
        }

        @McpTool(name = "intento_de_escritura", description = "solo test")
        public String escribir() {
            jdbc.update("insert into usuario (auth_user_id, email) values (gen_random_uuid(), 'intruso@example.test')");
            return "escrito";
        }
    }

    @Autowired JdbcTemplate jdbc;
    @Autowired MockMvc mvc;
    @MockitoBean JwtDecoder decodificador;

    /** Token de una IA conectada: como el de la web, pero con client_id. */
    private String tokenDeIa(UUID sub) {
        String token = "token-" + sub;
        when(decodificador.decode(anyString())).thenReturn(Jwt.withTokenValue(token).header("alg", "ES256")
                .subject(sub.toString()).claim("email", sub + "@example.test").claim("client_id", "ia-de-prueba").build());
        return "Bearer " + token;
    }

    private String mcp(String autorizacion, String metodo, String parametros) throws Exception {
        return mvc.perform(post("/mcp").header("Authorization", autorizacion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON, MediaType.TEXT_EVENT_STREAM)
                        .content("{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"" + metodo + "\",\"params\":" + parametros + "}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
    }

    @Test
    void sinTokenIndicaDondeIniciarSesion() throws Exception {
        String cabecera = mvc.perform(post("/mcp")).andExpect(status().isUnauthorized())
                .andReturn().getResponse().getHeader("WWW-Authenticate");
        assertThat(cabecera).contains("resource_metadata=").contains("/.well-known/oauth-protected-resource/mcp");

        String datos = mvc.perform(get("/.well-known/oauth-protected-resource/mcp")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(datos).contains("http://localhost/mcp").contains("http://localhost:9/auth/v1");
    }

    @Test
    void ofreceSoloConsultas() throws Exception {
        String lista = mcp(tokenDeIa(UUID.randomUUID()), "tools/list", "{}");
        assertThat(lista)
                .contains("listar_casas", "listar_reservas", "buscar_huespedes", "listar_gastos",
                        "listar_gastos_recurrentes", "dinero_cobrado")
                .doesNotContain("eliminar", "borrar", "crear");
    }

    @Test
    void cadaPropietarioVeSoloSusCasas() throws Exception {
        UUID ana = UUID.randomUUID();
        mvc.perform(post("/api/propiedades").with(jwt().jwt(j -> j.subject(ana.toString()).claim("email", "ana@example.test")))
                .contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"Casa de Ana\",\"capacidad\":4}"))
                .andExpect(status().isCreated());

        String llamada = "{\"name\":\"listar_casas\",\"arguments\":{}}";
        assertThat(mcp(tokenDeIa(ana), "tools/call", llamada)).contains("Casa de Ana");
        assertThat(mcp(tokenDeIa(UUID.randomUUID()), "tools/call", llamada)).doesNotContain("Casa de Ana");
    }

    private int contar(String consulta, Object... valores) {
        return jdbc.queryForObject("select count(*) from " + consulta, Integer.class, valores);
    }

    private void crearPorLaWeb(UUID sub, String url, String json) throws Exception {
        mvc.perform(post(url).with(jwt().jwt(j -> j.subject(sub.toString()).claim("email", sub + "@example.test")))
                .contentType(MediaType.APPLICATION_JSON).content(json)).andExpect(status().isCreated());
    }

    @Test
    void porMcpLaBaseDeDatosRechazaCualquierEscritura() throws Exception {
        String respuesta = mcp(tokenDeIa(UUID.randomUUID()), "tools/call",
                "{\"name\":\"intento_de_escritura\",\"arguments\":{}}");
        assertThat(respuesta).contains("\"isError\":true");
        assertThat(contar("usuario where email = 'intruso@example.test'")).isZero();
    }

    @Test
    void consultarNoCreaElUsuario() throws Exception {
        UUID nuevo = UUID.randomUUID();
        assertThat(mcp(tokenDeIa(nuevo), "tools/call", "{\"name\":\"listar_casas\",\"arguments\":{}}"))
                .contains("Entra primero en la web");
        assertThat(contar("usuario where auth_user_id = ?", nuevo)).isZero();
    }

    @Test
    void consultarGastosNoApuntaLosRecurrentes() throws Exception {
        UUID ana = UUID.randomUUID();
        crearPorLaWeb(ana, "/api/gastos/recurrentes", "{\"categoria\":\"LUZ\",\"concepto\":\"Recibo inventado\","
                + "\"importe\":10,\"periodicidad\":\"MENSUAL\",\"fechaInicio\":\"2026-01-01\"}");
        jdbc.update("delete from gasto where concepto = 'Recibo inventado'");
        jdbc.update("update gasto_recurrente set generado_hasta = null where concepto = 'Recibo inventado'");

        String token = tokenDeIa(ana);
        mcp(token, "tools/call", "{\"name\":\"listar_gastos\",\"arguments\":"
                + "{\"desde\":\"2026-01-01\",\"hasta\":\"2027-01-01\"}}");
        mcp(token, "tools/call", "{\"name\":\"listar_gastos_recurrentes\",\"arguments\":{}}");

        assertThat(contar("gasto where concepto = 'Recibo inventado'")).isZero();
        assertThat(contar("gasto_recurrente where concepto = 'Recibo inventado' and generado_hasta is null")).isOne();
    }

    @Test
    void unaIaNoPuedeUsarLaApiDeLaWeb() throws Exception {
        String token = tokenDeIa(UUID.randomUUID());
        for (var peticion : List.of(get("/api/propiedades"), post("/api/propiedades"),
                delete("/api/propiedades/" + UUID.randomUUID()), post("/cualquier-otra"))) {
            mvc.perform(peticion.header("Authorization", token)).andExpect(status().isForbidden());
        }
    }
}
