
package edu.org.usuario.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Configuración del módulo usuario.
 * Aquí se crean y conectan los objetos necesarios
 * para la autenticación y protege las claves con BCrypt.
 */
@Configuration
public class UsuarioServletConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
