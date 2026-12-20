package com.ruraltracker.reserva.application.service;

import com.ruraltracker.huesped.application.service.HuespedService;
import com.ruraltracker.huesped.domain.model.Huesped;
import com.ruraltracker.pago.application.service.PagoService;
import com.ruraltracker.pago.domain.model.ResumenPagos;
import com.ruraltracker.propiedad.application.service.PropiedadService;
import com.ruraltracker.reserva.application.dto.ReservaDTO;
import com.ruraltracker.reserva.domain.model.EstadoReserva;
import com.ruraltracker.reserva.domain.model.Reserva;
import com.ruraltracker.reserva.domain.model.TipoReserva;
import com.ruraltracker.reserva.domain.outport.ReservaRepositoryPort;
import com.ruraltracker.reserva.mapper.ReservaMapper;
import com.ruraltracker.usuario.application.service.UsuarioService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Casos de uso de las reservas y su ficha. Cada propietario solo ve y toca las suyas. */
@Service
@RequiredArgsConstructor
public class ReservaService {

    private static final LocalDate MUY_ANTIGUA = LocalDate.of(1900, 1, 1);
    private static final LocalDate MUY_LEJANA = LocalDate.of(9999, 12, 31);

    private final ReservaRepositoryPort reservaPort;
    private final UsuarioService usuarioService;
    private final PropiedadService propiedadService;
    private final HuespedService huespedService;
    private final PagoService pagoService;
    private final ReservaMapper mapper;

    /** Reservas que ocupan alguna noche entre desde (incluido) y hasta (excluido). Todos los filtros son opcionales. */
    @Transactional
    public List<ReservaDTO.Response> listar(
            UUID authUserId, String email, LocalDate desde, LocalDate hasta, UUID propiedadId) {
        UUID usuarioId = usuarioId(authUserId, email);
        List<Reserva> reservas = reservaPort.listar(
                usuarioId, propiedadId, desde == null ? MUY_ANTIGUA : desde, hasta == null ? MUY_LEJANA : hasta);
        return detallar(usuarioId, reservas);
    }

    @Transactional
    public ReservaDTO.Response obtener(UUID authUserId, String email, UUID id) {
        UUID usuarioId = usuarioId(authUserId, email);
        return detallar(usuarioId, List.of(buscar(usuarioId, id))).get(0);
    }

    @Transactional
    public ReservaDTO.Response crear(UUID authUserId, String email, ReservaDTO.Request datos) {
        UUID usuarioId = usuarioId(authUserId, email);
        Reserva reserva = new Reserva();
        reserva.setUsuarioId(usuarioId);
        return guardar(authUserId, email, usuarioId, reserva, datos);
    }

    @Transactional
    public ReservaDTO.Response actualizar(UUID authUserId, String email, UUID id, ReservaDTO.Request datos) {
        UUID usuarioId = usuarioId(authUserId, email);
        return guardar(authUserId, email, usuarioId, buscar(usuarioId, id), datos);
    }

    /** Borra la reserva y sus cobros. Para dejarla sin efecto conservándola, basta con cancelarla. */
    @Transactional
    public void eliminar(UUID authUserId, String email, UUID id) {
        UUID usuarioId = usuarioId(authUserId, email);
        reservaPort.eliminar(buscar(usuarioId, id).getId(), usuarioId);
    }

    private ReservaDTO.Response guardar(
            UUID authUserId, String email, UUID usuarioId, Reserva reserva, ReservaDTO.Request datos) {
        if (!datos.getFechaSalida().isAfter(datos.getFechaEntrada())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha de salida tiene que ser posterior a la de entrada");
        }
        propiedadService.obtener(authUserId, email, datos.getPropiedadId()); // 404 si no es suya

        aplicar(reserva, datos);
        reserva.setHuespedId(resolverHuesped(usuarioId, reserva.getHuespedId(), datos));

        UUID propia = reserva.getId() == null ? new UUID(0, 0) : reserva.getId();
        if (reserva.getEstado() != EstadoReserva.CANCELADA
                && reservaPort.haySolape(reserva.getPropiedadId(), reserva.getFechaEntrada(), reserva.getFechaSalida(), propia)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esas fechas se solapan con otra reserva de la casa");
        }
        return detallar(usuarioId, List.of(reservaPort.guardar(reserva))).get(0);
    }

