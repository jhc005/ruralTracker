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

/** Reservas, huéspedes y pagos contra un PostgreSQL temporal. No toca Supabase. */
@SpringBootTest(properties = {"spring.config.import=", "SUPABASE_URL=http://localhost:9"})
@AutoConfigureMockMvc
class ReservaControllerTest {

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

    private static String reserva(String casa, String entrada, String salida, String extra) {
        return "{\"propiedadId\":\"" + casa + "\",\"fechaEntrada\":\"" + entrada + "\",\"fechaSalida\":\"" + salida + "\""
                + (extra.isEmpty() ? "" : "," + extra) + "}";
    }

    @Test
    void laFichaGuardaElHuespedYCalculaNochesYTotal() throws Exception {
        UUID ana = UUID.randomUUID();
        String casa = nuevaCasa(ana);

        enviar(ana, "POST", "/api/reservas", reserva(casa, "2027-06-10", "2027-06-14",
                "\"origen\":\"AIRBNB\",\"numAdultos\":2,\"numNinos\":1,\"precioNoche\":100,\"suplemento\":20,"
                        + "\"comoNosConocio\":\"Instagram\",\"recomendado\":true,\"fianza\":150,"
                        + "\"huesped\":{\"nombre\":\"Marta Prueba\",\"dni\":\"00000000T\",\"localidad\":\"Ávila\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.noches").value(4))
                .andExpect(jsonPath("$.total").value(420.00))
                .andExpect(jsonPath("$.restoPorPagar").value(420.00))
                .andExpect(jsonPath("$.pagada").value(false))
                .andExpect(jsonPath("$.repite").value(false))
                .andExpect(jsonPath("$.estado").value("CONFIRMADA"))
                .andExpect(jsonPath("$.huesped.nombre").value("Marta Prueba"))
                .andExpect(jsonPath("$.comoNosConocio").value("Instagram"));

        // Solo la casa y las fechas son obligatorias
        enviar(ana, "POST", "/api/reservas", reserva(casa, "2027-07-01", "2027-07-03", ""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.huesped").doesNotExist())
                .andExpect(jsonPath("$.total").doesNotExist());
    }

    @Test
    void elCalendarioDevuelveLasReservasDelMes() throws Exception {
        UUID ana = UUID.randomUUID();
        String casa = nuevaCasa(ana);
        enviar(ana, "POST", "/api/reservas", reserva(casa, "2027-06-28", "2027-07-03", "")).andExpect(status().isCreated());
        enviar(ana, "POST", "/api/reservas", reserva(casa, "2027-09-01", "2027-09-04", "")).andExpect(status().isCreated());

        // Junio y julio ven la que cruza de mes; septiembre solo la suya
        mvc.perform(get("/api/reservas?desde=2027-06-01&hasta=2027-07-01").with(como(ana)))
                .andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/reservas?desde=2027-07-01&hasta=2027-08-01").with(como(ana)))
                .andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/reservas?desde=2027-08-01&hasta=2027-09-30&propiedadId=" + casa).with(como(ana)))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].fechaEntrada").value("2027-09-01"));
        mvc.perform(get("/api/reservas").with(como(ana))).andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void noPermiteFechasInvalidasNiSolapes() throws Exception {
        UUID ana = UUID.randomUUID();
        String casa = nuevaCasa(ana);

        enviar(ana, "POST", "/api/reservas", reserva(casa, "2027-06-10", "2027-06-10", "")).andExpect(status().isBadRequest());
        enviar(ana, "POST", "/api/reservas", reserva(casa, "2027-06-10", "2027-06-05", "")).andExpect(status().isBadRequest());

        String primera = idDe(enviar(ana, "POST", "/api/reservas", reserva(casa, "2027-06-10", "2027-06-14", ""))
                .andExpect(status().isCreated()));

        // Solapa: 409. Entrar el día que otro sale es válido
        enviar(ana, "POST", "/api/reservas", reserva(casa, "2027-06-12", "2027-06-16", "")).andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Esas fechas se solapan con otra reserva de la casa"));
        enviar(ana, "POST", "/api/reservas", reserva(casa, "2027-06-14", "2027-06-16", "")).andExpect(status().isCreated());

        // Una reserva puede editarse sin chocar consigo misma
        enviar(ana, "PUT", "/api/reservas/" + primera, reserva(casa, "2027-06-10", "2027-06-13", "\"notas\":\"sin cuna\""))
                .andExpect(status().isOk()).andExpect(jsonPath("$.notas").value("sin cuna"));

        // Una cancelada libera las fechas
        enviar(ana, "PUT", "/api/reservas/" + primera, reserva(casa, "2027-06-10", "2027-06-13", "\"estado\":\"CANCELADA\""))
                .andExpect(status().isOk());
        enviar(ana, "POST", "/api/reservas", reserva(casa, "2027-06-10", "2027-06-13", "")).andExpect(status().isCreated());
    }

    @Test
    void unPropietarioNoVeNiTocaLoDeOtro() throws Exception {
        UUID ana = UUID.randomUUID(), luis = UUID.randomUUID();
        String casaDeAna = nuevaCasa(ana);
        String reservaDeAna = idDe(enviar(ana, "POST", "/api/reservas", reserva(casaDeAna, "2027-06-10", "2027-06-14",
                "\"huesped\":{\"nombre\":\"Huésped de Ana\"}")).andExpect(status().isCreated()));

        // No puede crear en la casa ajena, ni ver, editar o borrar la reserva
        enviar(luis, "POST", "/api/reservas", reserva(casaDeAna, "2027-08-01", "2027-08-03", "")).andExpect(status().isNotFound());
        mvc.perform(get("/api/reservas/" + reservaDeAna).with(como(luis))).andExpect(status().isNotFound());
        enviar(luis, "PUT", "/api/reservas/" + reservaDeAna, reserva(casaDeAna, "2027-06-10", "2027-06-14", ""))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/api/reservas/" + reservaDeAna).with(como(luis))).andExpect(status().isNotFound());
        mvc.perform(get("/api/reservas").with(como(luis))).andExpect(jsonPath("$.length()").value(0));

        // Ni usar su huésped ni sus pagos
        String huespedDeAna = JsonPath.read(mvc.perform(get("/api/reservas/" + reservaDeAna).with(como(ana)))
                .andReturn().getResponse().getContentAsString(), "$.huesped.id");
        String casaDeLuis = nuevaCasa(luis);
        enviar(luis, "POST", "/api/reservas", reserva(casaDeLuis, "2027-06-10", "2027-06-14", "\"huespedId\":\"" + huespedDeAna + "\""))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/huespedes/" + huespedDeAna).with(como(luis))).andExpect(status().isNotFound());
        mvc.perform(get("/api/huespedes").with(como(luis))).andExpect(jsonPath("$.length()").value(0));
        enviar(luis, "POST", "/api/reservas/" + reservaDeAna + "/pagos",
                "{\"concepto\":\"SENAL\",\"importe\":50,\"fecha\":\"2027-05-01\"}").andExpect(status().isNotFound());
        mvc.perform(get("/api/reservas/" + reservaDeAna + "/pagos").with(como(luis))).andExpect(status().isNotFound());

        mvc.perform(get("/api/reservas/" + reservaDeAna).with(como(ana))).andExpect(status().isOk());
    }

    @Test
    void losPagosDecidenSiEstaPagadaYElRestoQueFalta() throws Exception {
        UUID ana = UUID.randomUUID();
        String casa = nuevaCasa(ana);
        String reserva = idDe(enviar(ana, "POST", "/api/reservas", reserva(casa, "2027-02-10", "2027-02-13", "\"importeTotal\":300"))
                .andExpect(status().isCreated()));
        String url = "/api/reservas/" + reserva + "/pagos";

        String senal = idDe(enviar(ana, "POST", url,
                "{\"concepto\":\"SENAL\",\"importe\":100,\"fecha\":\"2026-12-05\",\"metodo\":\"BIZUM\"}").andExpect(status().isCreated()));
        mvc.perform(get("/api/reservas/" + reserva).with(como(ana)))
                .andExpect(jsonPath("$.totalPagado").value(100.00))
                .andExpect(jsonPath("$.restoPorPagar").value(200.00))
                .andExpect(jsonPath("$.pagada").value(false))
                .andExpect(jsonPath("$.fechaUltimoPago").value("2026-12-05"));

        // La fianza no cuenta como pago de la estancia
        enviar(ana, "POST", url, "{\"concepto\":\"FIANZA\",\"importe\":150,\"fecha\":\"2027-02-09\"}").andExpect(status().isCreated());
        mvc.perform(get("/api/reservas/" + reserva).with(como(ana)))
                .andExpect(jsonPath("$.totalPagado").value(100.00))
                .andExpect(jsonPath("$.fianzaRetenida").value(150.00));

        enviar(ana, "POST", url, "{\"concepto\":\"RESTO\",\"importe\":200,\"fecha\":\"2027-02-10\"}").andExpect(status().isCreated());
        mvc.perform(get("/api/reservas/" + reserva).with(como(ana)))
                .andExpect(jsonPath("$.pagada").value(true))
                .andExpect(jsonPath("$.restoPorPagar").value(0))
                .andExpect(jsonPath("$.fechaUltimoPago").value("2027-02-10"));

        // Corregir un cobro y borrarlo
        enviar(ana, "PUT", url + "/" + senal, "{\"concepto\":\"SENAL\",\"importe\":90,\"fecha\":\"2026-12-05\"}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.importe").value(90.00));
        mvc.perform(delete(url + "/" + senal).with(como(ana))).andExpect(status().isNoContent());
        mvc.perform(get(url).with(como(ana))).andExpect(jsonPath("$.length()").value(2));

        // Importe y concepto válidos
        enviar(ana, "POST", url, "{\"concepto\":\"SENAL\",\"importe\":0,\"fecha\":\"2027-02-10\"}").andExpect(status().isBadRequest());
        enviar(ana, "POST", url, "{\"concepto\":\"INVENTADO\",\"importe\":5,\"fecha\":\"2027-02-10\"}").andExpect(status().isBadRequest());
    }

