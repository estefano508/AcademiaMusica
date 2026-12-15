package edu.org.ventas.service;

public class ClienteVentaNoEncontradoException extends RuntimeException {

    public ClienteVentaNoEncontradoException(long id) {
        super("No se encontró el cliente con ID " + id);
    }
}
