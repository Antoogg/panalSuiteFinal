package com.panalsuite.userservice.dto;

import com.panalsuite.userservice.model.UserAccount;

/** Nunca incluye la contrasena ni su hash. */
public record UserResponse(String id, String name, String email, String role, String token) {

    public static UserResponse from(UserAccount user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole().name(), null);
    }
}
