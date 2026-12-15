package edu.org.academiamusica.cursos.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Representa un plato persistido en el menú. */
public record Curso(
        Long id,
        String nombre,
        String categoria,
        @JsonProperty("tiempo_preparacion_min") Integer tiempoPreparacionMin,
        BigDecimal precio,
        @JsonProperty("fecha_creacion") LocalDate fechaCreacion,
        Boolean disponible
) {
}
