package com.ruraltracker.pago.infrastructure.output.adapter;

import com.ruraltracker.pago.domain.model.Pago;
import com.ruraltracker.pago.domain.outport.PagoRepositoryPort;
import com.ruraltracker.pago.infrastructure.output.jpa.PagoJpaRepository;
import com.ruraltracker.pago.mapper.PagoMapper;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Implementa el puerto de salida del dominio usando JPA. */
@Component
@RequiredArgsConstructor
public class PagoAdapter implements PagoRepositoryPort {

    private final PagoJpaRepository repository;
    private final PagoMapper mapper;

    @Override
    public boolean reservaEsDelUsuario(UUID reservaId, UUID usuarioId) {
        return repository.reservaEsDelUsuario(reservaId, usuarioId);
    }

    @Override
    public List<Pago> listarCobrosDelUsuario(UUID usuarioId, LocalDate desde, LocalDate hasta, UUID propiedadId) {
        return repository.cobrosDelUsuario(usuarioId, desde, hasta, propiedadId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Pago> listarPorReserva(UUID reservaId) {
        return repository.findByReservaIdOrderByFecha(reservaId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Pago> listarPorReservas(Collection<UUID> reservaIds) {
        return repository.findByReservaIdIn(reservaIds).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Pago> buscarPorId(UUID id, UUID reservaId) {
        return repository.findByIdAndReservaId(id, reservaId).map(mapper::toDomain);
    }

    @Override
    public Pago guardar(Pago pago) {
        return mapper.toDomain(repository.save(mapper.toEntity(pago)));
    }

    @Override
    public void eliminar(UUID id, UUID reservaId) {
        repository.deleteByIdAndReservaId(id, reservaId);
    }
}
