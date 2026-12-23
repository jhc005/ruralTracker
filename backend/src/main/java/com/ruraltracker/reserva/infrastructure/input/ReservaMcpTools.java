package com.ruraltracker.reserva.infrastructure.input;

import com.ruraltracker.config.UsuarioMcp;
import com.ruraltracker.reserva.application.dto.ReservaDTO;
import com.ruraltracker.reserva.application.service.ReservaService;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

/** Adaptador de entrada: herramientas MCP (solo consulta) para la IA del propietario. */
@Component
@RequiredArgsConstructor
public class ReservaMcpTools {

    private final ReservaService reservaService;

    @McpTool(name = "listar_reservas",
            description = "Reservas y bloqueos con huésped, importes y cobros. Las fechas sin ninguna reserva no "
                    + "cancelada están libres. Sin filtros devuelve todo",
            annotations = @McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false, openWorldHint = false))
    public List<ReservaDTO.Response> listarReservas(
            @McpToolParam(required = false, description = "Primera noche, AAAA-MM-DD (incluida)") String desde,
            @McpToolParam(required = false, description = "Fin del periodo, AAAA-MM-DD (excluido)") String hasta,
            @McpToolParam(required = false, description = "Id de la casa (ver listar_casas)") String casaId) {
        var yo = UsuarioMcp.actual();
        return reservaService.listar(yo.authUserId(), yo.email(),
                desde == null || desde.isBlank() ? null : LocalDate.parse(desde),
                hasta == null || hasta.isBlank() ? null : LocalDate.parse(hasta),
                casaId == null || casaId.isBlank() ? null : UUID.fromString(casaId));
    }
}
