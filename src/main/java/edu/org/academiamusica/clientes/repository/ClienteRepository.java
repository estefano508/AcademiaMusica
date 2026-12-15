package edu.org.clientes.repository;

import edu.org.clientes.model.Cliente;

import java.util.List;
import java.util.Optional;

public interface ClienteRepository {

    List<Cliente> findAll();

    Optional<Cliente> findById(long id);

    Cliente save(Cliente cliente);

    boolean update(Cliente cliente);

    boolean updatePublicidad(long id, boolean autorizada);

    boolean deleteById(long id);
}
