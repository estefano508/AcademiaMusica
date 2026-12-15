package edu.org.academiamusica.estudiantes.model;

import java.time.OffsetDateTime;

/** Representa los datos de contacto de un cliente del restaurante. */
public record Estudiante(
        Long id,
        String cedula,
        String nombreCompleto,
        String correo,
        OffsetDateTime fechaRegistro,
        boolean publicidadAutorizada
) {
    public Estudiante(Long id, String cedula, String nombreCompleto, String correo, OffsetDateTime fechaRegistro) {
        this(id, cedula, nombreCompleto, correo, fechaRegistro, false);
    }
}
