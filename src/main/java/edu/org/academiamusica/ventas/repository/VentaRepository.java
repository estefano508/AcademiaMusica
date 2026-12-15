package edu.org.ventas.repository;

import edu.org.ventas.dto.VentaRequest;
import edu.org.ventas.model.Venta;

import java.util.List;
import java.util.Optional;

public interface VentaRepository {

    List<Venta> findAll();

    Optional<Venta> findById(long id);

    Venta save(VentaRequest request, String usuarioUsername);
}
