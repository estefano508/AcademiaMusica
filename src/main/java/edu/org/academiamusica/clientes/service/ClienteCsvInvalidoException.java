package edu.org.clientes.service;

public class ClienteCsvInvalidoException extends RuntimeException {

    public ClienteCsvInvalidoException(String message) {
        super(message);
    }

    public ClienteCsvInvalidoException(String message, Throwable cause) {
        super(message, cause);
    }
}
