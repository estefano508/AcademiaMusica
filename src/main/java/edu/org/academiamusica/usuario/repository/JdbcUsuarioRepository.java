package edu.org.usuario.repository;

import edu.org.usuario.model.Usuario;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Accede a los usuarios persistidos en PostgreSQL mediante JDBC.
 */
@Repository
public class JdbcUsuarioRepository implements UsuarioRepository {

    private static final String FIND_BY_USERNAME =
            "SELECT username, password_hash, nombre_completo, rol, correo, cedula "
                    + "FROM usuarios WHERE username = ?";
    private static final String INSERT =
            "INSERT INTO usuarios "
                    + "(username, password_hash, nombre_completo, rol, correo, cedula) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";

    private final DataSource dataSource;

    public JdbcUsuarioRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Optional<Usuario> findByUsername(String username) {
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps =
                     conexion.prepareStatement(FIND_BY_USERNAME)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new Usuario(
                        rs.getString("username"),
                        rs.getString("password_hash"),
                        rs.getString("nombre_completo"),
                        rs.getString("rol"),
                        rs.getString("correo"),
                        rs.getString("cedula")
                ));
            }
        } catch (SQLException e) {
            throw new UsuarioAccesoDatosException(
                    "No se pudo buscar el usuario " + username, e);
        }
    }

    @Override
    public boolean updatePassword(String username, String previousHash, String newHash) {
        String sql = "UPDATE usuarios SET password_hash = ? WHERE username = ? AND password_hash = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, newHash);
            statement.setString(2, username);
            statement.setString(3, previousHash);
            return statement.executeUpdate() == 1;
        } catch (SQLException exception) {
            throw new UsuarioAccesoDatosException("No se pudo actualizar la contraseña", exception);
        }
    }

    @Override
    public Usuario save(Usuario usuario) {
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(INSERT)) {
            ps.setString(1, usuario.getUsername());
            ps.setString(2, usuario.getPasswordHash());
            ps.setString(3, usuario.getNombreCompleto());
            ps.setString(4, usuario.getRol());
            ps.setString(5, usuario.getCorreo());
            ps.setString(6, usuario.getCedula());
            ps.executeUpdate();
            return usuario;
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new UsuarioDuplicadoException(
                        "El nombre de usuario, correo o cédula ya está registrado", e);
            }
            throw new UsuarioAccesoDatosException(
                    "No se pudo registrar el usuario "
                            + usuario.getUsername(), e);
        }
    }
}
