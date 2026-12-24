package com.ruraltracker.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Sin inicio de sesión, cualquier web abierta en el navegador podría llamar a la API. Se rechaza lo que
 * no vaya dirigido a este ordenador (protege del «DNS rebinding») o no venga de la propia aplicación,
 * aunque sea otro programa de este mismo ordenador.
 */
class FiltroSoloEsteOrdenador extends OncePerRequestFilter {

    private static final Set<String> ESTE_ORDENADOR = Set.of("localhost", "127.0.0.1", "[::1]");

    /** Vacío salvo al desarrollar, cuando las pantallas las sirve Vite en otro puerto. */
    private final String origenDeDesarrollo;

    FiltroSoloEsteOrdenador(String origenDeDesarrollo) {
        this.origenDeDesarrollo = origenDeDesarrollo;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest peticion, HttpServletResponse respuesta, FilterChain cadena)
            throws ServletException, IOException {
        boolean destinoLocal = ESTE_ORDENADOR.contains(peticion.getServerName());
        String origen = peticion.getHeader("Origin");
        boolean origenAjeno = origen != null && !esLaPropiaAplicacion(origen, peticion);
        // Un GET desde otra web puede no llevar Origin, pero el navegador sí dice de dónde viene
        boolean apiDesdeOtroSitio = peticion.getRequestURI().startsWith(peticion.getContextPath() + "/api/")
                && "cross-site".equals(peticion.getHeader("Sec-Fetch-Site"));

        if (!destinoLocal || origenAjeno || apiDesdeOtroSitio) {
            respuesta.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        cadena.doFilter(peticion, respuesta);
    }

    private boolean esLaPropiaAplicacion(String origen, HttpServletRequest peticion) {
        if (origen.equals(origenDeDesarrollo)) return true;
        // Ya se ha comprobado que el destino es este ordenador: el origen debe ser exactamente el mismo
        String propio = peticion.getScheme() + "://" + peticion.getServerName();
        int puerto = peticion.getServerPort();
        return origen.equals(puerto == 80 ? propio : propio + ":" + puerto);
    }
}
