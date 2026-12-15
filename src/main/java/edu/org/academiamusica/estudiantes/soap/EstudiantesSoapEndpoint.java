package edu.org.academiamusica.estudiantes.soap;

import edu.org.academiamusica.estudiantes.dto.EstudianteRequest;
import edu.org.academiamusica.estudiantes.model.Estudiante;
import edu.org.academiamusica.estudiantes.service.EstudianteService;
import edu.org.academiamusica.estudiantes.soap.dto.EstudianteSoapResponse;
import edu.org.academiamusica.estudiantes.soap.dto.ListarEstudiantesSoapRequest;
import edu.org.academiamusica.estudiantes.soap.dto.ListarEstudiantesSoapResponse;
import edu.org.academiamusica.estudiantes.soap.dto.ObtenerEstudianteSoapRequest;
import edu.org.academiamusica.estudiantes.soap.dto.ObtenerEstudianteSoapResponse;
import edu.org.academiamusica.estudiantes.soap.dto.RegistrarEstudianteSoapRequest;
import edu.org.academiamusica.estudiantes.soap.dto.RegistrarEstudianteSoapResponse;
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
public class EstudiantesSoapEndpoint {

    private static final String NAMESPACE = EstudianteSoapResponse.NAMESPACE;

    private final EstudianteService service;
    private final Validator validator;

    public EstudiantesSoapEndpoint(EstudianteService service, Validator validator) {
        this.service = service;
        this.validator = validator;
    }

    @PayloadRoot(namespace = NAMESPACE, localPart = "registrarClienteRequest")
    @ResponsePayload
    public RegistrarEstudianteSoapResponse registrar(
            @RequestPayload RegistrarEstudianteSoapRequest request) {
        autorizarChef();
        EstudianteRequest datos = new EstudianteRequest(
                request.getCedula(), request.getNombreCompleto(), request.getCorreo());
        Set<ConstraintViolation<EstudianteRequest>> violations = validator.validate(datos);
        if (!violations.isEmpty()) {
            String detalle = violations.stream()
                    .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
                    .sorted()
                    .collect(Collectors.joining("; "));
            throw new IllegalArgumentException(detalle);
        }
        Estudiante cliente = service.crear(datos);
        return new RegistrarEstudianteSoapResponse(cliente.id(), cliente.cedula(),
                cliente.nombreCompleto(), cliente.correo());
    }

    @PayloadRoot(namespace = NAMESPACE, localPart = "obtenerClienteRequest")
    @ResponsePayload
    public ObtenerEstudianteSoapResponse obtener(@RequestPayload ObtenerEstudianteSoapRequest request) {
        autorizarChef();
        Estudiante cliente = service.obtener(request.getId());
        return new ObtenerEstudianteSoapResponse(cliente.id(), cliente.cedula(),
                cliente.nombreCompleto(), cliente.correo());
    }

    @PayloadRoot(namespace = NAMESPACE, localPart = "listarClientesRequest")
    @ResponsePayload
    public ListarEstudiantesSoapResponse listar(@RequestPayload ListarEstudiantesSoapRequest request) {
        autorizarChef();
        List<EstudianteSoapResponse> clientes = service.listar().stream().map(this::mapear).toList();
        return new ListarEstudiantesSoapResponse(clientes);
    }

    private void autorizarChef() {
        var transport = TransportContextHolder.getTransportContext();
        if (transport == null || !(transport.getConnection() instanceof HttpServletConnection connection)) {
            throw new IllegalStateException("No se pudo validar la sesión SOAP");
        }
        HttpServletRequest request = connection.getHttpServletRequest();
        AutorizacionSesion.requerirRol(request, "CHEF");
    }

    private EstudianteSoapResponse mapear(Estudiante cliente) {
        return new EstudianteSoapResponse(cliente.id(), cliente.cedula(),
                cliente.nombreCompleto(), cliente.correo());
    }
}
