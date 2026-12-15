package edu.org.usuario.controller;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Set;

/** Expira la sesión por actividad real y protege mutaciones de origen cruzado. */
@Component
public class SessionSecurityFilter extends OncePerRequestFilter {
    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS");
    private final SessionActivity activity;
    private final List<String> origins;

    public SessionSecurityFilter(SessionActivity activity, @Value("${restaurante.web.allowed-origins:http://localhost:5173,http://127.0.0.1:5173,http://localhost:8080,http://127.0.0.1:8080}") List<String> origins) {
        this.activity = activity;
        this.origins = origins;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String path = request.getServletPath();
        boolean authenticated = verifySession(request);
        if (!SAFE_METHODS.contains(request.getMethod()) && (path.startsWith("/api/") || path.equals("/ws"))) {
            String origin = request.getHeader("Origin");
            boolean publicAuth = path.equals("/api/v1/auth/login") || path.equals("/api/v1/auth/register");
            if ((origin != null && !origins.contains(origin))
                    || (path.startsWith("/api/") && (publicAuth || authenticated)
                        && !"1".equals(request.getHeader("X-Restaurante-Request")))) {
                response.setStatus(403);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"error\":\"Solicitud de origen no autorizado\"}");
                return;
            }
        }
        chain.doFilter(request, response);
    }

    private boolean verifySession(HttpServletRequest request) {
        var session = request.getSession(false);
        if (session != null) {
            synchronized (session) {
                try {
                    if (session.getAttribute(AuthController.USUARIO_SESION) != null) {
                        if (activity.remaining(session) > 0) return true;
                        session.invalidate();
                    }
                } catch (IllegalStateException ignored) {
                    // Otra solicitud cerró esta sesión.
                }
            }
        }
        return false;
    }
}