    @Test
    void unHuespedConDosReservasRepiteYSePuedeBuscar() throws Exception {
        UUID ana = UUID.randomUUID();
        String casa = nuevaCasa(ana);
        String huesped = idDe(enviar(ana, "POST", "/api/huespedes", "{\"nombre\":\"Lucía Ejemplo\",\"email\":\"lucia@example.test\"}")
                .andExpect(status().isCreated()));

        String primera = idDe(enviar(ana, "POST", "/api/reservas", reserva(casa, "2027-03-01", "2027-03-03", "\"huespedId\":\"" + huesped + "\""))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.repite").value(false)));
        enviar(ana, "POST", "/api/reservas", reserva(casa, "2027-05-01", "2027-05-03", "\"huespedId\":\"" + huesped + "\""))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.repite").value(true));
        mvc.perform(get("/api/reservas/" + primera).with(como(ana))).andExpect(jsonPath("$.repite").value(true));

        mvc.perform(get("/api/huespedes?q=lucía").with(como(ana)))
                .andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].email").value("lucia@example.test"));
        mvc.perform(get("/api/huespedes?q=nadie").with(como(ana))).andExpect(jsonPath("$.length()").value(0));

        // Con su huespedId, editar los datos cambia el huésped y no crea otro
        enviar(ana, "PUT", "/api/reservas/" + primera, reserva(casa, "2027-03-01", "2027-03-03",
                "\"huespedId\":\"" + huesped + "\",\"huesped\":{\"nombre\":\"Lucía Ejemplo\",\"telefono\":\"600000000\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.huesped.id").value(huesped))
                .andExpect(jsonPath("$.huesped.telefono").value("600000000"));
        mvc.perform(get("/api/huespedes").with(como(ana))).andExpect(jsonPath("$.length()").value(1));

        // Sin huespedId, los datos son otra persona: no se pisa a Lucía
        enviar(ana, "PUT", "/api/reservas/" + primera, reserva(casa, "2027-03-01", "2027-03-03",
                "\"huesped\":{\"nombre\":\"Otra Persona\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.huesped.nombre").value("Otra Persona"));
        mvc.perform(get("/api/huespedes?q=lucía").with(como(ana)))
                .andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].telefono").value("600000000"));
        mvc.perform(get("/api/huespedes").with(como(ana))).andExpect(jsonPath("$.length()").value(2));

