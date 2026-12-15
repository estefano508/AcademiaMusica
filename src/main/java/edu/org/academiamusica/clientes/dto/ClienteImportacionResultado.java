package edu.org.clientes.dto;

import java.util.List;

public record ClienteImportacionResultado(
        int filasProcesadas,
        int clientesImportados,
        int filasOmitidas,
        List<ClienteImportacionProblema> problemas
) {
}
