package edu.org.ventas.repository;

import edu.org.plato.service.PlatoNoEncontradoException;
import edu.org.ventas.dto.VentaDetalleRequest;
import edu.org.ventas.dto.VentaRequest;
import edu.org.ventas.model.Venta;
import edu.org.ventas.model.VentaDetalle;
import edu.org.ventas.service.ClienteVentaNoEncontradoException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Persiste ventas y sus detalles dentro de una transacción JDBC. */
@Repository
public class JdbcVentaRepository implements VentaRepository {

    private static final String SELECT_VENTAS = """
            SELECT v.id, v.cliente_id, c.nombre_completo AS nombre_cliente,
                   v.usuario_username, u.nombre_completo AS nombre_usuario, v.fecha_venta, v.total
            FROM ventas v
            JOIN clientes c ON c.id = v.cliente_id
            LEFT JOIN usuarios u ON u.username = v.usuario_username
            """;

    private final JdbcTemplate jdbc;
    private final TransactionTemplate transaction;

    public JdbcVentaRepository(JdbcTemplate jdbc, PlatformTransactionManager transactionManager) {
        this.jdbc = jdbc;
        this.transaction = new TransactionTemplate(transactionManager);
    }

    @Override
    public List<Venta> findAll() {
        try {
            List<VentaHeader> headers = jdbc.query(SELECT_VENTAS + "ORDER BY v.id DESC", headerMapper());
            return headers.stream().map(this::conDetalles).toList();
        } catch (DataAccessException exception) {
            throw new VentaAccesoDatosException("No se pudieron listar las ventas", exception);
        }
    }

    @Override
    public Optional<Venta> findById(long id) {
        try {
            List<VentaHeader> headers = jdbc.query(SELECT_VENTAS + "WHERE v.id = ?", headerMapper(), id);
            return headers.stream().findFirst().map(this::conDetalles);
        } catch (DataAccessException exception) {
            throw new VentaAccesoDatosException("No se pudo consultar la venta " + id, exception);
        }
    }

    @Override
    public Venta save(VentaRequest request, String usuarioUsername) {
        try {
            return transaction.execute(status -> guardarEnTransaccion(request, usuarioUsername));
        } catch (DataAccessException exception) {
            throw new VentaAccesoDatosException("No se pudo guardar la venta", exception);
        }
    }

    private Venta guardarEnTransaccion(VentaRequest request, String usuarioUsername) {
        try {
            jdbc.queryForObject("SELECT id FROM clientes WHERE id = ?", Long.class, request.clienteId());
        } catch (org.springframework.dao.EmptyResultDataAccessException exception) {
            throw new ClienteVentaNoEncontradoException(request.clienteId());
        }

        List<VentaDetalle> detalles = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (VentaDetalleRequest item : request.detalles()) {
            PlatoVenta plato;
            try {
                plato = jdbc.queryForObject("""
                        SELECT id, nombre, precio, disponible
                        FROM platos WHERE id = ?
                        """, (rows, rowNumber) -> new PlatoVenta(
                        rows.getLong("id"), rows.getString("nombre"),
                        rows.getBigDecimal("precio"), rows.getBoolean("disponible")), item.platoId());
            } catch (org.springframework.dao.EmptyResultDataAccessException exception) {
                throw new PlatoNoEncontradoException(item.platoId());
            }
            if (!plato.disponible()) {
                throw new IllegalArgumentException("El plato " + plato.id() + " no está disponible");
            }
            BigDecimal subtotal = plato.precio().multiply(BigDecimal.valueOf(item.cantidad()))
                    .setScale(2, RoundingMode.HALF_UP);
            total = total.add(subtotal);
            detalles.add(new VentaDetalle(plato.id(), plato.nombre(), item.cantidad(), plato.precio(), subtotal));
        }
        total = total.setScale(2, RoundingMode.HALF_UP);

        long ventaId = jdbc.queryForObject("""
                INSERT INTO ventas (cliente_id, usuario_username, total)
                VALUES (?, ?, ?)
                RETURNING id
                """, Long.class, request.clienteId(), usuarioUsername, total);
        for (VentaDetalle detalle : detalles) {
            jdbc.update("""
                    INSERT INTO venta_detalles
                        (venta_id, plato_id, nombre_plato, cantidad, precio_unitario, subtotal)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """, ventaId, detalle.platoId(), detalle.nombrePlato(), detalle.cantidad(),
                    detalle.precioUnitario(), detalle.subtotal());
        }
        return findById(ventaId).orElseThrow(() -> new IllegalStateException("No se recuperó la venta creada"));
    }

    private Venta conDetalles(VentaHeader header) {
        List<VentaDetalle> detalles = jdbc.query("""
                SELECT plato_id, nombre_plato, cantidad, precio_unitario, subtotal
                FROM venta_detalles WHERE venta_id = ? ORDER BY id
                """, (rows, rowNumber) -> new VentaDetalle(
                rows.getLong("plato_id"), rows.getString("nombre_plato"), rows.getInt("cantidad"),
                rows.getBigDecimal("precio_unitario"), rows.getBigDecimal("subtotal")), header.id());
        return new Venta(header.id(), header.clienteId(), header.nombreCliente(),
                header.usuarioUsername(), header.nombreUsuario(),
                header.fechaVenta(), header.total(), List.copyOf(detalles));
    }

    private RowMapper<VentaHeader> headerMapper() {
        return (rows, rowNumber) -> new VentaHeader(
                rows.getLong("id"), rows.getLong("cliente_id"), rows.getString("nombre_cliente"),
                rows.getString("usuario_username"), rows.getString("nombre_usuario"),
                rows.getObject("fecha_venta", OffsetDateTime.class), rows.getBigDecimal("total"));
    }

    private record VentaHeader(
            long id, long clienteId, String nombreCliente, String usuarioUsername,
            String nombreUsuario, OffsetDateTime fechaVenta, BigDecimal total) {
    }

    private record PlatoVenta(long id, String nombre, BigDecimal precio, boolean disponible) {
    }
}
