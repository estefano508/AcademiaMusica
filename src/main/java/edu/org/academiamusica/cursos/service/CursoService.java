package edu.org.academiamusica.cursos.service;

import edu.org.academiamusica.cursos.dto.CursoRequest;
import edu.org.academiamusica.cursos.mapper.CursoMapper;
import edu.org.academiamusica.cursos.model.Curso;
import edu.org.academiamusica.cursos.repository.CursoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/** Aplica las reglas de negocio para administrar el menú. */
@Service
public class CursoService {

    private final CursoRepository repository;

    public CursoService(CursoRepository repository) {
        this.repository = repository;
    }

    public List<Curso> listar() {
        return repository.findAll();
    }

    public Curso obtener(long id) {
        return repository.findById(id).orElseThrow(() -> new CursoNoEncontradoException(id));
    }

    public Curso crear(CursoRequest request) {
        return repository.save(CursoMapper.desdeSolicitud(request));
    }

    public Curso actualizar(long id, CursoRequest request) {
        obtener(id);
        Curso plato = CursoMapper.desdeSolicitud(request);
        Curso actualizado = new Curso(id, plato.nombre(), plato.categoria(),
                plato.tiempoPreparacionMin(), plato.precio(),
                plato.fechaCreacion(), plato.disponible());
        if (!repository.update(actualizado)) {
            throw new CursoNoEncontradoException(id);
        }
        return actualizado;
    }

    public void eliminar(long id) {
        if (!repository.deleteById(id)) {
            throw new CursoNoEncontradoException(id);
        }
    }
}
