package edu.org.ventas.service;

import edu.org.ventas.dto.VentaRequest;
import edu.org.ventas.model.Venta;
import edu.org.ventas.repository.VentaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/** Aplica las reglas para consultar y registrar ventas inmutables. */
@Service
public class VentaService {

    private final VentaRepository repository;

    public VentaService(VentaRepository repository) {
        this.repository = repository;
    }

    public List<Venta> listar() {
        return repository.findAll();
    }

    public Venta obtener(long id) {
        return repository.findById(id).orElseThrow(() -> new VentaNoEncontradaException(id));
    }

    public Venta crear(VentaRequest request, String usuarioUsername) {
        return repository.save(request, usuarioUsername);
    }
}
