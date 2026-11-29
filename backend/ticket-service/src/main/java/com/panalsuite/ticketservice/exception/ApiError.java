package com.panalsuite.ticketservice.exception;

/** Formato uniforme de los errores que recibe la app. */
public record ApiError(int status, String error, String message, String timestamp) {
}
