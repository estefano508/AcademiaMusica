package edu.org.academiamusica.cursos.mapper;

import edu.org.academiamusica.cursos.dto.CursoRequest;
import edu.org.academiamusica.cursos.model.Curso;

/** Convierte datos de transporte en el modelo de dominio. */
public final class CursoMapper {

    private CursoMapper() {
    }

    public static Curso desdeSolicitud(CursoRequest request) {
        return new Curso(
                null,
                request.nombre().trim(),
                request.categoria().trim(),
                request.tiempoPreparacionMin(),
                request.precio(),
                request.fechaCreacion(),
                request.disponible()
        );
    }
}
