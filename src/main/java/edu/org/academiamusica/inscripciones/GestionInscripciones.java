package edu.org.academiamusica.inscripciones;

import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class GestionInscripciones implements InscripcionService {
    private final InscripcionRepository repo;
    GestionInscripciones(InscripcionRepository repo) { this.repo = repo; }

    public List<Curso> cursos() { return repo.cursos(); }
    public List<Salida> listar() { return repo.listar(); }
    public Salida buscar(long id) { return repo.buscar(id).orElseThrow(GestionInscripciones::ausente); }
    public Salida porCodigo(String codigo) {
        return repo.porCodigo(codigo).orElseThrow(GestionInscripciones::ausente);
    }
    private static NoSuchElementException ausente() {
        return new NoSuchElementException("No existe la inscripción");
    }
    @Transactional
    public Salida guardar(Long id, Entrada e) {
        if (id != null) buscar(id);
        // Serializa la reserva del último cupo y excluye la propia fila al editar.
        int cupo = repo.bloquearCurso(e.cursoId())
            .orElseThrow(() -> new NoSuchElementException("El curso no existe"));
        if ("ACTIVA".equals(e.estado()) && repo.activas(e.cursoId(), id == null ? 0 : id) >= cupo) {
            throw new CupoAgotado();
        }
        if (id == null) id = repo.crear(e);
        else if (repo.editar(id,e) == 0) throw ausente();
        return buscar(id);
    }
    public void eliminar(long id) {
        if (repo.eliminar(id) == 0) throw ausente();
    }
    static class CupoAgotado extends RuntimeException {}
}
