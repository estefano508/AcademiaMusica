package edu.org.academiamusica.cursos.service;

/** Indica que el plato solicitado no existe. */
public class CursoNoEncontradoException extends RuntimeException {

    public CursoNoEncontradoException(long id) {
        super("No existe un plato con ID " + id);
    }
}
