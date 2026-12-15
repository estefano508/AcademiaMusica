package edu.org.clientes.soap.dto;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "obtenerClienteRequest", namespace = ClienteSoapResponse.NAMESPACE)
@XmlAccessorType(XmlAccessType.FIELD)
public class ObtenerClienteSoapRequest {

    @XmlElement(required = true)
    private long id;

    public ObtenerClienteSoapRequest() {
    }

    public long getId() {
        return id;
    }
}
