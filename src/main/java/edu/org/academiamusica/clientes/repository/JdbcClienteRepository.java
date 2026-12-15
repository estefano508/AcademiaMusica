package edu.org.clientes.repository;

import edu.org.clientes.model.Cliente;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Implementa el repositorio de clientes con JDBC y PostgreSQL. */
@Repository
public class JdbcClienteRepository implements ClienteRepository {

    private static final String COLUMNS = "id, cedula, nombre_completo, correo, fecha_registro, publicidad_autorizada";

    private final DataSource dataSource;

    public JdbcClienteRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public List<Cliente> findAll() {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT " + COLUMNS + " FROM clientes ORDER BY id");
             ResultSet rows = statement.executeQuery()) {
            List<Cliente> clientes = new ArrayList<>();
            while (rows.next()) {
                clientes.add(mapear(rows));
            }
            return clientes;
        } catch (SQLException exception) {
            throw new ClienteAccesoDatosException("No se pudieron listar los clientes", exception);
        }
    }

    @Override
    public Optional<Cliente> findById(long id) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT " + COLUMNS + " FROM clientes WHERE id = ?")) {
            statement.setLong(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? Optional.of(mapear(rows)) : Optional.empty();
            }
        } catch (SQLException exception) {
            throw new ClienteAccesoDatosException("No se pudo consultar el cliente " + id, exception);
        }
    }

    @Override
    public Cliente save(Cliente cliente) {
        String sql = """
                INSERT INTO clientes (cedula, nombre_completo, correo)
                VALUES (?, ?, ?)
                """;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            enlazar(statement, cliente);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("La base de datos no devolvió el ID del cliente");
                }
                return findByIdWithin(connection, keys.getLong(1)).orElseThrow(
                        () -> new SQLException("No se pudo recuperar el cliente creado"));
            }
        } catch (SQLException exception) {
            if ("23505".equals(exception.getSQLState())) {
                throw new ClienteDuplicadoException("La cédula o el correo ya están registrados");
            }
            throw new ClienteAccesoDatosException("No se pudo guardar el cliente", exception);
        }
    }

    @Override
    public boolean update(Cliente cliente) {
        String sql = """
                UPDATE clientes SET cedula = ?, nombre_completo = ?, correo = ?
                WHERE id = ?
                """;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            enlazar(statement, cliente);
            statement.setLong(4, cliente.id());
            return statement.executeUpdate() == 1;
        } catch (SQLException exception) {
            if ("23505".equals(exception.getSQLState())) {
                throw new ClienteDuplicadoException("La cédula o el correo ya están registrados");
            }
            throw new ClienteAccesoDatosException("No se pudo actualizar el cliente " + cliente.id(), exception);
        }
    }

    @Override
    public boolean updatePublicidad(long id, boolean autorizada) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE clientes SET publicidad_autorizada = ? WHERE id = ?")) {
            statement.setBoolean(1, autorizada);
            statement.setLong(2, id);
            return statement.executeUpdate() == 1;
        } catch (SQLException exception) {
            throw new ClienteAccesoDatosException("No se pudo guardar el consentimiento", exception);
        }
    }

    @Override
    public boolean deleteById(long id) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM clientes WHERE id = ?")) {
            statement.setLong(1, id);
            return statement.executeUpdate() == 1;
        } catch (SQLException exception) {
            if ("23503".equals(exception.getSQLState())) {
                throw new ClienteConVentasException(id);
            }
            throw new ClienteAccesoDatosException("No se pudo eliminar el cliente " + id, exception);
        }
    }

    private void enlazar(PreparedStatement statement, Cliente cliente) throws SQLException {
        statement.setString(1, cliente.cedula());
        statement.setString(2, cliente.nombreCompleto());
        statement.setString(3, cliente.correo());
    }

    private Optional<Cliente> findByIdWithin(Connection connection, long id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT " + COLUMNS + " FROM clientes WHERE id = ?")) {
            statement.setLong(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? Optional.of(mapear(rows)) : Optional.empty();
            }
        }
    }

    private Cliente mapear(ResultSet rows) throws SQLException {
        return new Cliente(rows.getLong("id"), rows.getString("cedula"),
                rows.getString("nombre_completo"), rows.getString("correo"),
                rows.getObject("fecha_registro", OffsetDateTime.class), rows.getBoolean("publicidad_autorizada"));
    }
}
