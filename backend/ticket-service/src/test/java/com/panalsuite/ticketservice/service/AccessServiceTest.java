package com.panalsuite.ticketservice.service;

import com.panalsuite.ticketservice.dto.TicketResponse;
import com.panalsuite.ticketservice.exception.BusinessRuleException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import static org.junit.jupiter.api.Assertions.*;

class AccessServiceTest {
    private final AccessService access = new AccessService("http://localhost:8082");
    private final AccessService.Actor applicant = new AccessService.Actor("USR-001", "Solicitante", "solicitante@panalsuite.cl", "APPLICANT");

    @Test void applicantCannotChangeStatus() {
        var exception = assertThrows(BusinessRuleException.class, () -> access.allow(applicant, "RESOLVER", "SUPERVISOR", "ADMINISTRATOR"));
        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());
    }
    @Test void applicantCanReadOwnTicketButNotAnotherUsersTicket() {
        assertDoesNotThrow(() -> access.view(applicant, ticket(applicant.email())));
        assertThrows(BusinessRuleException.class, () -> access.view(applicant, ticket("otro@panalsuite.cl")));
    }
    @Test void missingTokenIsRejected() {
        var exception = assertThrows(BusinessRuleException.class, () -> access.authenticate(null));
        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatus());
    }
    private TicketResponse ticket(String email) {
        return new TicketResponse("TK-1", "Mesa de Ayuda", "Hardware", "Alta", "Pendiente", "2026-10-10", "2026-10-10", "Sucursal Central", "APPLICANT", "Soporte TI", "Sin asignar", "Descripción", email);
    }
}
