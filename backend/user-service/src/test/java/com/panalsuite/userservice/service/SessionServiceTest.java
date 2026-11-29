package com.panalsuite.userservice.service;

import com.panalsuite.userservice.dto.UserResponse;
import com.panalsuite.userservice.exception.InvalidCredentialsException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SessionServiceTest {
    @Test void validTokenIdentifiesUserAndLogoutRevokesIt() {
        var sessions = new SessionService();
        var user = new UserResponse("USR-001", "Usuario Solicitante", "solicitante@panalsuite.cl", "APPLICANT", null);
        var logged = sessions.create(user);
        assertNotNull(logged.token());
        assertEquals(user, sessions.require("Bearer " + logged.token()));
        sessions.revoke("Bearer " + logged.token());
        assertThrows(InvalidCredentialsException.class, () -> sessions.require("Bearer " + logged.token()));
    }
    @Test void missingAndUnknownTokensAreRejected() {
        var sessions = new SessionService();
        assertThrows(InvalidCredentialsException.class, () -> sessions.require(null));
        assertThrows(InvalidCredentialsException.class, () -> sessions.require("Bearer invalid"));
    }
}
