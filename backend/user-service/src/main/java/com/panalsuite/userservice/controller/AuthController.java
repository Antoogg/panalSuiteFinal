package com.panalsuite.userservice.controller;

import com.panalsuite.userservice.dto.LoginRequest;
import com.panalsuite.userservice.dto.UserResponse;
import com.panalsuite.userservice.service.UserService;
import com.panalsuite.userservice.service.SessionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.http.ResponseEntity;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/auth")
@Tag(name = "Auth", description = "Inicio de sesion")
public class AuthController {

    private final UserService userService;
    private final SessionService sessions;

    public AuthController(UserService userService, SessionService sessions) {
        this.userService = userService;
        this.sessions = sessions;
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesion (200 con el usuario, 401 si las credenciales son incorrectas)")
    public UserResponse login(@Valid @RequestBody LoginRequest request) {
        return sessions.create(userService.login(request));
    }
    @GetMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    public UserResponse me(@RequestHeader(value = "Authorization", required = false) String authorization) {
        return sessions.require(authorization);
    }

    @PostMapping("/logout")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> logout(@RequestHeader(value = "Authorization", required = false) String authorization) {
        sessions.revoke(authorization);
        return ResponseEntity.noContent().build();
    }
}
