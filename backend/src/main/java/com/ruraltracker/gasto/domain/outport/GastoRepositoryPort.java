package com.ruraltracker.gasto.domain.outport;

import com.ruraltracker.gasto.domain.model.Gasto;
import com.ruraltracker.gasto.domain.model.GastoRecurrente;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Lo que el dominio necesita de la persistencia. Todo va filtrado por propietario. */
public interface GastoRepositoryPort {

    /** `desde` incluido y `hasta` excluido. */
    List<Gasto> listar(UUID usuarioId, LocalDate desde, LocalDate hasta);

    Optional<Gasto> buscarPorId(UUID id, UUID usuarioId);

    Gasto guardar(Gasto gasto);

    void eliminar(UUID id, UUID usuarioId);

    boolean existeGeneradoEnFecha(UUID recurrenteId, LocalDate fecha, UUID salvoId);

    /** Crea el gasto de un recurrente; si ya existe el de esa fecha no hace nada. */
    void generar(GastoRecurrente origen, LocalDate fecha);

    List<GastoRecurrente> listarRecurrentes(UUID usuarioId);

    Optional<GastoRecurrente> buscarRecurrente(UUID id, UUID usuarioId);

    GastoRecurrente guardarRecurrente(GastoRecurrente recurrente);

    void eliminarRecurrente(UUID id, UUID usuarioId);
}
