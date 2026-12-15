package edu.org.academiamusica.estudiantes.soap;

import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.ApplicationContext;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.ws.config.annotation.EnableWs;
import org.springframework.ws.transport.http.MessageDispatcherServlet;
import org.springframework.ws.soap.server.endpoint.SoapFaultAnnotationExceptionResolver;
import org.springframework.ws.soap.server.endpoint.SoapFaultDefinition;
import org.springframework.ws.wsdl.wsdl11.DefaultWsdl11Definition;
import org.springframework.xml.xsd.SimpleXsdSchema;
import org.springframework.xml.xsd.XsdSchema;

@EnableWs
@Configuration
public class EstudiantesSoapConfig {

    @Bean
    public ServletRegistrationBean<MessageDispatcherServlet> soapMessageDispatcher(
            ApplicationContext applicationContext) {
        MessageDispatcherServlet servlet = new MessageDispatcherServlet();
        servlet.setApplicationContext(applicationContext);
        servlet.setTransformWsdlLocations(true);
        return new ServletRegistrationBean<>(servlet, "/ws/*");
    }

    @Bean(name = "clientes")
    public DefaultWsdl11Definition clientesWsdl(@Qualifier("clientesSchema") XsdSchema clientesSchema) {
        DefaultWsdl11Definition definition = new DefaultWsdl11Definition();
        definition.setPortTypeName("ClientesPort");
        definition.setLocationUri("/ws");
        definition.setTargetNamespace("http://org.edu/clientes/soap");
        definition.setSchema(clientesSchema);
        return definition;
    }

    @Bean
    public XsdSchema clientesSchema() {
        return new SimpleXsdSchema(new ClassPathResource("xsd/clientes.xsd"));
    }

    @Bean(name = "marketing")
    public DefaultWsdl11Definition marketingWsdl(@Qualifier("marketingSchema") XsdSchema marketingSchema) {
        DefaultWsdl11Definition definition = new DefaultWsdl11Definition();
        definition.setPortTypeName("MarketingPort");
        definition.setLocationUri("/ws");
        definition.setTargetNamespace(MarketingEndpoint.NS);
        definition.setSchema(marketingSchema);
        return definition;
    }

    @Bean
    public XsdSchema marketingSchema() {
        return new SimpleXsdSchema(new ClassPathResource("xsd/marketing.xsd"));
    }

    @Bean
    public SoapFaultAnnotationExceptionResolver soapFaultResolver() {
        var resolver = new SoapFaultAnnotationExceptionResolver();
        resolver.setOrder(0);
        var fault = new SoapFaultDefinition();
        fault.setFaultCode(SoapFaultDefinition.SERVER);
        fault.setFaultStringOrReason("No se pudo procesar la solicitud SOAP");
        resolver.setDefaultFault(fault);
        return resolver;
    }
}