        // Sin ningún dato de huésped se conserva el que tenía
        enviar(ana, "PUT", "/api/reservas/" + primera, reserva(casa, "2027-03-01", "2027-03-03", ""))
                .andExpect(jsonPath("$.huesped.nombre").value("Otra Persona"));
    }

    @Test
    void sePuedeEliminarUnaReservaConSusPagos() throws Exception {
        UUID ana = UUID.randomUUID();
        String casa = nuevaCasa(ana);
        String reserva = idDe(enviar(ana, "POST", "/api/reservas", reserva(casa, "2027-03-01", "2027-03-03", ""))
                .andExpect(status().isCreated()));
        enviar(ana, "POST", "/api/reservas/" + reserva + "/pagos", "{\"concepto\":\"SENAL\",\"importe\":30,\"fecha\":\"2027-01-01\"}")
                .andExpect(status().isCreated());

        mvc.perform(delete("/api/reservas/" + reserva).with(como(ana))).andExpect(status().isNoContent());
        mvc.perform(get("/api/reservas/" + reserva).with(como(ana))).andExpect(status().isNotFound());
        mvc.perform(delete("/api/reservas/" + reserva).with(como(ana))).andExpect(status().isNotFound());
    }

    @Test
    void elEfectivoSeCuentaPorFechaDeCobroYNoContarFianzas() throws Exception {
        UUID ana = UUID.randomUUID();
        String casa = nuevaCasa(ana);
        String otraCasa = nuevaCasa(ana);
        String reserva = idDe(enviar(ana, "POST", "/api/reservas", reserva(casa, "2027-02-10", "2027-02-13", "\"importeTotal\":300"))
                .andExpect(status().isCreated()));
        String otra = idDe(enviar(ana, "POST", "/api/reservas", reserva(otraCasa, "2027-02-10", "2027-02-12", "\"importeTotal\":100"))
                .andExpect(status().isCreated()));
        String url = "/api/reservas/" + reserva + "/pagos";

        // La estancia es en febrero, pero la señal se cobra en diciembre y el resto en febrero
        enviar(ana, "POST", url, "{\"concepto\":\"SENAL\",\"importe\":100,\"fecha\":\"2026-12-05\"}").andExpect(status().isCreated());
        enviar(ana, "POST", url, "{\"concepto\":\"RESTO\",\"importe\":200,\"fecha\":\"2027-02-10\"}").andExpect(status().isCreated());
        enviar(ana, "POST", url, "{\"concepto\":\"FIANZA\",\"importe\":150,\"fecha\":\"2026-12-20\"}").andExpect(status().isCreated());
        enviar(ana, "POST", "/api/reservas/" + otra + "/pagos",
                "{\"concepto\":\"SENAL\",\"importe\":40,\"fecha\":\"2026-12-31\"}").andExpect(status().isCreated());

        // Diciembre: la señal de las dos casas; la fianza no cuenta
        mvc.perform(get("/api/pagos/efectivo?desde=2026-12-01&hasta=2027-01-01").with(como(ana)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(140.00))
                .andExpect(jsonPath("$.cobros.length()").value(2));
        // Solo una casa
        mvc.perform(get("/api/pagos/efectivo?desde=2026-12-01&hasta=2027-01-01&propiedadId=" + casa).with(como(ana)))
                .andExpect(jsonPath("$.total").value(100.00));
        // Febrero: el resto
        mvc.perform(get("/api/pagos/efectivo?desde=2027-02-01&hasta=2027-03-01").with(como(ana)))
                .andExpect(jsonPath("$.total").value(200.00));
        // Rango inválido y otro propietario
        mvc.perform(get("/api/pagos/efectivo?desde=2027-02-01&hasta=2027-02-01").with(como(ana))).andExpect(status().isBadRequest());
        mvc.perform(get("/api/pagos/efectivo?desde=2026-12-01&hasta=2027-03-01").with(como(UUID.randomUUID())))
                .andExpect(jsonPath("$.total").value(0)).andExpect(jsonPath("$.cobros.length()").value(0));
    }
}
