package edu.org.plato.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.org.plato.controller.PlatoServlet;
import edu.org.plato.service.PlatoService;
import jakarta.validation.Validator;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Registra el servlet REST encargado del menú. */
@Configuration
public class PlatoServletConfig {

    @Bean
    public ServletRegistrationBean<PlatoServlet> platoServlet(
            PlatoService service, ObjectMapper objectMapper, Validator validator) {
        return new ServletRegistrationBean<>(
                new PlatoServlet(service, objectMapper, validator), "/api/platos/*");
    }
}
