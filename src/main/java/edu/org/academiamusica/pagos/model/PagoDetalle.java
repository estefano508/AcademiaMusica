package edu.org.academiamusica.pagos.model;

import java.math.BigDecimal;

public record PagoDetalle(
        Long platoId,
        String nombreCurso,
        Integer cantidad,
        BigDecimal precioUnitario,
        BigDecimal subtotal
) {
}
