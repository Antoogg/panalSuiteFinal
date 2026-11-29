package com.panalsuite.ticketservice.exception;

import org.springframework.http.HttpStatus;

/** Se lanza cuando se rompe una regla de negocio (400 o 409 segun el caso). */
public class BusinessRuleException extends RuntimeException {

    private final HttpStatus status;

    public BusinessRuleException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
