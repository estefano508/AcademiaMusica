package edu.org.clientes.repository;

public class ClienteConVentasException extends RuntimeException {

    public ClienteConVentasException(long id) {
        super("No se puede eliminar el cliente " + id + " porque tiene ventas asociadas");
    }
}
