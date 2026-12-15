package edu.org.academiamusica.estudiantes.soap.dto;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

import java.util.ArrayList;
import java.util.List;

@XmlRootElement(name = "listarClientesResponse", namespace = EstudianteSoapResponse.NAMESPACE)
@XmlAccessorType(XmlAccessType.FIELD)
public class ListarEstudiantesSoapResponse {

    @XmlElement(name = "cliente")
    private List<EstudianteSoapResponse> clientes = new ArrayList<>();

    public ListarEstudiantesSoapResponse() {
    }

    public ListarEstudiantesSoapResponse(List<EstudianteSoapResponse> clientes) {
        this.clientes = clientes;
    }
}
