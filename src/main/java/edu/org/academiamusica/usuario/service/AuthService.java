
package edu.org.usuario.service;

import edu.org.usuario.dto.RegistroRequest;
import edu.org.usuario.model.Usuario;
import edu.org.usuario.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Capa de negocio: decide si unas credenciales son válidas.
 *
 * Conexión: AuthController la invoca; ella consulta a UsuarioRepository.
 * UsuarioServletConfig crea la instancia y le pasa el repositorio.
 *
 * SOLID:
 * S: solo contiene la regla de autenticación.
 * D: depende de la interfaz UsuarioRepository.
 */
@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordHashing hashing;

    public AuthService(UsuarioRepository usuarioRepository, PasswordHashing hashing) {
        this.usuarioRepository = usuarioRepository;
        this.hashing = hashing;
    }

    /**
     * Autentica un usuario.
     * Busca el username y comprueba que la contraseña coincida.
     * Devuelve el usuario si las credenciales son correctas;
     * de lo contrario, devuelve un Optional vacío.
     */
    public Optional<Usuario> autenticar(
            String username, String password) {

        if (username == null || password == null) {
            throw new CredencialesInvalidasException(
                    "Usuario y clave son obligatorios");
        }

        Optional<Usuario> usuario = usuarioRepository.findByUsername(username.trim())
                .filter(u -> hashing.matches(password, u.getPasswordHash()));

        if (usuario.isEmpty()) {
            throw new CredencialesInvalidasException(
                    "Credenciales incorrectas");
        }

        Usuario actual = usuario.orElseThrow();
        if (hashing.needsUpgrade(password, actual.getPasswordHash())
                && !usuarioRepository.updatePassword(actual.getUsername(), actual.getPasswordHash(), hashing.encode(password))) {
            throw new CredencialesInvalidasException("Vuelve a iniciar sesión");
        }
        return usuario;
    }

    public void cambiarPassword(String username, String actual, String nueva) {
        Usuario usuario = usuarioRepository.findByUsername(username)
                .filter(u -> hashing.matches(actual, u.getPasswordHash()))
                .orElseThrow(() -> new IllegalArgumentException("La contraseña actual es incorrecta"));
        if (!usuarioRepository.updatePassword(username, usuario.getPasswordHash(), hashing.encode(nueva))) {
            throw new IllegalArgumentException("La contraseña cambió durante la solicitud");
        }
    }

    public Usuario registrar(RegistroRequest datos) {
        if (datos == null) {
            throw new IllegalArgumentException("Los datos del usuario son obligatorios");
        }
        return usuarioRepository.save(new Usuario(
                datos.username().trim(),
                hashing.encode(datos.password()),
                datos.nombreCompleto().trim(),
                "MESERO",
                datos.correo().trim().toLowerCase(),
                datos.cedula().trim()
        ));
    }
}
