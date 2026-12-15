package edu.org.ventas.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

/** Representa una venta con su cliente, su responsable y el detalle de platos vendidos. */
public record Venta(
        Long id,
        Long clienteId,
        String nombreCliente,
        String usuarioUsername,
        String nombreUsuario,
        OffsetDateTime fechaVenta,
        BigDecimal total,
        List<VentaDetalle> detalles
) {
}
