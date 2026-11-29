package com.panalsuite.ticketservice.dto;

import jakarta.validation.constraints.NotBlank;

public record AssignResponsibleRequest(
        @NotBlank(message = "El responsable es obligatorio") String responsible
) {
}
