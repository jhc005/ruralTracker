package com.ruraltracker.usuario.domain.inport;

import com.ruraltracker.usuario.domain.model.Usuario;
import java.util.UUID;

/** Caso de uso: quién es el propietario que hace la petición. */
public interface ObtenerUsuarioActualUseCase {

    /** Devuelve el propietario dueño del token, creándolo en su primer acceso. */
    Usuario obtenerOCrear(UUID authUserId, String email);
}
