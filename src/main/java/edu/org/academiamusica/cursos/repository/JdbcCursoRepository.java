package edu.org.academiamusica.cursos.repository;

import edu.org.academiamusica.cursos.model.Curso;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Implementa el repositorio de platos con JDBC y PostgreSQL. */
@Repository
public class JdbcCursoRepository implements CursoRepository {

    private static final String COLUMNS =
            "id, nombre, categoria, tiempo_preparacion_min, precio, fecha_creacion, disponible";

    private final DataSource dataSource;

    public JdbcCursoRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public List<Curso> findAll() {
        String sql = "SELECT " + COLUMNS + " FROM platos ORDER BY id";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            List<Curso> platos = new ArrayList<>();
            while (rows.next()) {
                platos.add(mapear(rows));
            }
            return platos;
        } catch (SQLException exception) {
            throw new AccesoDatosException("No se pudieron listar los platos", exception);
        }
    }

    @Override
    public Optional<Curso> findById(long id) {
        String sql = "SELECT " + COLUMNS + " FROM platos WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? Optional.of(mapear(rows)) : Optional.empty();
            }
        } catch (SQLException exception) {
            throw new AccesoDatosException("No se pudo consultar el plato " + id, exception);
        }
    }

    @Override
    public Curso save(Curso plato) {
        String sql = """
                INSERT INTO platos
                    (nombre, categoria, tiempo_preparacion_min, precio, fecha_creacion, disponible)
                VALUES (?, ?, ?, ?, ?, ?)
                RETURNING id
                """;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            enlazar(statement, plato);
            try (ResultSet rows = statement.executeQuery()) {
                rows.next();
                return new Curso(rows.getLong("id"), plato.nombre(), plato.categoria(),
                        plato.tiempoPreparacionMin(), plato.precio(),
                        plato.fechaCreacion(), plato.disponible());
            }
        } catch (SQLException exception) {
            throw new AccesoDatosException("No se pudo guardar el plato", exception);
        }
    }

    @Override
    public boolean update(Curso plato) {
        String sql = """
                UPDATE platos
                SET nombre = ?, categoria = ?, tiempo_preparacion_min = ?,
                    precio = ?, fecha_creacion = ?, disponible = ?
                WHERE id = ?
                """;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            enlazar(statement, plato);
            statement.setLong(7, plato.id());
            return statement.executeUpdate() == 1;
        } catch (SQLException exception) {
            throw new AccesoDatosException("No se pudo actualizar el plato " + plato.id(), exception);
        }
    }

    @Override
    public boolean deleteById(long id) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM platos WHERE id = ?")) {
            statement.setLong(1, id);
            return statement.executeUpdate() == 1;
        } catch (SQLException exception) {
            throw new AccesoDatosException("No se pudo eliminar el plato " + id, exception);
        }
    }

    private void enlazar(PreparedStatement statement, Curso plato) throws SQLException {
        statement.setString(1, plato.nombre());
        statement.setString(2, plato.categoria());
        statement.setInt(3, plato.tiempoPreparacionMin());
        statement.setBigDecimal(4, plato.precio());
        statement.setObject(5, plato.fechaCreacion());
        statement.setBoolean(6, plato.disponible());
    }

    private Curso mapear(ResultSet rows) throws SQLException {
        return new Curso(
                rows.getLong("id"),
                rows.getString("nombre"),
                rows.getString("categoria"),
                rows.getInt("tiempo_preparacion_min"),
                rows.getBigDecimal("precio"),
                rows.getDate("fecha_creacion").toLocalDate(),
                rows.getBoolean("disponible")
        );
    }
}
