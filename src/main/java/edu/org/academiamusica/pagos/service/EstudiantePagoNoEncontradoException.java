package edu.org.academiamusica.pagos.service;

public class EstudiantePagoNoEncontradoException extends RuntimeException {

    public EstudiantePagoNoEncontradoException(long id) {
        super("No se encontró el cliente con ID " + id);
    }
}
