package com.ruraltracker.reserva.infrastructure.output.adapter;

import com.ruraltracker.reserva.domain.model.EstadoReserva;
import com.ruraltracker.reserva.domain.model.Reserva;
import com.ruraltracker.reserva.domain.outport.ReservaRepositoryPort;
import com.ruraltracker.reserva.infrastructure.output.jpa.ReservaJpaEntity;
import com.ruraltracker.reserva.infrastructure.output.jpa.ReservaJpaRepository;
import com.ruraltracker.reserva.mapper.ReservaMapper;
import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Implementa el puerto de salida del dominio usando JPA. */
@Component
@RequiredArgsConstructor
public class ReservaAdapter implements ReservaRepositoryPort {

    private final ReservaJpaRepository repository;
    private final ReservaMapper mapper;

    @Override
    public List<Reserva> listar(UUID usuarioId, UUID propiedadId, LocalDate desde, LocalDate hasta) {
        List<ReservaJpaEntity> filas = propiedadId == null
                ? repository.listar(usuarioId, desde, hasta)
                : repository.listarDeCasa(usuarioId, propiedadId, desde, hasta);
        return filas.stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Reserva> buscarPorId(UUID id, UUID usuarioId) {
        return repository.findByIdAndUsuarioId(id, usuarioId).map(mapper::toDomain);
    }

    @Override
    public boolean haySolape(UUID propiedadId, LocalDate entrada, LocalDate salida, UUID excluirReservaId) {
        return repository.haySolape(propiedadId, entrada, salida, excluirReservaId, EstadoReserva.CANCELADA);
    }

    @Override
    public Map<UUID, Long> contarPorHuesped(UUID usuarioId, Collection<UUID> huespedIds) {
        Map<UUID, Long> cuentas = new HashMap<>();
        for (Object[] fila : repository.contarPorHuesped(usuarioId, huespedIds, EstadoReserva.CANCELADA)) {
            cuentas.put((UUID) fila[0], (Long) fila[1]);
        }
        return cuentas;
    }

    @Override
    public Reserva guardar(Reserva reserva) {
        return mapper.toDomain(repository.save(mapper.toEntity(reserva)));
    }

    @Override
    public void eliminar(UUID id, UUID usuarioId) {
        repository.deleteByIdAndUsuarioId(id, usuarioId);
    }
}
