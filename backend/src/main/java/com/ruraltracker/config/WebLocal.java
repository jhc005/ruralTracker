package com.ruraltracker.config;

import java.io.IOException;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

/**
 * En modo local el propio backend entrega las pantallas (van dentro del .jar, en `static/`), así que
 * solo hay un programa que arrancar.
 */
@Configuration
@Profile("local")
public class WebLocal implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registro) {
        registro.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .resourceChain(false)
                .addResolver(new PantallaOArchivo());
    }

    /**
     * Las pantallas (`/gastos`, `/reservas`…) no son archivos: al abrirlas o recargarlas hay que
     * devolver index.html y que la aplicación web decida cuál pintar.
     */
    private static class PantallaOArchivo extends PathResourceResolver {

        @Override
        protected Resource getResource(String ruta, Resource carpeta) throws IOException {
            Resource archivo = super.getResource(ruta, carpeta);
            if (archivo != null || !esPantalla(ruta)) return archivo;
            return super.getResource("index.html", carpeta);
        }

        private static boolean esPantalla(String ruta) {
            // Lo que lleva punto es un archivo que falta; la API y el MCP deben seguir dando 404
            return !ruta.contains(".") && !ruta.matches("(api|mcp)(/.*)?");
        }
    }
}
