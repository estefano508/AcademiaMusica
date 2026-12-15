package edu.org.academiamusica.estudiantes.service;

import edu.org.academiamusica.estudiantes.repository.MarketingRepository;
import edu.org.academiamusica.estudiantes.repository.MarketingRepository.Contacto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/** Coordina las consultas autorizadas de solo lectura. */
@Service
@Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
public class MarketingService {
    private final MarketingRepository repository;

    public MarketingService(MarketingRepository repository) {
        this.repository = repository;
    }

    public Pagina pagina(String nombre, int pagina, int tamano) {
        int offset = (pagina - 1) * tamano;
        return nombre == null
                ? new Pagina(repository.contar(), repository.listar(offset, tamano))
                : new Pagina(repository.contar(nombre), repository.buscar(nombre, offset, tamano));
    }

    public Optional<Contacto> obtener(long id) {
        return repository.obtener(id);
    }

    public long contar() {
        return repository.contar();
    }

    public record Pagina(long total, List<Contacto> contactos) {}
}
