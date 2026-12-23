package com.ruraltracker.gasto.infrastructure.input;

import com.ruraltracker.config.UsuarioMcp;
import com.ruraltracker.gasto.application.dto.GastoDTO;
import com.ruraltracker.gasto.application.service.GastoService;
import com.ruraltracker.gasto.mapper.GastoMapper;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

/** Adaptador de entrada: herramientas MCP (solo consulta) para la IA del propietario. */
@Component
@RequiredArgsConstructor
public class GastoMcpTools {

    private final GastoService gastoService;
    private final GastoMapper mapper;

    @McpTool(name = "listar_gastos",
            description = "Gastos ya apuntados de un periodo. Los que no tienen casa son generales. Un recurrente "
                    + "vencido no aparece hasta que el usuario abre Gastos o el Panel en la web",
            annotations = @McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false, openWorldHint = false))
    public List<GastoDTO.Response> listarGastos(
            @McpToolParam(description = "AAAA-MM-DD (incluido)") String desde,
            @McpToolParam(description = "AAAA-MM-DD (excluido)") String hasta) {
        var yo = UsuarioMcp.actual();
        return gastoService.listar(yo.authUserId(), yo.email(), LocalDate.parse(desde), LocalDate.parse(hasta))
                .stream().map(mapper::toResponse).toList();
    }

    @McpTool(name = "listar_gastos_recurrentes", description = "Plantillas de gastos que se repiten",
            annotations = @McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false, openWorldHint = false))
    public List<GastoDTO.RecurrenteResponse> listarGastosRecurrentes() {
        var yo = UsuarioMcp.actual();
        return gastoService.listarRecurrentes(yo.authUserId(), yo.email()).stream().map(mapper::toResponse).toList();
    }
}
