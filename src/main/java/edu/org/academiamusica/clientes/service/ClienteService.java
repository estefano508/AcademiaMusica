package edu.org.clientes.service;

import edu.org.clientes.dto.ClienteRequest;
import edu.org.clientes.mapper.ClienteMapper;
import edu.org.clientes.model.Cliente;
import edu.org.clientes.repository.ClienteRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/** Aplica las reglas de negocio para administrar clientes. */
@Service
public class ClienteService {

    private final ClienteRepository repository;

    public ClienteService(ClienteRepository repository) {
        this.repository = repository;
    }

    public List<Cliente> listar() {
        return repository.findAll();
    }

    public Cliente obtener(long id) {
        return repository.findById(id).orElseThrow(() -> new ClienteNoEncontradoException(id));
    }

    public Cliente crear(ClienteRequest request) {
        return repository.save(ClienteMapper.desdeSolicitud(request));
    }

    public Cliente actualizar(long id, ClienteRequest request) {
        obtener(id);
        Cliente datos = ClienteMapper.desdeSolicitud(request);
        Cliente actualizado = new Cliente(id, datos.cedula(), datos.nombreCompleto(),
                datos.correo(), null);
        if (!repository.update(actualizado)) {
            throw new ClienteNoEncontradoException(id);
        }
        return obtener(id);
    }

    public void eliminar(long id) {
        if (!repository.deleteById(id)) {
            throw new ClienteNoEncontradoException(id);
        }
    }

    public void actualizarPublicidad(long id, boolean autorizada) {
        if (!repository.updatePublicidad(id, autorizada)) throw new ClienteNoEncontradoException(id);
    }
}
