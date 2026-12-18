package com.ruraltracker;

import static org.junit.jupiter.api.Assertions.*;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import java.math.BigDecimal;
import java.util.UUID;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

/** Prueba la V2 sobre una base que ya tenía datos de la V1. No toca Supabase. */
class MigracionFichaClienteTest {

    private Flyway flyway(DataSource ds, String hasta) {
        return Flyway.configure().dataSource(ds).locations("classpath:db/migration").target(hasta).load();
    }

    private boolean existeColumna(JdbcTemplate jdbc, String tabla, String columna) {
        return jdbc.queryForObject(
                "select count(*) from information_schema.columns where table_name = ? and column_name = ?",
                Integer.class, tabla, columna) > 0;
    }

    @Test
    void lasReservasAntiguasSobrevivenYLaFichaEsOpcional() throws Exception {
        try (EmbeddedPostgres pg = EmbeddedPostgres.start()) {
            DataSource ds = pg.getPostgresDatabase();
            JdbcTemplate jdbc = new JdbcTemplate(ds);

            // Estado de producción: solo V1. Una reserva con huésped y otra sin datos de huésped
            flyway(ds, "1").migrate();
            UUID ana = jdbc.queryForObject(
                    "insert into usuario (auth_user_id, email) values (gen_random_uuid(), 'a@example.test') returning id", UUID.class);
            UUID casa = jdbc.queryForObject(
                    "insert into propiedad (usuario_id, nombre, capacidad) values (?, 'Casa', 6) returning id", UUID.class, ana);
            UUID conDatos = jdbc.queryForObject(
                    "insert into reserva (propiedad_id, origen, fecha_entrada, fecha_salida, num_huespedes, huesped_nombre, huesped_email, huesped_telefono) "
                            + "values (?, 'BOOKING', '2027-02-04', '2027-02-07', 3, 'Marta', 'marta@example.test', '600111222') returning id",
                    UUID.class, casa);
            UUID sinDatos = jdbc.queryForObject(
                    "insert into reserva (propiedad_id, origen, fecha_entrada, fecha_salida) "
                            + "values (?, 'AIRBNB', '2027-03-04', '2027-03-07') returning id", UUID.class, casa);

            flyway(ds, "2").migrate();

            // 1. El huésped antiguo pasa a su tabla, con todos sus datos y vinculado
            var h = jdbc.queryForMap(
                    "select h.nombre, h.email, h.telefono, h.usuario_id from huesped h join reserva r on r.huesped_id = h.id where r.id = ?",
                    conDatos);
            assertEquals("Marta", h.get("nombre"));
            assertEquals("marta@example.test", h.get("email"));
            assertEquals("600111222", h.get("telefono"));
            assertEquals(ana, h.get("usuario_id"));

            // 2. La reserva sin datos no crea huésped; los demás datos se conservan
            assertNull(jdbc.queryForObject("select huesped_id from reserva where id = ?", UUID.class, sinDatos));
            assertEquals(1, jdbc.queryForObject("select count(*) from huesped", Integer.class));
            assertEquals(ana, jdbc.queryForObject("select usuario_id from reserva where id = ?", UUID.class, sinDatos));
            assertEquals("AIRBNB", jdbc.queryForObject("select origen from reserva where id = ?", String.class, sinDatos));

            // 3. Los 3 huéspedes pasan a adultos y las columnas antiguas desaparecen
            assertEquals(3, jdbc.queryForObject("select num_adultos from reserva where id = ?", Integer.class, conDatos));
            for (String c : new String[] {"num_huespedes", "huesped_nombre", "huesped_email", "huesped_telefono"}) {
                assertFalse(existeColumna(jdbc, "reserva", c), c + " debería haber desaparecido");
            }

            // 4. Una ficha vacía vale: solo propietario, casa y fechas, sin portal ni huésped
            UUID vacia = jdbc.queryForObject(
                    "insert into reserva (propiedad_id, usuario_id, fecha_entrada, fecha_salida) values (?, ?, '2027-04-01', '2027-04-03') returning id",
                    UUID.class, casa, ana);
            assertNull(jdbc.queryForObject("select origen from reserva where id = ?", String.class, vacia));
            assertFalse(jdbc.queryForObject("select recomendado from reserva where id = ?", Boolean.class, vacia));
            assertEquals(0, jdbc.queryForObject("select suplemento from reserva where id = ?", BigDecimal.class, vacia).signum());

            // 5. Un huésped con todos sus datos y dos reservas: así se sabe que repite
            UUID pepe = jdbc.queryForObject(
                    "insert into huesped (usuario_id, nombre, dni, email, telefono, localidad, provincia, pais) "
                            + "values (?, 'Pepe', '12345678Z', 'p@example.test', '611', 'Soria', 'Soria', 'España') returning id",
                    UUID.class, ana);
            jdbc.update("update reserva set huesped_id = ? where id in (?, ?)", pepe, vacia, sinDatos);
            assertEquals(2, jdbc.queryForObject("select count(*) from reserva where huesped_id = ?", Integer.class, pepe));

            // 6. No se pueden poner importes negativos
            assertThrows(DataIntegrityViolationException.class,
                    () -> jdbc.update("update reserva set precio_noche = -5 where id = ?", vacia));

            // 7. Una reserva no puede usar el huésped de otro propietario
            UUID luis = jdbc.queryForObject(
                    "insert into usuario (auth_user_id, email) values (gen_random_uuid(), 'l@example.test') returning id", UUID.class);
            UUID huespedDeLuis = jdbc.queryForObject(
                    "insert into huesped (usuario_id, nombre) values (?, 'Cliente de Luis') returning id", UUID.class, luis);
            assertThrows(DataIntegrityViolationException.class,
                    () -> jdbc.update("update reserva set huesped_id = ? where id = ?", huespedDeLuis, vacia));

            // 8. Ni una reserva en la casa de otro propietario
            assertThrows(DataIntegrityViolationException.class, () -> jdbc.update(
                    "insert into reserva (propiedad_id, usuario_id, fecha_entrada, fecha_salida) values (?, ?, '2027-05-01', '2027-05-02')",
                    casa, luis));

            // 9. Borrar un huésped no borra sus reservas
            jdbc.update("delete from huesped where id = ?", pepe);
            assertEquals(2, jdbc.queryForObject("select count(*) from reserva where id in (?, ?)", Integer.class, vacia, sinDatos));
            assertNull(jdbc.queryForObject("select huesped_id from reserva where id = ?", UUID.class, vacia));
        }
    }
}
