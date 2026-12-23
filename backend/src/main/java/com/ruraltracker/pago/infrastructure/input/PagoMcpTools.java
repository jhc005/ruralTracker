package com.ruraltracker.pago.infrastructure.input;

import com.ruraltracker.config.UsuarioMcp;
import com.ruraltracker.pago.application.dto.PagoDTO;
import com.ruraltracker.pago.application.service.PagoService;
import com.ruraltracker.pago.mapper.PagoMapper;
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
public class PagoMcpTools {

    private final PagoService pagoService;
    private final PagoMapper mapper;

    @McpTool(name = "dinero_cobrado",
            description = "Cobros por fecha de cobro (no por fecha de estancia), sin fianzas. Suma sus importes",
            annotations = @McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false, openWorldHint = false))
    public List<PagoDTO.Response> dineroCobrado(
            @McpToolParam(description = "AAAA-MM-DD (incluido)") String desde,
            @McpToolParam(description = "AAAA-MM-DD (excluido)") String hasta,
            @McpToolParam(required = false, description = "Id de la casa") String casaId) {
        var yo = UsuarioMcp.actual();
        return pagoService.cobrosEntre(yo.authUserId(), yo.email(), LocalDate.parse(desde), LocalDate.parse(hasta),
                        casaId == null || casaId.isBlank() ? null : UUID.fromString(casaId))
                .stream().map(mapper::toResponse).toList();
    }
}
