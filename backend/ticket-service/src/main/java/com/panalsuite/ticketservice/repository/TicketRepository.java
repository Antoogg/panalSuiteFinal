package com.panalsuite.ticketservice.repository;

import com.panalsuite.ticketservice.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA genera automaticamente save, findAll, findById, deleteById, etc.
 */
public interface TicketRepository extends JpaRepository<Ticket, String> {
}
