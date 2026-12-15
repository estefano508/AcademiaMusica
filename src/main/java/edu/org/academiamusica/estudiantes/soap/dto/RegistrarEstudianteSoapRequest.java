package edu.org.academiamusica.estudiantes.soap.dto;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "registrarClienteRequest", namespace = EstudianteSoapResponse.NAMESPACE)
@XmlAccessorType(XmlAccessType.FIELD)
public class RegistrarEstudianteSoapRequest {

    @XmlElement(required = true)
    private String cedula;
    @XmlElement(required = true)
    private String nombreCompleto;
    @XmlElement(required = true)
    private String correo;

    public RegistrarEstudianteSoapRequest() {
    }

    public String getCedula() {
        return cedula;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getCorreo() {
        return correo;
    }
}
