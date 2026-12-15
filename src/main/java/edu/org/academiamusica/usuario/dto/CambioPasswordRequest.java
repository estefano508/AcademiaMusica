package edu.org.usuario.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Recibe la clave actual y la nueva del usuario de la sesión. */
public record CambioPasswordRequest(
        @NotBlank @Size(max = 255) String actual,
        @NotBlank @Size(min = 8, max = 255) String nueva) {
}
