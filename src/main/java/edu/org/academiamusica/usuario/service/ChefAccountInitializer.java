package edu.org.usuario.service;

import edu.org.usuario.model.Usuario;
import edu.org.usuario.repository.UsuarioRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Crea la cuenta inicial del chef si aún no existe. */
@Component
public class ChefAccountInitializer implements ApplicationRunner {

    private final UsuarioRepository repository;
    private final PasswordHashing hashing;
    private final String initialPassword;

    public ChefAccountInitializer(UsuarioRepository repository, PasswordHashing hashing,
                                  @Value("${restaurante.chef.initial-password}") String initialPassword) {
        this.repository = repository;
        this.hashing = hashing;
        this.initialPassword = initialPassword;
    }

    @Override
    public void run(ApplicationArguments arguments) {
        if (repository.findByUsername("chef").isEmpty()) {
            if (initialPassword.length() < 8) {
                throw new IllegalStateException("Configura la contraseña inicial del chef (mínimo 8 caracteres)");
            }
            repository.save(new Usuario("chef", hashing.encode(initialPassword),
                    "Chef principal", "CHEF", "chef@restaurante.local", null));
        }
    }
}
