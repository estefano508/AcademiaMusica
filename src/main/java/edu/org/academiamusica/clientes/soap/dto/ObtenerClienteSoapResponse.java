package edu.org.clientes.soap.dto;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlRootElement(name = "obtenerClienteResponse", namespace = ClienteSoapResponse.NAMESPACE)
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {"id", "cedula", "nombreCompleto", "correo"})
public class ObtenerClienteSoapResponse {

    @XmlElement(required = true)
    private long id;
    @XmlElement(required = true)
    private String cedula;
    @XmlElement(required = true)
    private String nombreCompleto;
    @XmlElement(required = true)
    private String correo;

    public ObtenerClienteSoapResponse() {
    }

    public ObtenerClienteSoapResponse(long id, String cedula, String nombreCompleto, String correo) {
        this.id = id;
        this.cedula = cedula;
        this.nombreCompleto = nombreCompleto;
        this.correo = correo;
    }
}
