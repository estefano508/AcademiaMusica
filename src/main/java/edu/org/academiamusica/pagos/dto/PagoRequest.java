package edu.org.academiamusica.pagos.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

/** Contiene la información necesaria para registrar una venta. */
public record PagoRequest(
        @NotNull(message = "El cliente es obligatorio")
        @Positive(message = "El ID del cliente debe ser positivo")
        Long clienteId,
        @NotEmpty(message = "La venta debe incluir al menos un detalle")
        List<@Valid PagoDetalleRequest> detalles
) {
}
