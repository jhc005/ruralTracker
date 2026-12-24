package com.ruraltracker.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Atribuye cada petición al único propietario del modo local. Usa la misma forma que un token de la web
 * para que controladores y servicios funcionen igual en los dos modos.
 */
class FiltroPropietarioLocal extends OncePerRequestFilter {

    /** No cambiar: los datos guardados en cada instalación cuelgan de este identificador. */
    static final String ID_PROPIETARIO = "00000000-0000-0000-0000-000000000001";

    private static final Jwt PROPIETARIO = Jwt.withTokenValue("local")
            .header("alg", "none")
            .subject(ID_PROPIETARIO)
            .claim("email", "propietario@ruraltracker.local")
            .build();

    @Override
    protected void doFilterInternal(HttpServletRequest peticion, HttpServletResponse respuesta, FilterChain cadena)
            throws ServletException, IOException {
        var contexto = SecurityContextHolder.createEmptyContext();
        contexto.setAuthentication(new JwtAuthenticationToken(PROPIETARIO));
        SecurityContextHolder.setContext(contexto);
        cadena.doFilter(peticion, respuesta);
    }
}
