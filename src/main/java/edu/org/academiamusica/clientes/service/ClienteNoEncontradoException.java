package edu.org.clientes.service;

public class ClienteNoEncontradoException extends RuntimeException {

    public ClienteNoEncontradoException(long id) {
        super("No se encontró el cliente con ID " + id);
    }
}
