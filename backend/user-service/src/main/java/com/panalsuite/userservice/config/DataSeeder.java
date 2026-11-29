package com.panalsuite.userservice.config;

import com.panalsuite.userservice.model.Role;
import com.panalsuite.userservice.model.UserAccount;
import com.panalsuite.userservice.repository.UserAccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Crea los 5 usuarios de la app la primera vez (clave: 123456, guardada como hash BCrypt).
 * Son los mismos que tenia el UserRepository fijo de la app.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final String DEFAULT_PASSWORD = "123456";

    private final UserAccountRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserAccountRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        save("USR-001", "Usuario Solicitante", "solicitante@panalsuite.cl", Role.APPLICANT);
        save("USR-002", "Usuario Resolutor", "resolutor@panalsuite.cl", Role.RESOLVER);
        save("USR-003", "Usuario Supervisor", "supervisor@panalsuite.cl", Role.SUPERVISOR);
        save("USR-004", "Usuario Gerencia", "gerencia@panalsuite.cl", Role.MANAGEMENT);
        save("USR-005", "Usuario Administrador", "admin@panalsuite.cl", Role.ADMINISTRATOR);
    }

    private void save(String id, String name, String email, Role role) {
        userRepository.save(new UserAccount(id, name, email, passwordEncoder.encode(DEFAULT_PASSWORD), role));
    }
}
