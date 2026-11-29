package com.panalsuite.userservice.service;

import com.panalsuite.userservice.dto.UserResponse;
import com.panalsuite.userservice.exception.InvalidCredentialsException;
import org.springframework.stereotype.Service;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SessionService {
    private record Session(UserResponse user, Instant expiresAt) {}
    private final ConcurrentHashMap<String, Session> sessions = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();

    public UserResponse create(UserResponse user) {
        sessions.entrySet().removeIf(entry -> entry.getValue().expiresAt().isBefore(Instant.now()));
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        sessions.put(token, new Session(user, Instant.now().plusSeconds(8 * 60 * 60)));
        return new UserResponse(user.id(), user.name(), user.email(), user.role(), token);
    }

    public UserResponse require(String authorization) {
        String token = extract(authorization);
        Session session = sessions.get(token);
        if (session == null || !session.expiresAt().isAfter(Instant.now())) {
            sessions.remove(token);
            throw new InvalidCredentialsException();
        }
        return session.user();
    }

    public void revoke(String authorization) { sessions.remove(extract(authorization)); }

    private String extract(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) throw new InvalidCredentialsException();
        return authorization.substring(7);
    }
}
