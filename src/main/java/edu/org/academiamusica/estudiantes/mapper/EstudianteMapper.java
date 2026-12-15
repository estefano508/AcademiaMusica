package edu.org.academiamusica.estudiantes.mapper;

import edu.org.academiamusica.estudiantes.dto.EstudianteRequest;
import edu.org.academiamusica.estudiantes.model.Estudiante;

import java.util.Locale;

/** Convierte datos de entrada al modelo del dominio de clientes. */
public final class EstudianteMapper {

    private EstudianteMapper() {
    }

    public static Estudiante desdeSolicitud(EstudianteRequest request) {
        return new Estudiante(null, request.cedula().trim(),
                request.nombreCompleto().trim(), request.correo().trim().toLowerCase(Locale.ROOT), null);
    }
}
