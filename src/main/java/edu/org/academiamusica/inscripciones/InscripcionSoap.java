package edu.org.academiamusica.inscripciones;

import java.util.NoSuchElementException;
import org.springframework.ws.server.endpoint.annotation.*;
import org.springframework.ws.soap.SoapMessage;
import org.springframework.ws.context.MessageContext;
import org.w3c.dom.Element;
import javax.xml.parsers.DocumentBuilderFactory;

@Endpoint
public class InscripcionSoap {
    private static final String NS = "urn:academia";
    private final InscripcionService servicio;
    public InscripcionSoap(InscripcionService servicio) { this.servicio = servicio; }

    @PayloadRoot(namespace=NS,localPart="consultarInscripcionPorCodigo")
    @ResponsePayload
    public Element consultarInscripcionPorCodigo(@RequestPayload Element peticion, MessageContext contexto)
            throws Exception {
        try {
            var dato = servicio.porCodigo(peticion.getTextContent().strip());
            var doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
            var respuesta = doc.createElementNS(NS,"consultarInscripcionPorCodigoResponse");
            doc.appendChild(respuesta);
            agregar(respuesta,"id",dato.id());
            agregar(respuesta,"codigo",dato.codigo());
            agregar(respuesta,"estudianteNombre",dato.estudianteNombre());
            agregar(respuesta,"cedula",dato.cedula());
            agregar(respuesta,"fechaInscripcion",dato.fechaInscripcion());
            agregar(respuesta,"valor",dato.valor());
            agregar(respuesta,"estado",dato.estado());
            agregar(respuesta,"cursoId",dato.cursoId());
            agregar(respuesta,"cursoNombre",dato.cursoNombre());
            return respuesta;
        } catch (NoSuchElementException ex) {
            var mensaje = (SoapMessage) contexto.getResponse();
            mensaje.getSoapBody().addClientOrSenderFault(ex.getMessage(),java.util.Locale.forLanguageTag("es"));
            return null;
        }
    }
    private void agregar(Element raiz, String nombre, Object valor) {
        var nodo = raiz.getOwnerDocument().createElementNS(NS,nombre);
        nodo.setTextContent(valor.toString());
        raiz.appendChild(nodo);
    }
}
