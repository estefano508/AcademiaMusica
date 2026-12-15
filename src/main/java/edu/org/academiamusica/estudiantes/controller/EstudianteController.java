package edu.org.academiamusica.estudiantes.controller;

import edu.org.academiamusica.estudiantes.dto.EstudianteImportacionEstado;
import edu.org.academiamusica.estudiantes.dto.EstudianteRequest;
import edu.org.academiamusica.estudiantes.model.Estudiante;
import edu.org.academiamusica.estudiantes.service.EstudianteImportacionJobService;
import edu.org.academiamusica.estudiantes.service.EstudianteService;
import edu.org.usuario.controller.AutorizacionSesion;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Expone la administración REST de clientes, exclusiva para CHEF. */
@RestController
@RequestMapping("/api/v1/clientes")
public class EstudianteController {

    private final EstudianteService clienteService;
    private final EstudianteImportacionJobService importacionJobService;

    public EstudianteController(
            EstudianteService clienteService, EstudianteImportacionJobService importacionJobService) {
        this.clienteService = clienteService;
        this.importacionJobService = importacionJobService;
    }

    @GetMapping
    public List<Estudiante> listar(HttpServletRequest request) {
        AutorizacionSesion.requerirRol(request, "CHEF");
        return clienteService.listar();
    }

    @GetMapping("/{id}")
    public Estudiante obtener(@PathVariable long id, HttpServletRequest request) {
        AutorizacionSesion.requerirRol(request, "CHEF");
        return clienteService.obtener(id);
    }

    @PostMapping
    public ResponseEntity<Estudiante> crear(
            @Valid @RequestBody EstudianteRequest datos,
            HttpServletRequest request) {
        AutorizacionSesion.requerirRol(request, "CHEF");
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteService.crear(datos));
    }

    @PutMapping("/{id}")
    public Estudiante actualizar(
            @PathVariable long id,
            @Valid @RequestBody EstudianteRequest datos,
            HttpServletRequest request) {
        AutorizacionSesion.requerirRol(request, "CHEF");
        return clienteService.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable long id, HttpServletRequest request) {
        AutorizacionSesion.requerirRol(request, "CHEF");
        clienteService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/publicidad")
    public ResponseEntity<Void> actualizarPublicidad(@PathVariable long id,
            @Valid @RequestBody Consentimiento consentimiento, HttpServletRequest request) {
        AutorizacionSesion.requerirRol(request, "CHEF");
        clienteService.actualizarPublicidad(id, consentimiento.autorizada());
        return ResponseEntity.noContent().build();
    }

    public record Consentimiento(@NotNull Boolean autorizada) {}

    @PostMapping(value = "/importaciones", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<EstudianteImportacionEstado> importar(
            @RequestPart("archivo") MultipartFile archivo,
            HttpServletRequest request) {
        AutorizacionSesion.requerirRol(request, "CHEF");
        if (archivo.isEmpty()) {
            throw new IllegalArgumentException("Selecciona un archivo CSV no vacío");
        }
        Path rutaTemporal = null;
        try {
            rutaTemporal = Files.createTempFile("clientes-importacion-", ".csv");
            try (var input = archivo.getInputStream()) {
                Files.copy(input, rutaTemporal, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
            EstudianteImportacionEstado estado = importacionJobService.iniciar(rutaTemporal);
            return ResponseEntity.accepted().body(estado);
        } catch (IOException exception) {
            if (rutaTemporal != null) {
                try {
                    Files.deleteIfExists(rutaTemporal);
                } catch (IOException cleanupException) {
                    exception.addSuppressed(cleanupException);
                }
            }
            throw new IllegalArgumentException("No se pudo guardar el archivo para importación", exception);
        }
    }

    @GetMapping("/importaciones/{id}")
    public EstudianteImportacionEstado estadoImportacion(
            @PathVariable String id, HttpServletRequest request) {
        AutorizacionSesion.requerirRol(request, "CHEF");
        return importacionJobService.obtener(id);
    }
}
