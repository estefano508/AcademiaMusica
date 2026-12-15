package edu.org.clientes.soap;

import edu.org.clientes.dto.ClienteRequest;
import edu.org.clientes.model.Cliente;
import edu.org.clientes.service.ClienteService;
import edu.org.clientes.soap.dto.ClienteSoapResponse;
import edu.org.clientes.soap.dto.ListarClientesSoapRequest;
import edu.org.clientes.soap.dto.ListarClientesSoapResponse;
import edu.org.clientes.soap.dto.ObtenerClienteSoapRequest;
import edu.org.clientes.soap.dto.ObtenerClienteSoapResponse;
import edu.org.clientes.soap.dto.RegistrarClienteSoapRequest;
import edu.org.clientes.soap.dto.RegistrarClienteSoapResponse;
import edu.org.usuario.controller.AutorizacionSesion;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;
import org.springframework.ws.transport.context.TransportContextHolder;
import org.springframework.ws.transport.http.HttpServletConnection;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Expone operaciones SOAP de clientes, protegidas para el rol CHEF. */
@Endpoint
public class ClientesSoapEndpoint {

    private static final String NAMESPACE = ClienteSoapResponse.NAMESPACE;

    private final ClienteService service;
    private final Validator validator;

    public ClientesSoapEndpoint(ClienteService service, Validator validator) {
        this.service = service;
        this.validator = validator;
    }

    @PayloadRoot(namespace = NAMESPACE, localPart = "registrarClienteRequest")
    @ResponsePayload
    public RegistrarClienteSoapResponse registrar(
            @RequestPayload RegistrarClienteSoapRequest request) {
        autorizarChef();
        ClienteRequest datos = new ClienteRequest(
                request.getCedula(), request.getNombreCompleto(), request.getCorreo());
        Set<ConstraintViolation<ClienteRequest>> violations = validator.validate(datos);
        if (!violations.isEmpty()) {
            String detalle = violations.stream()
                    .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
                    .sorted()
                    .collect(Collectors.joining("; "));
            throw new IllegalArgumentException(detalle);
        }
        Cliente cliente = service.crear(datos);
        return new RegistrarClienteSoapResponse(cliente.id(), cliente.cedula(),
                cliente.nombreCompleto(), cliente.correo());
    }

    @PayloadRoot(namespace = NAMESPACE, localPart = "obtenerClienteRequest")
    @ResponsePayload
    public ObtenerClienteSoapResponse obtener(@RequestPayload ObtenerClienteSoapRequest request) {
        autorizarChef();
        Cliente cliente = service.obtener(request.getId());
        return new ObtenerClienteSoapResponse(cliente.id(), cliente.cedula(),
                cliente.nombreCompleto(), cliente.correo());
    }

    @PayloadRoot(namespace = NAMESPACE, localPart = "listarClientesRequest")
    @ResponsePayload
    public ListarClientesSoapResponse listar(@RequestPayload ListarClientesSoapRequest request) {
        autorizarChef();
        List<ClienteSoapResponse> clientes = service.listar().stream().map(this::mapear).toList();
        return new ListarClientesSoapResponse(clientes);
    }

    private void autorizarChef() {
        var transport = TransportContextHolder.getTransportContext();
        if (transport == null || !(transport.getConnection() instanceof HttpServletConnection connection)) {
            throw new IllegalStateException("No se pudo validar la sesión SOAP");
        }
        HttpServletRequest request = connection.getHttpServletRequest();
        AutorizacionSesion.requerirRol(request, "CHEF");
    }

    private ClienteSoapResponse mapear(Cliente cliente) {
        return new ClienteSoapResponse(cliente.id(), cliente.cedula(),
                cliente.nombreCompleto(), cliente.correo());
    }
}
