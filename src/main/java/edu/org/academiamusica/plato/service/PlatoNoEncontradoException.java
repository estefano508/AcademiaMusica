package edu.org.plato.service;

/** Indica que el plato solicitado no existe. */
public class PlatoNoEncontradoException extends RuntimeException {

    public PlatoNoEncontradoException(long id) {
        super("No existe un plato con ID " + id);
    }
}
