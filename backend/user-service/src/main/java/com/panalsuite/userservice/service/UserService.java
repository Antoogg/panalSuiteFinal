package com.panalsuite.userservice.service;

import com.panalsuite.userservice.dto.LoginRequest;
import com.panalsuite.userservice.dto.UserResponse;
import com.panalsuite.userservice.exception.InvalidCredentialsException;
import com.panalsuite.userservice.model.Role;
import com.panalsuite.userservice.model.UserAccount;
import com.panalsuite.userservice.repository.UserAccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserAccountRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserAccountRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse login(LoginRequest request) {
        UserAccount user = userRepository.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(InvalidCredentialsException::new);

        // Se compara la clave escrita contra el hash guardado
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        return UserResponse.from(user);
    }

    public List<UserResponse> findUsers(String role) {
        List<UserAccount> users;

        if (role == null || role.isBlank()) {
            users = userRepository.findAll();
        } else {
            Role parsedRole;
            try {
                parsedRole = Role.valueOf(role.trim().toUpperCase());
            } catch (IllegalArgumentException ex) {
                throw new IllegalArgumentException(
                        "Rol invalido. Use: APPLICANT, RESOLVER, SUPERVISOR, MANAGEMENT o ADMINISTRATOR");
            }
            users = userRepository.findByRole(parsedRole);
        }

        return users.stream().map(UserResponse::from).toList();
    }
}
