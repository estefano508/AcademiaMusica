package edu.org.usuario.mapper;

import edu.org.usuario.dto.UsuarioResponse;
import edu.org.usuario.model.Usuario;

/** Convierte el usuario de dominio a su respuesta pública. */
public final class UsuarioMapper {

    private UsuarioMapper() {
    }

    public static UsuarioResponse desdeModelo(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getUsername(),
                usuario.getNombreCompleto(),
                usuario.getRol(),
                usuario.getCorreo()
        );
    }
}
