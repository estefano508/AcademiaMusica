package edu.org.academiamusica.estudiantes.service;

public class EstudianteImportacionNoEncontradaException extends RuntimeException {

    public EstudianteImportacionNoEncontradaException(String id) {
        super("No se encontró la importación " + id);
    }
}
