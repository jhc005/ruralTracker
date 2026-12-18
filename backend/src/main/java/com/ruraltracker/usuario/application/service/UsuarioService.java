package com.ruraltracker.usuario.application.service;

import com.ruraltracker.usuario.domain.inport.ObtenerUsuarioActualUseCase;
import com.ruraltracker.usuario.domain.model.Usuario;
import com.ruraltracker.usuario.domain.outport.UsuarioRepositoryPort;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService implements ObtenerUsuarioActualUseCase {

    private final UsuarioRepositoryPort repositorio;

    public UsuarioService(UsuarioRepositoryPort repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    @Transactional
    public Usuario obtenerOCrear(UUID authUserId, String email) {
        return repositorio.crearOActualizar(authUserId, email);
    }
}
