package edu.org.plato.mapper;

import edu.org.plato.dto.PlatoRequest;
import edu.org.plato.model.Plato;

/** Convierte datos de transporte en el modelo de dominio. */
public final class PlatoMapper {

    private PlatoMapper() {
    }

    public static Plato desdeSolicitud(PlatoRequest request) {
        return new Plato(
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
