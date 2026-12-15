package edu.org.academiamusica.pagos.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

/** Representa una venta con su cliente, su responsable y el detalle de platos vendidos. */
public record Pago(
        Long id,
        Long clienteId,
        String nombreEstudiante,
        String usuarioUsername,
        String nombreUsuario,
        OffsetDateTime fechaPago,
        BigDecimal total,
        List<PagoDetalle> detalles
) {
}
