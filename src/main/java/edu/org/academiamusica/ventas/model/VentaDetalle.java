package edu.org.ventas.model;

import java.math.BigDecimal;

public record VentaDetalle(
        Long platoId,
        String nombrePlato,
        Integer cantidad,
        BigDecimal precioUnitario,
        BigDecimal subtotal
) {
}
