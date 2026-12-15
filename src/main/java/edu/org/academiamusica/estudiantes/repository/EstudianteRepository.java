package edu.org.academiamusica.estudiantes.repository;

import edu.org.academiamusica.estudiantes.model.Estudiante;

import java.util.List;
import java.util.Optional;

public interface EstudianteRepository {

    List<Estudiante> findAll();

    Optional<Estudiante> findById(long id);

    Estudiante save(Estudiante cliente);

    boolean update(Estudiante cliente);

    boolean updatePublicidad(long id, boolean autorizada);

    boolean deleteById(long id);
}
