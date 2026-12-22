package com.ruraltracker.gasto.infrastructure.output.adapter;

import com.ruraltracker.gasto.domain.model.Gasto;
import com.ruraltracker.gasto.domain.model.GastoRecurrente;
import com.ruraltracker.gasto.domain.outport.GastoRepositoryPort;
import com.ruraltracker.gasto.infrastructure.output.jpa.GastoJpaRepository;
import com.ruraltracker.gasto.infrastructure.output.jpa.GastoRecurrenteJpaRepository;
import com.ruraltracker.gasto.mapper.GastoMapper;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Implementa el puerto de salida del dominio usando JPA. */
@Component
@RequiredArgsConstructor
public class GastoAdapter implements GastoRepositoryPort {

    private final GastoJpaRepository repository;
    private final GastoRecurrenteJpaRepository recurrentes;
    private final GastoMapper mapper;

    @Override
    public List<Gasto> listar(UUID usuarioId, LocalDate desde, LocalDate hasta) {
        return repository.findByUsuarioIdAndFechaGreaterThanEqualAndFechaLessThanOrderByFecha(usuarioId, desde, hasta)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Gasto> buscarPorId(UUID id, UUID usuarioId) {
        return repository.findByIdAndUsuarioId(id, usuarioId).map(mapper::toDomain);
    }

    @Override
    public Gasto guardar(Gasto gasto) {
        return mapper.toDomain(repository.save(mapper.toEntity(gasto)));
    }

    @Override
    public void eliminar(UUID id, UUID usuarioId) {
        repository.deleteByIdAndUsuarioId(id, usuarioId);
    }

    @Override
    public boolean existeGeneradoEnFecha(UUID recurrenteId, LocalDate fecha, UUID salvoId) {
        return repository.existsByRecurrenteIdAndFechaAndIdNot(recurrenteId, fecha, salvoId);
    }

    @Override
    public void generar(GastoRecurrente origen, LocalDate fecha) {
        repository.insertarSiFalta(origen.getUsuarioId(), origen.getPropiedadId(), origen.getId(),
                origen.getCategoria().name(), origen.getConcepto(), origen.getImporte(), fecha);
    }

    @Override
    public List<GastoRecurrente> listarRecurrentes(UUID usuarioId) {
        return recurrentes.findByUsuarioIdOrderByConcepto(usuarioId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<GastoRecurrente> buscarRecurrente(UUID id, UUID usuarioId) {
        return recurrentes.findByIdAndUsuarioId(id, usuarioId).map(mapper::toDomain);
    }

    @Override
    public GastoRecurrente guardarRecurrente(GastoRecurrente recurrente) {
        return mapper.toDomain(recurrentes.save(mapper.toEntity(recurrente)));
    }

    @Override
    public void eliminarRecurrente(UUID id, UUID usuarioId) {
        recurrentes.deleteByIdAndUsuarioId(id, usuarioId);
    }
}
