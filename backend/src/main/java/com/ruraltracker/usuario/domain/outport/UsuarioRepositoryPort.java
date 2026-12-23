package com.ruraltracker.usuario.domain.outport;

import com.ruraltracker.usuario.domain.model.Usuario;
import java.util.Optional;
import java.util.UUID;

/** Lo que el dominio necesita de la persistencia. Lo implementa un adaptador. */
public interface UsuarioRepositoryPort {

    /** Crea el usuario si no existe y, si existe, actualiza su email. Es atómico. */
    Usuario crearOActualizar(UUID authUserId, String email);

    Optional<Usuario> buscar(UUID authUserId);
}
