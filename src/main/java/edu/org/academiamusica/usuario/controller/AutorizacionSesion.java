package edu.org.usuario.controller;

import edu.org.usuario.model.Usuario;
import edu.org.usuario.service.CredencialesInvalidasException;
import jakarta.servlet.http.HttpServletRequest;

/** Reutiliza la autorización basada en la sesión HTTP en los módulos protegidos. */
public final class AutorizacionSesion {

    private AutorizacionSesion() {
    }

    public static Usuario requerirRol(HttpServletRequest request, String... roles) {
        var session = request.getSession(false);
        Object value = session == null ? null : session.getAttribute(AuthController.USUARIO_SESION);
        if (!(value instanceof Usuario usuario)) {
            throw new CredencialesInvalidasException("Inicia sesión para continuar");
        }
        for (String role : roles) {
            if (role.equals(usuario.getRol())) {
                return usuario;
            }
        }
        throw new AccesoNoAutorizadoException("No tienes permiso para esta operación");
    }
}
