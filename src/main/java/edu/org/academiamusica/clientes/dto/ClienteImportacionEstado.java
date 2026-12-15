package edu.org.clientes.dto;

import java.util.List;

public record ClienteImportacionEstado(
        String id,
        String estado,
        String etapa,
        String mensaje,
        int filasProcesadas,
        int filasTotales,
        int clientesImportados,
        int filasOmitidas,
        long tiempoTranscurridoMs,
        List<ClienteImportacionProblema> problemas,
        long problemasAdicionales
) {
}
