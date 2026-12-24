package com.ruraltracker.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URI;
import java.util.Set;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Sin inicio de sesión, cualquier web abierta en el navegador podría llamar a la API. Se rechaza lo que
 * no vaya dirigido a este ordenador (protege del «DNS rebinding») o venga de una página de fuera.
 */
class FiltroSoloEsteOrdenador extends OncePerRequestFilter {

    private static final Set<String> ESTE_ORDENADOR = Set.of("localhost", "127.0.0.1", "[::1]");

    @Override
    protected void doFilterInternal(HttpServletRequest peticion, HttpServletResponse respuesta, FilterChain cadena)
            throws ServletException, IOException {
        boolean destinoLocal = ESTE_ORDENADOR.contains(peticion.getServerName());
        String origen = peticion.getHeader("Origin");
        boolean origenAjeno = origen != null && !esLocal(origen);
        // Un GET desde otra web puede no llevar Origin, pero el navegador sí dice de dónde viene
        boolean apiDesdeOtroSitio = peticion.getRequestURI().startsWith(peticion.getContextPath() + "/api/")
                && "cross-site".equals(peticion.getHeader("Sec-Fetch-Site"));

        if (!destinoLocal || origenAjeno || apiDesdeOtroSitio) {
            respuesta.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        cadena.doFilter(peticion, respuesta);
    }

    private static boolean esLocal(String origen) {
        try {
            String host = URI.create(origen).getHost();
            return host != null && ESTE_ORDENADOR.contains(host);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
