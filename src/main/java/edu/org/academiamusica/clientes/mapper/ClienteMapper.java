package edu.org.clientes.mapper;

import edu.org.clientes.dto.ClienteRequest;
import edu.org.clientes.model.Cliente;

import java.util.Locale;

/** Convierte datos de entrada al modelo del dominio de clientes. */
public final class ClienteMapper {

    private ClienteMapper() {
    }

    public static Cliente desdeSolicitud(ClienteRequest request) {
        return new Cliente(null, request.cedula().trim(),
                request.nombreCompleto().trim(), request.correo().trim().toLowerCase(Locale.ROOT), null);
    }
}
