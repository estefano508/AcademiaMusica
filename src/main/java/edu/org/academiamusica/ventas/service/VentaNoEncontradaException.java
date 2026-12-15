package edu.org.ventas.service;

public class VentaNoEncontradaException extends RuntimeException {

    public VentaNoEncontradaException(long id) {
        super("No se encontró la venta con ID " + id);
    }
}
