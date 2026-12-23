package com.ruraltracker.huesped.infrastructure.input;

import com.ruraltracker.config.UsuarioMcp;
import com.ruraltracker.huesped.application.dto.HuespedDTO;
import com.ruraltracker.huesped.application.service.HuespedService;
import com.ruraltracker.huesped.mapper.HuespedMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

/** Adaptador de entrada: herramientas MCP (solo consulta) para la IA del propietario. */
@Component
@RequiredArgsConstructor
public class HuespedMcpTools {

    private final HuespedService huespedService;
    private final HuespedMapper mapper;

    @McpTool(name = "buscar_huespedes", description = "Huéspedes por nombre, email o DNI; sin texto, todos",
            annotations = @McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false, openWorldHint = false))
    public List<HuespedDTO.Response> buscarHuespedes(
            @McpToolParam(required = false, description = "Texto a buscar") String texto) {
        var yo = UsuarioMcp.actual();
        return huespedService.buscar(yo.authUserId(), yo.email(), texto).stream().map(mapper::toResponse).toList();
    }
}
