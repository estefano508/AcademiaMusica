package edu.org.usuario.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class CedulaEcuatorianaValidator
        implements ConstraintValidator<CedulaEcuatoriana, String> {

    @Override
    public boolean isValid(String cedula, ConstraintValidatorContext context) {
        if (cedula == null || !cedula.matches("\\d{10}")) {
            return false;
        }

        int region = Integer.parseInt(cedula.substring(0, 2));
        int tercerDigito = Character.digit(cedula.charAt(2), 10);
        if (region < 1 || region > 24 || tercerDigito > 5) {
            return false;
        }

        int suma = 0;
        for (int i = 0; i < 9; i++) {
            int digito = Character.digit(cedula.charAt(i), 10);
            if (i % 2 == 0) {
                digito *= 2;
                if (digito > 9) {
                    digito -= 9;
                }
            }
            suma += digito;
        }

        int verificador = (10 - suma % 10) % 10;
        return verificador == Character.digit(cedula.charAt(9), 10);
    }
}
