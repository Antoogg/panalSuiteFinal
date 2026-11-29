package com.panalsuite.userservice.controller;

import com.panalsuite.userservice.dto.UserResponse;
import com.panalsuite.userservice.service.UserService;
import com.panalsuite.userservice.service.SessionService;
import org.springframework.web.bind.annotation.RequestHeader;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/v1/users")
@Tag(name = "Users", description = "Consulta de usuarios")
public class UserController {

    private final UserService userService;
    private final SessionService sessions;

    public UserController(UserService userService, SessionService sessions) {
        this.userService = userService;
        this.sessions = sessions;
    }

    @GetMapping
    @Operation(summary = "Listar usuarios, opcionalmente filtrando por rol (ej: ?role=RESOLVER)")
    public List<UserResponse> findUsers(@RequestParam(name = "role", required = false) String role,
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        sessions.require(authorization);
        return userService.findUsers(role);
    }
}
