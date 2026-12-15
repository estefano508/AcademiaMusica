package edu.org.usuario.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Controla la inactividad real de la sesión con independencia de las consultas HTTP. */
@Component
public class SessionActivity {
    private static final String DEADLINE = SessionActivity.class.getName() + ".deadline";
    private final int idleSeconds;

    public SessionActivity(@Value("${restaurante.session.idle-seconds}") int idleSeconds) {
        if (idleSeconds < 1) throw new IllegalArgumentException("El tiempo de sesión debe ser positivo");
        this.idleSeconds = idleSeconds;
    }

    public long touch(HttpSession session) {
        session.setMaxInactiveInterval(idleSeconds);
        long timeout = timeout();
        session.setAttribute(DEADLINE, System.currentTimeMillis() + timeout);
        return timeout;
    }

    public long timeout() {
        return idleSeconds * 1000L;
    }

    public long remaining(HttpSession session) {
        Object deadline = session.getAttribute(DEADLINE);
        return deadline instanceof Long time ? Math.max(0, time - System.currentTimeMillis()) : 0;
    }
}
