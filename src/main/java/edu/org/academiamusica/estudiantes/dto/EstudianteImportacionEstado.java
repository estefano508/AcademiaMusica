package edu.org.academiamusica.estudiantes.dto;

import java.util.List;

public record EstudianteImportacionEstado(
        String id,
        String estado,
        String etapa,
        String mensaje,
        int filasProcesadas,
        int filasTotales,
        int clientesImportados,
        int filasOmitidas,
        long tiempoTranscurridoMs,
        List<EstudianteImportacionProblema> problemas,
        long problemasAdicionales
) {
}
