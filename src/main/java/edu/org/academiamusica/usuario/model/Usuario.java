
package edu.org.usuario.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

/** Representa a un usuario autenticable del restaurante. */
public class Usuario {

    private final String username;
    private final String passwordHash;
    private final String nombreCompleto;
    private final String rol;
    private final String correo;
    private final String cedula;

    public Usuario(String username, String passwordHash,
                   String nombreCompleto, String rol, String correo,
                   String cedula) {

        this.username = username;
        this.passwordHash = passwordHash;
        this.nombreCompleto = nombreCompleto;
        this.rol = rol.toUpperCase();
        this.correo = correo;
        this.cedula = cedula;
    }

    public String getUsername() {
        return username;
    }

    @JsonIgnore
    public String getPasswordHash() {
        return passwordHash;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getRol() {
        return rol;
    }

    public String getCorreo() {
        return correo;
    }

    public String getCedula() {
        return cedula;
    }
}
