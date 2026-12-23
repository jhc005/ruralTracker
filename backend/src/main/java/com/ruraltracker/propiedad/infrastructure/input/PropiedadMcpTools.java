package com.ruraltracker.propiedad.infrastructure.input;

import com.ruraltracker.config.UsuarioMcp;
import com.ruraltracker.propiedad.application.dto.PropiedadDTO;
import com.ruraltracker.propiedad.application.service.PropiedadService;
import com.ruraltracker.propiedad.mapper.PropiedadMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.stereotype.Component;

/** Adaptador de entrada: herramientas MCP (solo consulta) para la IA del propietario. */
@Component
@RequiredArgsConstructor
public class PropiedadMcpTools {

    private final PropiedadService propiedadService;
    private final PropiedadMapper mapper;

    @McpTool(name = "listar_casas", description = "Casas rurales del usuario, con su id, nombre y capacidad",
            annotations = @McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false, openWorldHint = false))
    public List<PropiedadDTO.Response> listarCasas() {
        var yo = UsuarioMcp.actual();
        return propiedadService.listar(yo.authUserId(), yo.email()).stream().map(mapper::toResponse).toList();
    }
}
