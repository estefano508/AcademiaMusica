package edu.org.usuario.controller;

import edu.org.usuario.dto.LoginRequest;
import edu.org.usuario.dto.CambioPasswordRequest;
import edu.org.usuario.dto.RegistroRequest;
import edu.org.usuario.dto.UsuarioResponse;
import edu.org.usuario.mapper.UsuarioMapper;
import edu.org.usuario.model.Usuario;
import edu.org.usuario.service.AuthService;
import edu.org.usuario.service.CredencialesInvalidasException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Capa de presentación (HTTP).
 * Recibe las solicitudes de autenticación y responde al cliente.
 *
 * Flujo:
 * Cliente -> AuthController -> AuthService -> UsuarioRepository.
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    // Nombre del atributo de sesión.
    public static final String USUARIO_SESION = "usuario";

    private final AuthService authService;
    private final SessionActivity activity;

    public AuthController(AuthService authService, SessionActivity activity) {
        this.authService = authService;
        this.activity = activity;
    }

    /**
     * POST /api/v1/auth/login
     * Verifica las credenciales del usuario.
     */
    @PostMapping("/login")
    public ResponseEntity<UsuarioResponse> login(
            @Valid @RequestBody LoginRequest datos,
            HttpServletRequest request) {

        Usuario usuario = authService.autenticar(
                datos.username(),
                datos.password()
        ).orElseThrow(() -> new CredencialesInvalidasException(
                "Credenciales incorrectas"));

        var oldSession = request.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        var session = request.getSession(true);
        session.setAttribute(USUARIO_SESION, new Usuario(usuario.getUsername(), null,
                usuario.getNombreCompleto(), usuario.getRol(), usuario.getCorreo(), usuario.getCedula()));

        return ResponseEntity.ok().header("X-Session-Remaining-Ms", Long.toString(activity.touch(session)))
                .header("X-Session-Duration-Ms", Long.toString(activity.timeout()))
                .body(UsuarioMapper.desdeModelo(usuario));
    }

    /**
     * POST /api/v1/auth/register
     * Crea una cuenta nueva con el rol de menor privilegio.
     */
    @PostMapping("/register")
    public ResponseEntity<UsuarioResponse> registrar(
            @Valid @RequestBody RegistroRequest datos) {

        Usuario usuario = authService.registrar(datos);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(UsuarioMapper.desdeModelo(usuario));
    }

    @PostMapping("/users")
    public ResponseEntity<UsuarioResponse> registrarDesdeModulo(
            @Valid @RequestBody RegistroRequest datos,
            HttpServletRequest request) {

        var sesion = request.getSession(false);
        Object value = sesion == null ? null : sesion.getAttribute(USUARIO_SESION);
        if (!(value instanceof Usuario usuario)
                || !("CHEF".equals(usuario.getRol()) || "ADMIN".equals(usuario.getRol()))) {
            throw new AccesoNoAutorizadoException(
                    "Solo un administrador o chef puede agregar usuarios");
        }

        Usuario nuevoUsuario = authService.registrar(datos);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(UsuarioMapper.desdeModelo(nuevoUsuario));
    }

    @GetMapping("/me")
    public ResponseEntity<UsuarioResponse> usuarioActual(
            HttpServletRequest request) {

        var sesion = request.getSession(false);
        Object value = sesion == null ? null : sesion.getAttribute(USUARIO_SESION);
        Usuario usuario = value instanceof Usuario actual ? actual : null;

        if (usuario == null) {
            throw new CredencialesInvalidasException(
                    "No hay una sesión activa");
        }

        return ResponseEntity.ok().header("X-Session-Remaining-Ms", Long.toString(activity.remaining(sesion)))
                .header("X-Session-Duration-Ms", Long.toString(activity.timeout()))
                .body(UsuarioMapper.desdeModelo(usuario));
    }

    @PostMapping("/activity")
    public ResponseEntity<Void> registrarActividad(HttpServletRequest request) {
        var session = request.getSession(false);
        if (session == null) throw new CredencialesInvalidasException("No hay una sesión activa");
        synchronized (session) {
            try {
                if (session.getAttribute(USUARIO_SESION) != null && activity.remaining(session) > 0) {
                    return ResponseEntity.noContent()
                            .header("X-Session-Remaining-Ms", Long.toString(activity.touch(session))).build();
                }
            } catch (IllegalStateException ignored) {
                // La sesión se cerró en paralelo.
            }
        }
        throw new CredencialesInvalidasException("No hay una sesión activa");
    }

    @PutMapping("/password")
    public ResponseEntity<Void> cambiarPassword(@Valid @RequestBody CambioPasswordRequest datos,
                                                  HttpServletRequest request) {
        var usuario = AutorizacionSesion.requerirRol(request, "CHEF", "MESERO");
        authService.cambiarPassword(usuario.getUsername(), datos.actual(), datos.nueva());
        return cerrarSesion(request);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> cerrarSesion(
            HttpServletRequest request) {

        var sesion = request.getSession(false);
        if (sesion != null) {
            sesion.invalidate();
        }

        return ResponseEntity.noContent().build();
    }
}
