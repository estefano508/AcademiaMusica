package edu.org.academiamusica.estudiantes.soap.dto;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "obtenerClienteRequest", namespace = EstudianteSoapResponse.NAMESPACE)
@XmlAccessorType(XmlAccessType.FIELD)
public class ObtenerEstudianteSoapRequest {

    @XmlElement(required = true)
    private long id;

    public ObtenerEstudianteSoapRequest() {
    }

    public long getId() {
        return id;
    }
}
