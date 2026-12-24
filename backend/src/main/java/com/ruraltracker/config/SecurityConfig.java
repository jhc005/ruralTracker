package com.ruraltracker.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/** Modo web (nube): se entra con la sesión de Supabase. */
@Configuration
@Profile("!local")
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(
            HttpSecurity http, @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}") String emisor)
            throws Exception {
        // El 401 apunta a los datos de /mcp, que es lo que una IA comprueba antes de iniciar sesión
        var sinSesion = new BearerTokenAuthenticationEntryPoint();
        sinSesion.setResourceMetadataParameterResolver(peticion -> ServletUriComponentsBuilder
                .fromContextPath(peticion).path("/.well-known/oauth-protected-resource/mcp").toUriString());

        return http
                // API sin cookies ni sesión: cada petición trae su token Bearer
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> a
                        // Una IA conectada solo puede entrar en /mcp (solo lectura); el resto es de la web
                        .requestMatchers("/mcp").authenticated()
                        .anyRequest().access((autenticacion, contexto) ->
                                new AuthorizationDecision(esSesionDeLaWeb(autenticacion.get()))))
                .oauth2ResourceServer(o -> o
                        .jwt(Customizer.withDefaults())
                        .authenticationEntryPoint(sinSesion)
                        // Dice a las IA dónde iniciar sesión para usar /mcp
                        .protectedResourceMetadata(m -> m.protectedResourceMetadataCustomizer(
                                b -> b.authorizationServer(emisor).resourceName("RuralTracker"))))
                .build();
    }

    /** Los tokens que Supabase da a una aplicación externa (OAuth) llevan `client_id`; los de la web, no. */
    private static boolean esSesionDeLaWeb(Authentication autenticacion) {
        return autenticacion instanceof JwtAuthenticationToken token && !token.getToken().hasClaim("client_id");
    }
}
