package edu.org.academiamusica.pagos.repository;

import edu.org.academiamusica.pagos.dto.PagoRequest;
import edu.org.academiamusica.pagos.model.Pago;

import java.util.List;
import java.util.Optional;

public interface PagoRepository {

    List<Pago> findAll();

    Optional<Pago> findById(long id);

    Pago save(PagoRequest request, String usuarioUsername);
}
