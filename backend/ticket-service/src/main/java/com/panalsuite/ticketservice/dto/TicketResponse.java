package com.panalsuite.ticketservice.dto;

import com.panalsuite.ticketservice.model.Ticket;

/**
 * JSON que el servidor devuelve a la app. Las fechas viajan como texto (yyyy-MM-dd),
 * igual que las guarda Room en la app.
 */
public record TicketResponse(
        String id,
        String workflowType,
        String category,
        String priority,
        String state,
        String creationDate,
        String updateDate,
        String location,
        String applicantRole,
        String resolverTeam,
        String responsible,
        String description,
        String applicantEmail
) {

    public static TicketResponse from(Ticket ticket) {
        return new TicketResponse(
                ticket.getId(),
                ticket.getWorkflowType(),
                ticket.getCategory(),
                ticket.getPriority(),
                ticket.getState(),
                ticket.getCreationDate().toString(),
                ticket.getUpdateDate().toString(),
                ticket.getLocation(),
                ticket.getApplicantRole() == null ? "" : ticket.getApplicantRole(),
                ticket.getResolverTeam() == null ? "" : ticket.getResolverTeam(),
                ticket.getResponsible() == null ? "" : ticket.getResponsible(),
                ticket.getDescription(),
                ticket.getApplicantEmail() == null ? "" : ticket.getApplicantEmail()
        );
    }
}
