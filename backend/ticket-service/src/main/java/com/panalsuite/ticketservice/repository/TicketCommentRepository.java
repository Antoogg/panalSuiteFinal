package com.panalsuite.ticketservice.repository;

import com.panalsuite.ticketservice.model.TicketComment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketCommentRepository extends JpaRepository<TicketComment, Long> {

    // Spring Data arma la consulta SQL a partir del nombre del metodo
    List<TicketComment> findByTicketIdOrderByCreatedAtAsc(String ticketId);

    void deleteByTicketId(String ticketId);
}
