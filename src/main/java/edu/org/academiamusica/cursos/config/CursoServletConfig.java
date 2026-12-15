package edu.org.academiamusica.cursos.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.org.academiamusica.cursos.controller.CursoServlet;
import edu.org.academiamusica.cursos.service.CursoService;
import jakarta.validation.Validator;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Registra el servlet REST encargado del menú. */
@Configuration
public class CursoServletConfig {

    @Bean
    public ServletRegistrationBean<CursoServlet> platoServlet(
            CursoService service, ObjectMapper objectMapper, Validator validator) {
        return new ServletRegistrationBean<>(
                new CursoServlet(service, objectMapper, validator), "/api/platos/*");
    }
}
