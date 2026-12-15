package edu.org.usuario.dto;

import java.util.Map;

/** Define el formato JSON común de los errores de autenticación. */
public record ErrorResponse(
        String error,
        Map<String, String> campos
) {

    public ErrorResponse(String error) {
        this(error, Map.of());
    }
}
