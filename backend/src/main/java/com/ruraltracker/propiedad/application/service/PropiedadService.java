package com.ruraltracker.propiedad.application.service;

import com.ruraltracker.propiedad.application.dto.PropiedadDTO;
import com.ruraltracker.propiedad.domain.model.Propiedad;
import com.ruraltracker.propiedad.domain.outport.PropiedadRepositoryPort;
import com.ruraltracker.usuario.application.service.UsuarioService;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Casos de uso de las casas. Cada propietario solo ve y toca las suyas. */
@Service
@RequiredArgsConstructor
public class PropiedadService {

    private final PropiedadRepositoryPort propiedadPort;
    private final UsuarioService usuarioService;

    @Transactional
    public List<Propiedad> listar(UUID authUserId, String email) {
        return propiedadPort.listarPorUsuario(usuarioId(authUserId, email));
    }

    @Transactional
    public Propiedad obtener(UUID authUserId, String email, UUID id) {
        return propiedadPort.buscarPorId(id, usuarioId(authUserId, email)).orElseThrow(PropiedadService::noEncontrada);
    }

    @Transactional
    public Propiedad crear(UUID authUserId, String email, PropiedadDTO.Request datos) {
        Propiedad propiedad = new Propiedad();
        propiedad.setUsuarioId(usuarioId(authUserId, email));
        aplicar(propiedad, datos);
        return propiedadPort.guardar(propiedad);
    }

    @Transactional
    public Propiedad actualizar(UUID authUserId, String email, UUID id, PropiedadDTO.Request datos) {
        Propiedad propiedad = obtener(authUserId, email, id);
        aplicar(propiedad, datos);
        return propiedadPort.guardar(propiedad);
    }

    /** Borra la casa y todo lo que cuelga de ella. 404 si no existe o es de otro propietario. */
    @Transactional
    public void eliminar(UUID authUserId, String email, UUID id) {
        Propiedad propiedad = obtener(authUserId, email, id);
        propiedadPort.eliminar(propiedad.getId(), propiedad.getUsuarioId());
    }

    private void aplicar(Propiedad propiedad, PropiedadDTO.Request datos) {
        propiedad.setNombre(datos.getNombre().trim());
        propiedad.setDireccion(datos.getDireccion());
        propiedad.setLocalidad(datos.getLocalidad());
        propiedad.setProvincia(datos.getProvincia());
        propiedad.setCapacidad(datos.getCapacidad());
        propiedad.setRegistroTurismo(datos.getRegistroTurismo());
        propiedad.setActiva(datos.getActiva() == null || datos.getActiva());
    }

    private UUID usuarioId(UUID authUserId, String email) {
        return usuarioService.obtenerOCrear(authUserId, email).getId();
    }

    // 404 también cuando la casa es de otro propietario: no se revela que existe
    private static ResponseStatusException noEncontrada() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Propiedad no encontrada");
    }
}
