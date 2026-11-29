package com.panalsuite.ticketservice.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateStatusRequest(
        @NotBlank(message = "El estado es obligatorio") String state
) {
}
