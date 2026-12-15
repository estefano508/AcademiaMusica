package edu.org.academiamusica.estudiantes.service;

public class EstudianteCsvInvalidoException extends RuntimeException {

    public EstudianteCsvInvalidoException(String message) {
        super(message);
    }

    public EstudianteCsvInvalidoException(String message, Throwable cause) {
        super(message, cause);
    }
}
