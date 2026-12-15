package edu.org.academiamusica.estudiantes.exception;

import edu.org.academiamusica.estudiantes.repository.EstudianteAccesoDatosException;
import edu.org.academiamusica.estudiantes.repository.EstudianteConPagosException;
import edu.org.academiamusica.estudiantes.repository.EstudianteDuplicadoException;
import edu.org.academiamusica.estudiantes.service.EstudianteCsvInvalidoException;
import edu.org.academiamusica.estudiantes.service.EstudianteImportacionNoEncontradaException;
import edu.org.academiamusica.estudiantes.service.EstudianteNoEncontradoException;
import edu.org.academiamusica.cursos.service.CursoNoEncontradoException;
import edu.org.academiamusica.pagos.repository.PagoAccesoDatosException;
import edu.org.academiamusica.pagos.service.EstudiantePagoNoEncontradoException;
import edu.org.academiamusica.pagos.service.PagoNoEncontradaException;
import edu.org.usuario.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Convierte errores de clientes, importaciones y ventas en respuestas HTTP consistentes. */
@RestControllerAdvice
public class EstudianteExceptionHandler {

    @ExceptionHandler({EstudianteNoEncontradoException.class, EstudiantePagoNoEncontradoException.class,
            PagoNoEncontradaException.class, CursoNoEncontradoException.class,
            EstudianteImportacionNoEncontradaException.class})
    public ResponseEntity<ErrorResponse> noEncontrado(RuntimeException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(exception.getMessage()));
    }

    @ExceptionHandler({EstudianteDuplicadoException.class, EstudianteConPagosException.class})
    public ResponseEntity<ErrorResponse> duplicado(RuntimeException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse(exception.getMessage()));
    }

    @ExceptionHandler(EstudianteCsvInvalidoException.class)
    public ResponseEntity<ErrorResponse> csvInvalido(EstudianteCsvInvalidoException exception) {
        return ResponseEntity.badRequest().body(new ErrorResponse(exception.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> solicitudInvalida(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(new ErrorResponse(exception.getMessage()));
    }

    @ExceptionHandler({EstudianteAccesoDatosException.class, PagoAccesoDatosException.class})
    public ResponseEntity<ErrorResponse> errorDatos(RuntimeException exception) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("Error interno al acceder a los datos del restaurante"));
    }
}
