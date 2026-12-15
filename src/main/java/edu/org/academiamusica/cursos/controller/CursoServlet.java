package edu.org.academiamusica.cursos.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.org.academiamusica.cursos.dto.CursoRequest;
import edu.org.academiamusica.cursos.model.Curso;
import edu.org.academiamusica.cursos.service.CursoNoEncontradoException;
import edu.org.academiamusica.cursos.service.CursoService;
import edu.org.usuario.controller.AuthController;
import edu.org.usuario.model.Usuario;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Validator;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Expone las operaciones HTTP del menú con control por rol. */
public class CursoServlet extends HttpServlet {

    private final CursoService service;
    private final ObjectMapper json;
    private final Validator validator;

    public CursoServlet(CursoService service, ObjectMapper json, Validator validator) {
        this.service = service;
        this.json = json;
        this.validator = validator;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (!autorizar(request, response, "CHEF", "MESERO")) return;
        try {
            Long id = leerId(request);
            if (id == null) {
                List<Curso> platos = service.listar();
                response.setHeader("X-Total-Platos", String.valueOf(platos.size()));
                escribirJson(response, HttpServletResponse.SC_OK, platos);
            } else {
                escribirJson(response, HttpServletResponse.SC_OK, service.obtener(id));
            }
        } catch (RuntimeException exception) {
            responderError(response, exception);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (!autorizar(request, response, "CHEF")) return;
        try {
            if (leerId(request) != null) {
                escribirError(response, HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                        "Para crear, envíe POST /api/platos sin ID");
                return;
            }
            Curso creado = service.crear(leerSolicitud(request));
            escribirJson(response, HttpServletResponse.SC_CREATED, creado);
        } catch (JsonProcessingException exception) {
            escribirError(response, HttpServletResponse.SC_BAD_REQUEST, "El JSON enviado no es válido");
        } catch (IllegalArgumentException exception) {
            escribirError(response, HttpServletResponse.SC_BAD_REQUEST, exception.getMessage());
        } catch (RuntimeException exception) {
            responderError(response, exception);
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (!autorizar(request, response, "CHEF", "MESERO")) return;
        try {
            Long id = leerId(request);
            if (id == null) {
                escribirError(response, HttpServletResponse.SC_BAD_REQUEST, "Indique el ID del plato");
                return;
            }
            escribirJson(response, HttpServletResponse.SC_OK, service.actualizar(id, leerSolicitud(request)));
        } catch (JsonProcessingException exception) {
            escribirError(response, HttpServletResponse.SC_BAD_REQUEST, "El JSON enviado no es válido");
        } catch (IllegalArgumentException exception) {
            escribirError(response, HttpServletResponse.SC_BAD_REQUEST, exception.getMessage());
        } catch (RuntimeException exception) {
            responderError(response, exception);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (!autorizar(request, response, "CHEF")) return;
        try {
            Long id = leerId(request);
            if (id == null) {
                escribirError(response, HttpServletResponse.SC_BAD_REQUEST, "Indique el ID del plato");
                return;
            }
            service.eliminar(id);
            response.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } catch (RuntimeException exception) {
            responderError(response, exception);
        }
    }

    private boolean autorizar(HttpServletRequest request, HttpServletResponse response, String... roles)
            throws IOException {
        var session = request.getSession(false);
        Object value = session == null ? null : session.getAttribute(AuthController.USUARIO_SESION);
        if (!(value instanceof Usuario usuario)) {
            escribirError(response, HttpServletResponse.SC_UNAUTHORIZED, "Inicia sesión para continuar");
            return false;
        }
        for (String role : roles) {
            if (role.equals(usuario.getRol())) return true;
        }
        escribirError(response, HttpServletResponse.SC_FORBIDDEN, "No tienes permiso para esta operación");
        return false;
    }

    private Long leerId(HttpServletRequest request) {
        String path = request.getPathInfo();
        if (path == null || path.equals("/")) return null;
        try {
            long id = Long.parseLong(path.substring(1));
            if (id < 1) throw new NumberFormatException();
            return id;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("El ID debe ser un entero positivo");
        }
    }

    private CursoRequest leerSolicitud(HttpServletRequest request) throws IOException {
        if (request.getContentType() == null
                || !request.getContentType().toLowerCase().startsWith("application/json")) {
            throw new IllegalArgumentException("El cuerpo debe enviarse como JSON");
        }
        CursoRequest plato = json.readValue(request.getInputStream(), CursoRequest.class);
        if (plato == null) {
            throw new IllegalArgumentException("Los datos del plato son obligatorios");
        }
        String violations = validator.validate(plato).stream()
                .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
                .collect(Collectors.joining("; "));
        if (!violations.isBlank()) {
            throw new IllegalArgumentException(violations);
        }
        return plato;
    }

    private void responderError(HttpServletResponse response, RuntimeException exception) throws IOException {
        if (exception instanceof CursoNoEncontradoException) {
            escribirError(response, HttpServletResponse.SC_NOT_FOUND, exception.getMessage());
        } else if (exception instanceof IllegalArgumentException) {
            escribirError(response, HttpServletResponse.SC_BAD_REQUEST, exception.getMessage());
        } else {
            log("Error al procesar una solicitud de platos", exception);
            escribirError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error interno del servidor");
        }
    }

    private void escribirJson(HttpServletResponse response, int status, Object body) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        json.writeValue(response.getOutputStream(), body);
    }

    private void escribirError(HttpServletResponse response, int status, String message) throws IOException {
        escribirJson(response, status, Map.of("mensaje", message));
    }
}
