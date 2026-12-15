package edu.org.academiamusica.estudiantes.dto;

public record EstudianteImportacionAvance(
        String etapa,
        String mensaje,
        int filasProcesadas,
        int filasTotales,
        int clientesImportados,
        int filasOmitidas,
        EstudianteImportacionProblema problema
) {
}
