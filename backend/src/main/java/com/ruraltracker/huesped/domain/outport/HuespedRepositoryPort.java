package com.ruraltracker.huesped.domain.outport;

import com.ruraltracker.huesped.domain.model.Huesped;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Lo que el dominio necesita de la persistencia. Siempre acotado al propietario. */
public interface HuespedRepositoryPort {

    /** Huéspedes cuyo nombre, email o DNI contienen el texto (vacío = todos). */
    List<Huesped> buscar(UUID usuarioId, String texto);

    Optional<Huesped> buscarPorId(UUID id, UUID usuarioId);

    List<Huesped> buscarPorIds(UUID usuarioId, Collection<UUID> ids);

    Huesped guardar(Huesped huesped);
}
