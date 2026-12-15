package edu.org.academiamusica.pagos.service;

import edu.org.academiamusica.pagos.dto.PagoRequest;
import edu.org.academiamusica.pagos.model.Pago;
import edu.org.academiamusica.pagos.repository.PagoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/** Aplica las reglas para consultar y registrar ventas inmutables. */
@Service
public class PagoService {

    private final PagoRepository repository;

    public PagoService(PagoRepository repository) {
        this.repository = repository;
    }

    public List<Pago> listar() {
        return repository.findAll();
    }

    public Pago obtener(long id) {
        return repository.findById(id).orElseThrow(() -> new PagoNoEncontradaException(id));
    }

    public Pago crear(PagoRequest request, String usuarioUsername) {
        return repository.save(request, usuarioUsername);
    }
}
