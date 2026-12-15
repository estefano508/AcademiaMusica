package edu.org.academiamusica.cursos.repository;

import edu.org.academiamusica.cursos.model.Curso;

import java.util.List;
import java.util.Optional;

/** Define las operaciones de persistencia del menú. */
public interface CursoRepository {
    List<Curso> findAll();

    Optional<Curso> findById(long id);

    Curso save(Curso plato);

    boolean update(Curso plato);

    boolean deleteById(long id);
}
