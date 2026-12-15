package edu.org.academiamusica.estudiantes.soap.dto;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "listarClientesRequest", namespace = EstudianteSoapResponse.NAMESPACE)
@XmlAccessorType(XmlAccessType.FIELD)
public class ListarEstudiantesSoapRequest {

    public ListarEstudiantesSoapRequest() {
    }
}
