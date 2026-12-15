package edu.org.academiamusica.inscripciones;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import edu.org.academiamusica.inscripciones.InscripcionService.*;

@RestController
@RequestMapping("/api/v1")
class InscripcionController {
    private final InscripcionService servicio;
    InscripcionController(InscripcionService servicio) { this.servicio = servicio; }

    @GetMapping("/cursos")
    List<Curso> cursos() { return servicio.cursos(); }

    @GetMapping("/inscripciones")
    List<Salida> listar() { return servicio.listar(); }

    @GetMapping("/inscripciones/{id}")
    Salida buscar(@PathVariable long id) { return servicio.buscar(id); }

    @PostMapping("/inscripciones")
    ResponseEntity<Salida> crear(@RequestBody @Valid Entrada datos) {
        var creada = servicio.guardar(null, datos);
        return ResponseEntity.created(URI.create("/api/v1/inscripciones/"+creada.id())).body(creada);
    }

    @PutMapping("/inscripciones/{id}")
    Salida editar(@PathVariable long id, @RequestBody @Valid Entrada datos) {
        return servicio.guardar(id,datos);
    }

    @DeleteMapping("/inscripciones/{id}")
    ResponseEntity<Void> eliminar(@PathVariable long id) {
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
