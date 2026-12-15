package edu.org.clientes.dto;

public record ClienteImportacionAvance(
        String etapa,
        String mensaje,
        int filasProcesadas,
        int filasTotales,
        int clientesImportados,
        int filasOmitidas,
        ClienteImportacionProblema problema
) {
}
