package edu.org.academiamusica.estudiantes.service;

import edu.org.academiamusica.estudiantes.dto.EstudianteImportacionAvance;
import edu.org.academiamusica.estudiantes.dto.EstudianteImportacionEstado;
import edu.org.academiamusica.estudiantes.dto.EstudianteImportacionProblema;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;

/** Ejecuta importaciones fuera del hilo HTTP y conserva su avance para la interfaz. */
@Service
public class EstudianteImportacionJobService {

    private static final Logger LOGGER = LoggerFactory.getLogger(EstudianteImportacionJobService.class);
    private static final int MAX_PROBLEMAS_VISIBLES = 500;
    private static final Duration RETENTION = Duration.ofHours(1);

    private final EstudianteCsvImportService importer;
    private final Executor executor;
    private final ConcurrentHashMap<String, ImportacionJob> jobs = new ConcurrentHashMap<>();

    public EstudianteImportacionJobService(
            EstudianteCsvImportService importer,
            @Qualifier("clienteImportExecutor") Executor executor) {
        this.importer = importer;
        this.executor = executor;
    }

    public EstudianteImportacionEstado iniciar(Path archivo) {
        limpiarExpirados();
        String id = UUID.randomUUID().toString();
        ImportacionJob job = new ImportacionJob(id);
        jobs.put(id, job);
        try {
            executor.execute(() -> ejecutar(job, archivo));
        } catch (RuntimeException exception) {
            jobs.remove(id);
            borrarArchivo(archivo);
            throw exception;
        }
        return job.estado();
    }

    public EstudianteImportacionEstado obtener(String id) {
        ImportacionJob job = jobs.get(id);
        if (job == null) {
            throw new EstudianteImportacionNoEncontradaException(id);
        }
        return job.estado();
    }

    private void ejecutar(ImportacionJob job, Path archivo) {
        try {
            importer.importar(archivo, job::actualizar);
        } catch (RuntimeException exception) {
            LOGGER.error("Falló la importación CSV {}", job.id, exception);
            job.fallar(exception instanceof EstudianteCsvInvalidoException
                    ? exception.getMessage()
                    : "La importación se detuvo por un error al guardar los datos");
        } finally {
            borrarArchivo(archivo);
        }
    }

    private void limpiarExpirados() {
        Instant limite = Instant.now().minus(RETENTION);
        jobs.entrySet().removeIf(entry -> entry.getValue().expirado(limite));
    }

    private void borrarArchivo(Path archivo) {
        try {
            Files.deleteIfExists(archivo);
        } catch (IOException exception) {
            LOGGER.warn("No se pudo eliminar el archivo temporal de importación {}", archivo, exception);
        }
    }

    private static final class ImportacionJob {
        private final String id;
        private final Instant inicio = Instant.now();
        private final List<EstudianteImportacionProblema> problemas = new ArrayList<>();
        private String estado = "EN_PROCESO";
        private String etapa = "RECIBIDO";
        private String mensaje = "Archivo recibido; esperando procesamiento";
        private int filasProcesadas;
        private int filasTotales;
        private int clientesImportados;
        private int filasOmitidas;
        private Instant finalizado;

        private ImportacionJob(String id) {
            this.id = id;
        }

        private synchronized void actualizar(EstudianteImportacionAvance avance) {
            etapa = avance.etapa();
            mensaje = avance.mensaje();
            filasProcesadas = avance.filasProcesadas();
            filasTotales = avance.filasTotales();
            clientesImportados = avance.clientesImportados();
            filasOmitidas = avance.filasOmitidas();
            if (avance.problema() != null && problemas.size() < MAX_PROBLEMAS_VISIBLES) {
                problemas.add(avance.problema());
            }
            if ("COMPLETADO".equals(avance.etapa())) {
                estado = "COMPLETADO";
                finalizado = Instant.now();
            }
        }

        private synchronized void fallar(String error) {
            estado = "ERROR";
            etapa = "ERROR";
            mensaje = error;
            finalizado = Instant.now();
        }

        private synchronized EstudianteImportacionEstado estado() {
            long elapsed = Duration.between(inicio, finalizado == null ? Instant.now() : finalizado).toMillis();
            return new EstudianteImportacionEstado(id, estado, etapa, mensaje,
                    filasProcesadas, filasTotales, clientesImportados, filasOmitidas,
                    elapsed, List.copyOf(problemas), Math.max(0, filasOmitidas - problemas.size()));
        }

        private synchronized boolean expirado(Instant limite) {
            return finalizado != null && finalizado.isBefore(limite);
        }
    }
}
