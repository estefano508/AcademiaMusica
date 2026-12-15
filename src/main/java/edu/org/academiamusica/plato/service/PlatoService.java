package edu.org.plato.service;

import edu.org.plato.dto.PlatoRequest;
import edu.org.plato.mapper.PlatoMapper;
import edu.org.plato.model.Plato;
import edu.org.plato.repository.PlatoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/** Aplica las reglas de negocio para administrar el menú. */
@Service
public class PlatoService {

    private final PlatoRepository repository;

    public PlatoService(PlatoRepository repository) {
        this.repository = repository;
    }

    public List<Plato> listar() {
        return repository.findAll();
    }

    public Plato obtener(long id) {
        return repository.findById(id).orElseThrow(() -> new PlatoNoEncontradoException(id));
    }

    public Plato crear(PlatoRequest request) {
        return repository.save(PlatoMapper.desdeSolicitud(request));
    }

    public Plato actualizar(long id, PlatoRequest request) {
        obtener(id);
        Plato plato = PlatoMapper.desdeSolicitud(request);
        Plato actualizado = new Plato(id, plato.nombre(), plato.categoria(),
                plato.tiempoPreparacionMin(), plato.precio(),
                plato.fechaCreacion(), plato.disponible());
        if (!repository.update(actualizado)) {
            throw new PlatoNoEncontradoException(id);
        }
        return actualizado;
    }

    public void eliminar(long id) {
        if (!repository.deleteById(id)) {
            throw new PlatoNoEncontradoException(id);
        }
    }
}
