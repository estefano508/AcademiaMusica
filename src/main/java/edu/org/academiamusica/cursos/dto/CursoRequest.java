package edu.org.academiamusica.cursos.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Transporta y valida los datos de entrada de un plato. */
public record CursoRequest(
        @NotBlank @Size(max = 100) String nombre,
        @NotBlank @Size(max = 60) String categoria,
        @JsonProperty("tiempo_preparacion_min")
        @NotNull @Positive Integer tiempoPreparacionMin,
        @NotNull @DecimalMin(value = "0.01") @Digits(integer = 8, fraction = 2) BigDecimal precio,
        @JsonProperty("fecha_creacion") @NotNull LocalDate fechaCreacion,
        @NotNull Boolean disponible
) {
}
