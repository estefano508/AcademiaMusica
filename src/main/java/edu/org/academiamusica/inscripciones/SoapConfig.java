package edu.org.academiamusica.inscripciones;

import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.*;
import org.springframework.ws.config.annotation.EnableWs;
import org.springframework.ws.transport.http.MessageDispatcherServlet;
import org.springframework.ws.wsdl.wsdl11.SimpleWsdl11Definition;
import org.springframework.core.io.ClassPathResource;
import jakarta.servlet.http.*;


@EnableWs
@Configuration
class SoapConfig {
    @Bean
    ServletRegistrationBean<MessageDispatcherServlet> soap(ApplicationContext ctx) {
        var servlet = new MessageDispatcherServlet() {
            @Override
            protected void doService(HttpServletRequest req, HttpServletResponse res) throws Exception {
                // SoapUI solicita el contrato con ?wsdl.
                if ("GET".equals(req.getMethod()) && req.getParameter("wsdl") != null && !req.getRequestURI().endsWith(".wsdl")) {
                    req.getRequestDispatcher("/soap/inscripciones.wsdl").forward(req,res);
                    return;
                }
                super.doService(req,res);
            }
        };
        servlet.setApplicationContext(ctx);
        servlet.setTransformWsdlLocations(true);
        return new ServletRegistrationBean<>(servlet,"/soap/*");
    }
    @Bean
    SimpleWsdl11Definition inscripciones() {
        return new SimpleWsdl11Definition(new ClassPathResource("inscripciones.wsdl"));
    }
}
