package edu.org.academiamusica.estudiantes.service;

import edu.org.academiamusica.estudiantes.dto.EstudianteRequest;
import edu.org.academiamusica.estudiantes.mapper.EstudianteMapper;
import edu.org.academiamusica.estudiantes.model.Estudiante;
import edu.org.academiamusica.estudiantes.repository.EstudianteRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/** Aplica las reglas de negocio para administrar clientes. */
@Service
public class EstudianteService {

    private final EstudianteRepository repository;

    public EstudianteService(EstudianteRepository repository) {
        this.repository = repository;
    }

    public List<Estudiante> listar() {
        return repository.findAll();
    }

    public Estudiante obtener(long id) {
        return repository.findById(id).orElseThrow(() -> new EstudianteNoEncontradoException(id));
    }

    public Estudiante crear(EstudianteRequest request) {
        return repository.save(EstudianteMapper.desdeSolicitud(request));
    }

    public Estudiante actualizar(long id, EstudianteRequest request) {
        obtener(id);
        Estudiante datos = EstudianteMapper.desdeSolicitud(request);
        Estudiante actualizado = new Estudiante(id, datos.cedula(), datos.nombreCompleto(),
                datos.correo(), null);
        if (!repository.update(actualizado)) {
            throw new EstudianteNoEncontradoException(id);
        }
        return obtener(id);
    }

    public void eliminar(long id) {
        if (!repository.deleteById(id)) {
            throw new EstudianteNoEncontradoException(id);
        }
    }

    public void actualizarPublicidad(long id, boolean autorizada) {
        if (!repository.updatePublicidad(id, autorizada)) throw new EstudianteNoEncontradoException(id);
    }
}
