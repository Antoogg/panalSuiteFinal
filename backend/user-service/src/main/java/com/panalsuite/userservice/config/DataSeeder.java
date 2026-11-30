package com.panalsuite.userservice.config;

import com.panalsuite.userservice.model.Role;
import com.panalsuite.userservice.model.UserAccount;
import com.panalsuite.userservice.repository.UserAccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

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

        String password = System.getenv("PANAL_DEMO_PASSWORD");
        if (password == null || password.isBlank()) {
            throw new IllegalStateException("Configura PANAL_DEMO_PASSWORD para crear las cuentas de demostración.");
        }
        String passwordHash = passwordEncoder.encode(password);

        save("USR-001", "Usuario Solicitante", "solicitante@panalsuite.cl", Role.APPLICANT, passwordHash);
        save("USR-002", "Usuario Resolutor", "resolutor@panalsuite.cl", Role.RESOLVER, passwordHash);
        save("USR-003", "Usuario Supervisor", "supervisor@panalsuite.cl", Role.SUPERVISOR, passwordHash);
        save("USR-004", "Usuario Gerencia", "gerencia@panalsuite.cl", Role.MANAGEMENT, passwordHash);
        save("USR-005", "Usuario Administrador", "admin@panalsuite.cl", Role.ADMINISTRATOR, passwordHash);
    }

    private void save(String id, String name, String email, Role role, String passwordHash) {
        userRepository.save(new UserAccount(id, name, email, passwordHash, role));
    }
}
