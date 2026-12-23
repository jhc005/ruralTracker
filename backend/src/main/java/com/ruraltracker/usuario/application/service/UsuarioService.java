package com.ruraltracker.usuario.application.service;

import com.ruraltracker.usuario.domain.model.Usuario;
import com.ruraltracker.usuario.domain.outport.UsuarioRepositoryPort;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepositoryPort usuarioPort;

    /**
     * Devuelve el propietario dueño del token, creándolo en su primer acceso. En una petición de
     * solo lectura (una IA por /mcp) no crea ni cambia nada.
     */
    @Transactional
    public Usuario obtenerOCrear(UUID authUserId, String email) {
        if (TransactionSynchronizationManager.isCurrentTransactionReadOnly()) {
            return usuarioPort.buscar(authUserId).orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Entra primero en la web de RuralTracker con esta cuenta"));
        }
        return usuarioPort.crearOActualizar(authUserId, email);
    }
}
