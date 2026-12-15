package edu.org.usuario.service;

/** Indica que las credenciales de acceso no son válidas. */
public class CredencialesInvalidasException extends RuntimeException {

    public CredencialesInvalidasException(String mensaje) {
        super(mensaje);
    }
}
