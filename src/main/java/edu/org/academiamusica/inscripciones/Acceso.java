package edu.org.academiamusica.inscripciones;

import edu.org.usuario.controller.*;
import edu.org.usuario.model.Usuario;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.core.annotation.Order;

@Component
@Order(100)
class Acceso extends OncePerRequestFilter {
    private final SessionActivity actividad;
    Acceso(SessionActivity actividad) { this.actividad = actividad; }

    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String ruta = req.getServletPath();
        if (ruta.startsWith("/api/v1/auth/") || !(ruta.startsWith("/api/") || ruta.startsWith("/soap"))) {
            chain.doFilter(req,res);
            return;
        }
        var sesion = req.getSession(false);
        if (sesion == null || !(sesion.getAttribute(AuthController.USUARIO_SESION) instanceof Usuario u)
                || actividad.remaining(sesion) <= 0) {
            responder(res,401,"Inicia sesión para continuar");
            return;
        }
        if ("DELETE".equals(req.getMethod()) && !"ADMIN".equals(u.getRol())) {
            responder(res,403,"Solo el administrador puede eliminar");
            return;
        }
        actividad.touch(sesion);
        chain.doFilter(req,res);
    }
    private void responder(HttpServletResponse res, int estado, String mensaje) throws IOException {
        res.setStatus(estado);
        res.setContentType("application/json;charset=UTF-8");
        res.getWriter().write("{\"error\":\""+mensaje+"\",\"campos\":{}}");
    }
}
