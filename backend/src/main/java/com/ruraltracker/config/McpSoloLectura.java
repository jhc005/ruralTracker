package com.ruraltracker.config;

import jakarta.servlet.Filter;
import jakarta.servlet.ServletException;
import java.io.IOException;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Todo lo que entra por /mcp se ejecuta en una transacción de solo lectura: la base de datos rechaza
 * cualquier escritura, aunque una herramienta nueva la intentara por error. Además se deshace al acabar.
 */
@Configuration
public class McpSoloLectura {

    @Bean
    FilterRegistrationBean<Filter> filtroMcpSoloLectura(PlatformTransactionManager transacciones) {
        var soloLectura = new TransactionTemplate(transacciones);
        soloLectura.setReadOnly(true);

        Filter filtro = (peticion, respuesta, cadena) -> soloLectura.executeWithoutResult(estado -> {
            estado.setRollbackOnly();
            try {
                cadena.doFilter(peticion, respuesta);
            } catch (IOException | ServletException e) {
                throw new IllegalStateException(e);
            }
        });
        var registro = new FilterRegistrationBean<>(filtro);
        registro.addUrlPatterns("/mcp");
        return registro;
    }
}
