package com.panalsuite.userservice.exception;

/** Correo o contrasena incorrectos (responde 401). */
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Correo o contrasena incorrectos");
    }
}
