package edu.org.academiamusica.estudiantes.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** Proyecta exclusivamente los datos autorizados para publicidad. */
@Repository
public class MarketingRepository {
    private static final String AUTORIZADOS = " FROM clientes WHERE publicidad_autorizada";
    private static final String BUSQUEDA = " AND strpos(lower(nombre_completo), lower(?)) > 0";
    private static final String COLUMNAS = "SELECT id, nombre_completo, correo";
    private static final RowMapper<Contacto> MAP = (rs, pos) ->
            new Contacto(rs.getLong("id"), rs.getString("nombre_completo"), rs.getString("correo"));
    private final JdbcTemplate jdbc;

    public MarketingRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Contacto> listar(int offset, int limite) {
        return jdbc.query(COLUMNAS + AUTORIZADOS + " ORDER BY id LIMIT ? OFFSET ?", MAP, limite, offset);
    }

    public List<Contacto> buscar(String nombre, int offset, int limite) {
        return jdbc.query(COLUMNAS + AUTORIZADOS + BUSQUEDA + " ORDER BY id LIMIT ? OFFSET ?", MAP, nombre, limite, offset);
    }

    public Optional<Contacto> obtener(long id) {
        return jdbc.query(COLUMNAS + AUTORIZADOS + " AND id = ?", MAP, id).stream().findFirst();
    }

    public long contar() {
        return jdbc.queryForObject("SELECT count(*)" + AUTORIZADOS, Long.class);
    }

    public long contar(String nombre) {
        return jdbc.queryForObject("SELECT count(*)" + AUTORIZADOS + BUSQUEDA, Long.class, nombre);
    }

    public record Contacto(long id, String nombreCompleto, String correo) {}
}
