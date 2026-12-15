package edu.org.academiamusica.inscripciones;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import jakarta.validation.constraints.*;

public interface InscripcionService {
    record Entrada(
        @NotBlank @Pattern(regexp="INS-[0-9]{4}", message="Usa INS-0001") String codigo,
        @NotBlank @Size(min=2,max=100) String estudianteNombre,
        @NotBlank @Pattern(regexp="[0-9]{10}",message="Escribe 10 dígitos") String cedula,
        @NotNull LocalDate fechaInscripcion,
        @NotNull @PositiveOrZero @Digits(integer=8,fraction=2) BigDecimal valor,
        @NotBlank @Pattern(regexp="ACTIVA|RETIRADA") String estado,
        @NotNull @Positive Long cursoId
    ) {
        public Entrada {
            if (estudianteNombre != null) estudianteNombre = estudianteNombre.strip();
        }
    }
    record Salida(long id, String codigo, String estudianteNombre, String cedula,
                  LocalDate fechaInscripcion, BigDecimal valor, String estado, long cursoId, String cursoNombre) {}
    record Curso(long id, String nombre, int cupo, int ocupados) {}

    List<Curso> cursos();
    List<Salida> listar();
    Salida buscar(long id);
    Salida porCodigo(String codigo);
    Salida guardar(Long id, Entrada entrada);
    void eliminar(long id);
}
