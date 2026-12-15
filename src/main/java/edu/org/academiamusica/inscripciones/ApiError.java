package edu.org.academiamusica.inscripciones;

import edu.org.usuario.dto.ErrorResponse;
import edu.org.usuario.service.CredencialesInvalidasException;
import edu.org.usuario.controller.AccesoNoAutorizadoException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import java.util.*;

@RestControllerAdvice
class ApiError {
    // Mantiene el contrato de errores del login.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorResponse> validar(MethodArgumentNotValidException ex) {
        Map<String,String> campos = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(e -> campos.putIfAbsent(e.getField(),e.getDefaultMessage()));
        return ResponseEntity.badRequest().body(new ErrorResponse("Revisa los campos",campos));
    }
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    ResponseEntity<ErrorResponse> formato() { return error(400,"Formato de datos incorrecto"); }

    @ExceptionHandler(NoSuchElementException.class)
    ResponseEntity<ErrorResponse> ausente(NoSuchElementException e) { return error(404,e.getMessage()); }

    @ExceptionHandler(GestionInscripciones.CupoAgotado.class)
    ResponseEntity<ErrorResponse> cupo() { return error(409,"El curso ya alcanzó su cupo"); }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ErrorResponse> conflicto() { return error(409,"Código duplicado o restricción de datos incumplida"); }

    @ExceptionHandler(CredencialesInvalidasException.class)
    ResponseEntity<ErrorResponse> login() { return error(401,"Usuario o contraseña incorrectos. Verifica tu sesión."); }

    @ExceptionHandler(AccesoNoAutorizadoException.class)
    ResponseEntity<ErrorResponse> acceso() { return error(403,"Acceso denegado"); }

    private ResponseEntity<ErrorResponse> error(int estado, String mensaje) {
        return ResponseEntity.status(estado).body(new ErrorResponse(mensaje));
    }
}
