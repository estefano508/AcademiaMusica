package edu.org.academiamusica.estudiantes.soap;

import edu.org.academiamusica.estudiantes.repository.MarketingRepository.Contacto;
import edu.org.academiamusica.estudiantes.service.MarketingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;
import org.springframework.ws.soap.server.endpoint.annotation.FaultCode;
import org.springframework.ws.soap.server.endpoint.annotation.SoapFault;
import org.springframework.ws.transport.context.TransportContextHolder;
import org.springframework.ws.transport.http.HttpServletConnection;
import org.w3c.dom.Element;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.dom.DOMSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.function.Consumer;

/** Publica un contrato SOAP de lectura separado del SOAP interno de clientes. */
@Endpoint
public class MarketingEndpoint {
    public static final String NS = "urn:restaurante:marketing:v1";
    private static final Logger LOG = LoggerFactory.getLogger(MarketingEndpoint.class);
    private final MarketingService marketing;
    private final Schema schema;
    private final byte[] token;

    public MarketingEndpoint(MarketingService marketing, @Value("${restaurante.marketing.token}") String token)
            throws IOException, SAXException {
        this.marketing = marketing;
        this.token = token.getBytes(StandardCharsets.UTF_8);
        var factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        factory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        schema = factory.newSchema(new ClassPathResource("xsd/marketing.xsd").getURL());
    }

    @PayloadRoot(namespace = NS, localPart = "ListarAutorizadosRequest")
    @ResponsePayload
    public Element listar(@RequestPayload Element request) {
        return responder(request, "ListarAutorizados", response -> agregarPagina(request, response, null));
    }

    @PayloadRoot(namespace = NS, localPart = "BuscarAutorizadosRequest")
    @ResponsePayload
    public Element buscar(@RequestPayload Element request) {
        return responder(request, "BuscarAutorizados",
                response -> agregarPagina(request, response, campo(request, "nombre")));
    }

    @PayloadRoot(namespace = NS, localPart = "ConsultarAutorizadoRequest")
    @ResponsePayload
    public Element consultar(@RequestPayload Element request) {
        return responder(request, "ConsultarAutorizado", response -> {
            long id = Long.parseLong(campo(request, "id"));
            agregarContacto(response, marketing.obtener(id).orElseThrow(ConsultaRechazada::new));
        });
    }

    @PayloadRoot(namespace = NS, localPart = "ContarAutorizadosRequest")
    @ResponsePayload
    public Element contar(@RequestPayload Element request) {
        return responder(request, "ContarAutorizados", response -> agregar(response, "total", marketing.contar()));
    }

    private Element responder(Element request, String operacion, Consumer<Element> datos) {
        boolean completada = false;
        try {
            autorizar();
            schema.newValidator().validate(new DOMSource(request));
            var document = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
            Element response = document.createElementNS(NS, operacion + "Response");
            document.appendChild(response);
            datos.accept(response);
            completada = true;
            return response;
        } catch (SAXException | NumberFormatException exception) {
            throw new ConsultaRechazada();
        } catch (IOException | ParserConfigurationException exception) {
            throw new IllegalStateException("No se pudo procesar la consulta publicitaria");
        } finally {
            LOG.info("Consulta SOAP de publicidad: operación={}, completada={}", operacion, completada);
        }
    }

    private void autorizar() {
        var context = TransportContextHolder.getTransportContext();
        if (context == null || !(context.getConnection() instanceof HttpServletConnection http)) {
            throw new ConsultaRechazada();
        }
        String supplied = http.getHttpServletRequest().getHeader("X-Marketing-Token");
        if (token.length < 32 || supplied == null || !MessageDigest.isEqual(token, supplied.getBytes(StandardCharsets.UTF_8))) {
            throw new ConsultaRechazada();
        }
    }

    private void agregarPagina(Element request, Element response, String nombre) {
        var pagina = marketing.pagina(nombre, Integer.parseInt(campo(request, "pagina")),
                Integer.parseInt(campo(request, "tamano")));
        agregar(response, "total", pagina.total());
        pagina.contactos().forEach(contacto -> agregarContacto(response, contacto));
    }

    private static String campo(Element request, String name) {
        return request.getElementsByTagNameNS(NS, name).item(0).getTextContent().strip();
    }

    private static void agregarContacto(Element response, Contacto contacto) {
        var cliente = response.getOwnerDocument().createElementNS(NS, "cliente");
        response.appendChild(cliente);
        agregar(cliente, "id", contacto.id());
        agregar(cliente, "nombreCompleto", contacto.nombreCompleto());
        agregar(cliente, "correo", contacto.correo());
        agregar(cliente, "autorizado", true);
    }

    private static void agregar(Element parent, String name, Object value) {
        var node = parent.getOwnerDocument().createElementNS(NS, name);
        node.setTextContent(value.toString());
        parent.appendChild(node);
    }

    @SoapFault(faultCode = FaultCode.CLIENT, faultStringOrReason = "Consulta no autorizada, inválida o sin resultado")
    private static class ConsultaRechazada extends RuntimeException {}
}
