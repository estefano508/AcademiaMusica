package edu.org.clientes.soap.dto;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

import java.util.ArrayList;
import java.util.List;

@XmlRootElement(name = "listarClientesResponse", namespace = ClienteSoapResponse.NAMESPACE)
@XmlAccessorType(XmlAccessType.FIELD)
public class ListarClientesSoapResponse {

    @XmlElement(name = "cliente")
    private List<ClienteSoapResponse> clientes = new ArrayList<>();

    public ListarClientesSoapResponse() {
    }

    public ListarClientesSoapResponse(List<ClienteSoapResponse> clientes) {
        this.clientes = clientes;
    }
}
