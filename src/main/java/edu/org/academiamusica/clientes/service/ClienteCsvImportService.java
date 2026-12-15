package edu.org.clientes.service;

import edu.org.clientes.dto.ClienteImportacionProblema;
import edu.org.clientes.dto.ClienteImportacionResultado;
import edu.org.clientes.dto.ClienteImportacionAvance;
import edu.org.clientes.dto.ClienteRequest;
import edu.org.clientes.repository.ClienteDuplicadoException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/** Importa solo identidad y contacto; ignora el resto de columnas del archivo. */
@Service
public class ClienteCsvImportService {

    private static final int MAX_PROBLEMAS_DEVUELTOS = 500;
    private static final Set<String> ACCEPTED_HEADERS = Set.of(
            "cedula", "nombre", "nombre_completo", "correo", "email");

    private final ClienteService clienteService;
    private final Validator validator;

    public ClienteCsvImportService(ClienteService clienteService, Validator validator) {
        this.clienteService = clienteService;
        this.validator = validator;
    }

    public ClienteImportacionResultado importar(MultipartFile archivo) {
        if (archivo.isEmpty()) {
            throw new ClienteCsvInvalidoException("Selecciona un archivo CSV no vacío");
        }
        Path archivoTemporal = null;
        try {
            archivoTemporal = Files.createTempFile("clientes-csv-", ".csv");
            try (var input = archivo.getInputStream()) {
                Files.copy(input, archivoTemporal, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
            return importar(archivoTemporal, avance -> { });
        } catch (IOException exception) {
            throw new ClienteCsvInvalidoException("No se pudo leer el archivo CSV", exception);
        } finally {
            if (archivoTemporal != null) {
                try {
                    Files.deleteIfExists(archivoTemporal);
                } catch (IOException exception) {
                    throw new ClienteCsvInvalidoException("No se pudo limpiar el archivo temporal de importación", exception);
                }
            }
        }
    }

    public ClienteImportacionResultado importar(Path archivo, Consumer<ClienteImportacionAvance> avance) {
        List<ClienteImportacionProblema> problemas = new ArrayList<>();
        try {
            avance.accept(new ClienteImportacionAvance(
                    "VALIDANDO", "Verificando encabezados y contando registros", 0, 0, 0, 0, null));
            int total = contarFilas(archivo);
            Map<String, String> headers;
            int procesadas = 0;
            int importadas = 0;
            int omitidas = 0;
            try (CSVParser parser = abrirParser(archivo)) {
                headers = resolverHeaders(parser);
                avance.accept(new ClienteImportacionAvance(
                        "IMPORTANDO", "Validando datos y guardando clientes", 0, total, 0, 0, null));
                for (CSVRecord fila : parser) {
                    procesadas++;
                    long numeroFila = fila.getRecordNumber() + 1;
                    ClienteRequest cliente = new ClienteRequest(
                            valor(fila, headers.get("cedula")),
                            valor(fila, headers.getOrDefault("nombre_completo", headers.get("nombre"))),
                            valor(fila, headers.getOrDefault("correo", headers.get("email"))));
                    ClienteImportacionProblema problema = validarYGuardar(cliente, numeroFila);
                    if (problema == null) {
                        importadas++;
                    } else {
                        omitidas++;
                        if (problemas.size() < MAX_PROBLEMAS_DEVUELTOS) {
                            problemas.add(problema);
                        }
                    }
                    avance.accept(new ClienteImportacionAvance(
                            "IMPORTANDO", "Procesando fila " + procesadas + " de " + total,
                            procesadas, total, importadas, omitidas, problema));
                }
            }
            ClienteImportacionResultado resultado = new ClienteImportacionResultado(
                    procesadas, importadas, omitidas, List.copyOf(problemas));
            avance.accept(new ClienteImportacionAvance(
                    "COMPLETADO", "Importación completada", procesadas, total,
                    importadas, omitidas, null));
            return resultado;
        } catch (IOException | IllegalArgumentException exception) {
            if (exception instanceof ClienteCsvInvalidoException invalidCsv) {
                throw invalidCsv;
            }
            throw new ClienteCsvInvalidoException("El archivo no tiene un formato CSV válido", exception);
        }
    }

    private ClienteImportacionProblema validarYGuardar(ClienteRequest cliente, long fila) {
        Set<ConstraintViolation<ClienteRequest>> violations = validator.validate(cliente);
        if (!violations.isEmpty()) {
            String detalle = violations.stream()
                    .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
                    .sorted()
                    .collect(Collectors.joining("; "));
            return new ClienteImportacionProblema(fila, detalle);
        }
        try {
            clienteService.crear(cliente);
            return null;
        } catch (ClienteDuplicadoException exception) {
            return new ClienteImportacionProblema(fila, exception.getMessage());
        }
    }

    private int contarFilas(Path archivo) throws IOException {
        int total = 0;
        try (CSVParser parser = abrirParser(archivo)) {
            resolverHeaders(parser);
            for (CSVRecord ignored : parser) {
                total++;
                if (total == Integer.MAX_VALUE) {
                    throw new ClienteCsvInvalidoException("El archivo excede la cantidad máxima de filas");
                }
            }
        }
        return total;
    }

    private CSVParser abrirParser(Path archivo) throws IOException {
        Reader reader = new InputStreamReader(Files.newInputStream(archivo), StandardCharsets.UTF_8);
        try {
            return CSVFormat.DEFAULT.builder()
                    .setHeader()
                    .setSkipHeaderRecord(true)
                    .setIgnoreEmptyLines(true)
                    .setTrim(true)
                    .build()
                    .parse(reader);
        } catch (IOException | RuntimeException exception) {
            reader.close();
            throw exception;
        }
    }

    private Map<String, String> resolverHeaders(CSVParser parser) {
        Map<String, String> headers = new HashMap<>();
        parser.getHeaderMap().keySet().forEach(header -> {
            String normalizado = normalizar(header);
            if (ACCEPTED_HEADERS.contains(normalizado)) {
                headers.putIfAbsent(normalizado, header);
            }
        });
        if (!headers.containsKey("cedula")
                || !(headers.containsKey("nombre_completo") || headers.containsKey("nombre"))
                || !(headers.containsKey("correo") || headers.containsKey("email"))) {
            throw new ClienteCsvInvalidoException(
                    "El CSV debe incluir las columnas cedula, nombre_completo y correo (o email)");
        }
        return headers;
    }

    private String valor(CSVRecord fila, String columna) {
        return columna == null || !fila.isSet(columna) ? "" : fila.get(columna).trim();
    }

    private String normalizar(String header) {
        String sinAcentos = Normalizer.normalize(header.replace("\uFEFF", ""), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sinAcentos.trim().toLowerCase(Locale.ROOT);
    }
}
