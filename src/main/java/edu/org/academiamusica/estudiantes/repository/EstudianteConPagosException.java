package edu.org.academiamusica.estudiantes.repository;

public class EstudianteConPagosException extends RuntimeException {

    public EstudianteConPagosException(long id) {
        super("No se puede eliminar el cliente " + id + " porque tiene ventas asociadas");
    }
}
