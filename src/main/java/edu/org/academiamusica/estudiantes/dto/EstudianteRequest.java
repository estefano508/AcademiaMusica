package edu.org.academiamusica.estudiantes.dto;

import edu.org.usuario.validation.CedulaEcuatoriana;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Valida los datos que pueden recibirse para crear o actualizar un cliente. */
public record EstudianteRequest(
        @NotBlank(message = "La cédula es obligatoria")
        @CedulaEcuatoriana String cedula,
        @NotBlank(message = "El nombre completo es obligatorio")
        @Size(max = 120, message = "El nombre completo no puede superar 120 caracteres")
        String nombreCompleto,
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato válido")
        @Size(max = 120, message = "El correo no puede superar 120 caracteres")
        String correo
) {
}
