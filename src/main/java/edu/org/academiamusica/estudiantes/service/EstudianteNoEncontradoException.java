package edu.org.academiamusica.estudiantes.service;

public class EstudianteNoEncontradoException extends RuntimeException {

    public EstudianteNoEncontradoException(long id) {
        super("No se encontró el cliente con ID " + id);
    }
}
