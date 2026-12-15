package edu.org.academiamusica;

import edu.org.usuario.controller.*;
import edu.org.usuario.service.*;
import edu.org.usuario.repository.JdbcUsuarioRepository;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

// Solo se activan las inscripciones y los componentes de acceso importados.
@SpringBootApplication(scanBasePackages = "edu.org.academiamusica.inscripciones")
@Import({AuthController.class, AuthService.class, JdbcUsuarioRepository.class,
        PasswordHashing.class, SessionActivity.class, SessionSecurityFilter.class})
public class AcademiaMusicaApplication {
    @Bean
    BCryptPasswordEncoder encoder() { return new BCryptPasswordEncoder(); }

    public static void main(String[] args) {
        SpringApplication.run(AcademiaMusicaApplication.class, args);
    }
}
