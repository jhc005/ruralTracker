package com.ruraltracker.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;

/**
 * Modo local: la aplicación corre en el ordenador de un único propietario y no pide iniciar sesión.
 * Quien protege el acceso es la cuenta de Windows; aquí solo se cierra el paso a lo que venga de fuera
 * (ver {@link FiltroSoloEsteOrdenador} y `server.address` en application-local.yml).
 */
@Configuration
@Profile("local")
public class SeguridadLocal {

    @Bean
    SecurityFilterChain filterChainLocal(
            HttpSecurity http, @Value("${ruraltracker.local.origen-desarrollo:}") String origenDeDesarrollo)
            throws Exception {
        return http
                // Sin cookies ni sesión: las peticiones de otras webs las corta el filtro por su origen
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(new FiltroSoloEsteOrdenador(origenDeDesarrollo), AnonymousAuthenticationFilter.class)
                .addFilterAfter(new FiltroPropietarioLocal(), FiltroSoloEsteOrdenador.class)
                .authorizeHttpRequests(a -> a.anyRequest().permitAll())
                .build();
    }
}
