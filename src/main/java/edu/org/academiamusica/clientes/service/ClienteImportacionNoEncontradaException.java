package edu.org.clientes.service;

public class ClienteImportacionNoEncontradaException extends RuntimeException {

    public ClienteImportacionNoEncontradaException(String id) {
        super("No se encontró la importación " + id);
    }
}
