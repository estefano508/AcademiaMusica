package edu.org.plato.repository;

import edu.org.plato.model.Plato;

import java.util.List;
import java.util.Optional;

/** Define las operaciones de persistencia del menú. */
public interface PlatoRepository {
    List<Plato> findAll();

    Optional<Plato> findById(long id);

    Plato save(Plato plato);

    boolean update(Plato plato);

    boolean deleteById(long id);
}
