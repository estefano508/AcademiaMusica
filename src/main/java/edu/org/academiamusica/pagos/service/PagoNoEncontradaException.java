package edu.org.academiamusica.pagos.service;

public class PagoNoEncontradaException extends RuntimeException {

    public PagoNoEncontradaException(long id) {
        super("No se encontró la venta con ID " + id);
    }
}
