package edu.org.academiamusica.estudiantes.dto;

import java.util.List;

public record EstudianteImportacionResultado(
        int filasProcesadas,
        int clientesImportados,
        int filasOmitidas,
        List<EstudianteImportacionProblema> problemas
) {
}
