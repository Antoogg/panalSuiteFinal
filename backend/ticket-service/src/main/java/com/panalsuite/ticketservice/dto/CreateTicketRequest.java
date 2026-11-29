package com.panalsuite.ticketservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * JSON que envia la app al crear un ticket (POST /v1/tickets).
 * El id, el estado y las fechas NO vienen de la app: los genera el servidor.
 */
public record CreateTicketRequest(
        @NotBlank(message = "El tipo de solicitud es obligatorio") String workflowType,
        @NotBlank(message = "La categoria es obligatoria") String category,
        @NotBlank(message = "La prioridad es obligatoria") String priority,
        @NotBlank(message = "La ubicacion es obligatoria") String location,
        String applicantRole,
        String resolverTeam,
        String responsible,
        @NotBlank(message = "La descripcion es obligatoria")
        @Size(min = 10, max = 1000, message = "La descripcion debe tener entre 10 y 1000 caracteres")
        String description,
        @NotBlank(message = "El correo del solicitante es obligatorio")
        @Email(message = "El correo del solicitante no es valido")
        String applicantEmail
) {
}
