package com.ruraltracker.usuario.application.service;

import com.ruraltracker.usuario.domain.model.Usuario;
import com.ruraltracker.usuario.domain.outport.UsuarioRepositoryPort;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepositoryPort usuarioPort;

    /** Devuelve el propietario dueño del token, creándolo en su primer acceso. */
    @Transactional
    public Usuario obtenerOCrear(UUID authUserId, String email) {
        return usuarioPort.crearOActualizar(authUserId, email);
    }
}
