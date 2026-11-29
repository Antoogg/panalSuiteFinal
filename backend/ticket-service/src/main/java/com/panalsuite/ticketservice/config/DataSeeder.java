package com.panalsuite.ticketservice.config;

import com.panalsuite.ticketservice.model.Ticket;
import com.panalsuite.ticketservice.repository.TicketRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Carga dos tickets de ejemplo la primera vez que se levanta el servicio,
 * para que la app no se vea vacia durante la demo.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final TicketRepository ticketRepository;

    public DataSeeder(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @Override
    public void run(String... args) {
        if (ticketRepository.count() > 0) {
            return;
        }

        ticketRepository.save(buildTicket(
                "TK-1001", "Mesa de Ayuda", "Falla de Impresora", "Alta", "Pendiente",
                "Sucursal Central", "Soporte TI", "Sin asignar",
                "Falla al imprimir documentos a color."));

        ticketRepository.save(buildTicket(
                "TK-1002", "Mesa de Ayuda", "Redes e Internet", "Media", "En Proceso",
                "Sucursal Norte", "Redes e Infraestructura", "Usuario Resolutor",
                "Cortes intermitentes de conexión a Internet."));
    }

    private Ticket buildTicket(String id, String workflowType, String category, String priority,
                               String state, String location, String team, String responsible,
                               String description) {
        Ticket ticket = new Ticket();
        ticket.setId(id);
        ticket.setWorkflowType(workflowType);
        ticket.setCategory(category);
        ticket.setPriority(priority);
        ticket.setState(state);
        ticket.setCreationDate(LocalDate.parse(id.equals("TK-1001") ? "2026-10-10" : "2026-10-11"));
        ticket.setUpdateDate(LocalDate.parse(id.equals("TK-1001") ? "2026-10-10" : "2026-10-12"));
        ticket.setLocation(location);
        ticket.setApplicantRole("APPLICANT");
        ticket.setResolverTeam(team);
        ticket.setResponsible(responsible);
        ticket.setDescription(description);
        ticket.setApplicantEmail("solicitante@panalsuite.cl");
        return ticket;
    }
}
