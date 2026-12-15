package edu.org.clientes.exception;

import edu.org.clientes.repository.ClienteAccesoDatosException;
import edu.org.clientes.repository.ClienteConVentasException;
import edu.org.clientes.repository.ClienteDuplicadoException;
import edu.org.clientes.service.ClienteCsvInvalidoException;
import edu.org.clientes.service.ClienteImportacionNoEncontradaException;
import edu.org.clientes.service.ClienteNoEncontradoException;
import edu.org.plato.service.PlatoNoEncontradoException;
import edu.org.ventas.repository.VentaAccesoDatosException;
import edu.org.ventas.service.ClienteVentaNoEncontradoException;
import edu.org.ventas.service.VentaNoEncontradaException;
import edu.org.usuario.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Convierte errores de clientes, importaciones y ventas en respuestas HTTP consistentes. */
@RestControllerAdvice
public class ClienteExceptionHandler {

    @ExceptionHandler({ClienteNoEncontradoException.class, ClienteVentaNoEncontradoException.class,
            VentaNoEncontradaException.class, PlatoNoEncontradoException.class,
            ClienteImportacionNoEncontradaException.class})
    public ResponseEntity<ErrorResponse> noEncontrado(RuntimeException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(exception.getMessage()));
    }

    @ExceptionHandler({ClienteDuplicadoException.class, ClienteConVentasException.class})
    public ResponseEntity<ErrorResponse> duplicado(RuntimeException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse(exception.getMessage()));
    }

    @ExceptionHandler(ClienteCsvInvalidoException.class)
    public ResponseEntity<ErrorResponse> csvInvalido(ClienteCsvInvalidoException exception) {
        return ResponseEntity.badRequest().body(new ErrorResponse(exception.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> solicitudInvalida(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(new ErrorResponse(exception.getMessage()));
    }

    @ExceptionHandler({ClienteAccesoDatosException.class, VentaAccesoDatosException.class})
    public ResponseEntity<ErrorResponse> errorDatos(RuntimeException exception) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("Error interno al acceder a los datos del restaurante"));
    }
}
