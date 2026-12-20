package com.ruraltracker.propiedad.domain.outport;

import com.ruraltracker.propiedad.domain.model.Propiedad;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Lo que el dominio necesita de la persistencia. Siempre acotado al propietario. */
public interface PropiedadRepositoryPort {

    List<Propiedad> listarPorUsuario(UUID usuarioId);

    /** Solo devuelve la casa si pertenece a ese propietario. */
    Optional<Propiedad> buscarPorId(UUID id, UUID usuarioId);

    /** Crea la casa (id nulo) o actualiza una existente. */
    Propiedad guardar(Propiedad propiedad);

    /** Borra la casa y, en cascada, todo lo que cuelga de ella (reservas, pagos, gastos, conexiones). */
    void eliminar(UUID id, UUID usuarioId);
}
