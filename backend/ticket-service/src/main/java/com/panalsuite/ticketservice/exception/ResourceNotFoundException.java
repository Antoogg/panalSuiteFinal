package com.panalsuite.ticketservice.exception;

/** Se lanza cuando un ticket no existe (responde 404). */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