    private void aplicar(Reserva reserva, ReservaDTO.Request datos) {
        reserva.setPropiedadId(datos.getPropiedadId());
        reserva.setOrigen(datos.getOrigen());
        reserva.setTipo(datos.getTipo() == null ? TipoReserva.RESERVA : datos.getTipo());
        reserva.setEstado(datos.getEstado() == null ? EstadoReserva.CONFIRMADA : datos.getEstado());
        reserva.setFechaEntrada(datos.getFechaEntrada());
        reserva.setFechaSalida(datos.getFechaSalida());
        reserva.setNumAdultos(datos.getNumAdultos());
        reserva.setNumNinos(datos.getNumNinos());
        reserva.setComoNosConocio(vacioANulo(datos.getComoNosConocio()));
        reserva.setRecomendado(Boolean.TRUE.equals(datos.getRecomendado()));
        reserva.setPrecioNoche(datos.getPrecioNoche());
        reserva.setSuplemento(datos.getSuplemento() == null ? BigDecimal.ZERO : datos.getSuplemento());
        reserva.setImporteTotal(datos.getImporteTotal());
        reserva.setComision(datos.getComision() == null ? BigDecimal.ZERO : datos.getComision());
        reserva.setFianza(datos.getFianza());
        reserva.setFechaMensajePago(datos.getFechaMensajePago());
        reserva.setNotas(vacioANulo(datos.getNotas()));
    }

    /**
     * Decide qué huésped queda en la reserva:
     *  - con `huespedId`: ese huésped; si además llegan datos, se actualizan (afecta a todas sus reservas);
     *  - sin `huespedId` y con datos: una persona nueva, aunque la reserva ya tuviera otro huésped;
     *  - sin nada: se conserva el huésped que ya tuviera.
     */
    private UUID resolverHuesped(UUID usuarioId, UUID actual, ReservaDTO.Request datos) {
        if (datos.getHuespedId() != null) {
            if (datos.getHuesped() != null) {
                return huespedService.actualizarDeUsuario(usuarioId, datos.getHuespedId(), datos.getHuesped()).getId();
            }
            return huespedService.obtenerDeUsuario(usuarioId, datos.getHuespedId()).getId(); // 404 si no es suyo
        }
        if (datos.getHuesped() != null && !datos.getHuesped().sinDatos()) {
            return huespedService.crearDeUsuario(usuarioId, datos.getHuesped()).getId();
        }
        return actual;
    }

    /** Añade a cada reserva lo que vive en otros módulos: huésped, cobros y si repite. */
    private List<ReservaDTO.Response> detallar(UUID usuarioId, List<Reserva> reservas) {
        List<UUID> huespedIds = reservas.stream().map(Reserva::getHuespedId).filter(Objects::nonNull).distinct().toList();
        Map<UUID, Huesped> huespedes = huespedService.buscarPorIds(usuarioId, huespedIds);
        Map<UUID, Long> numReservas = huespedIds.isEmpty() ? Map.of() : reservaPort.contarPorHuesped(usuarioId, huespedIds);
        Map<UUID, ResumenPagos> pagos = pagoService.resumir(reservas.stream().map(Reserva::getId).toList());

        return reservas.stream()
                .map(r -> {
                    // Una reserva sin huésped no repite; Map.of() no admite buscar la clave null
                    UUID h = r.getHuespedId();
                    return mapper.toResponse(
                            r,
                            h == null ? null : huespedes.get(h),
                            h != null && numReservas.getOrDefault(h, 0L) > 1,
                            pagos.getOrDefault(r.getId(), ResumenPagos.vacio()));
                })
                .toList();
    }

    private Reserva buscar(UUID usuarioId, UUID id) {
        return reservaPort.buscarPorId(id, usuarioId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva no encontrada"));
    }

    private UUID usuarioId(UUID authUserId, String email) {
        return usuarioService.obtenerOCrear(authUserId, email).getId();
    }

    private static String vacioANulo(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}
