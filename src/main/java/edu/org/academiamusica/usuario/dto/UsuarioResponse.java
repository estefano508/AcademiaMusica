package edu.org.usuario.dto;

/** Expone datos públicos del usuario sin revelar su clave. */
public record UsuarioResponse(
        String username,
        String nombre,
        String rol,
        String correo
) {
}
