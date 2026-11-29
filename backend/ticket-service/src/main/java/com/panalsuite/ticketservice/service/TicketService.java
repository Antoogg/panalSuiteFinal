package com.panalsuite.ticketservice.service;

import com.panalsuite.ticketservice.dto.AssignResponsibleRequest;
import com.panalsuite.ticketservice.dto.CommentResponse;
import com.panalsuite.ticketservice.dto.CreateCommentRequest;
import com.panalsuite.ticketservice.dto.CreateTicketRequest;
import com.panalsuite.ticketservice.dto.TicketResponse;
import com.panalsuite.ticketservice.dto.UpdateStatusRequest;
import com.panalsuite.ticketservice.exception.BusinessRuleException;
import com.panalsuite.ticketservice.exception.ResourceNotFoundException;
import com.panalsuite.ticketservice.model.Ticket;
import com.panalsuite.ticketservice.model.TicketComment;
import com.panalsuite.ticketservice.repository.TicketCommentRepository;
import com.panalsuite.ticketservice.repository.TicketRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Capa de servicio: aqui viven las reglas de negocio.
 */
@Service
@Transactional
public class TicketService {

    private static final Set<String> WORKFLOWS = Set.of("Mesa de Ayuda", "Gestión de Gastos", "Mantenimiento", "Solicitud de Recursos");
    private static final Set<String> CATEGORIES = Set.of("Falla de Impresora", "Hardware", "Software", "Redes e Internet", "Accesos y Contraseñas", "Mantenimiento", "Otros");
    private static final Set<String> LOCATIONS = Set.of("Sucursal Ahumada", "Tienda Alameda", "Sucursal Oma", "Sucursal Central", "Sucursal Norte", "Sucursal Sur", "Sucursal Oriente", "Casa Matriz", "Centro de Distribución");
    private static final Set<String> PRIORITIES = Set.of("Baja", "Media", "Alta");

    // Unicas transiciones de estado permitidas
    private static final Map<String, String> NEXT_STATE = Map.of(
            "Pendiente", "En Proceso",
            "En Proceso", "Resuelto"
    );

    private final TicketRepository ticketRepository;
    private final TicketCommentRepository commentRepository;

    public TicketService(TicketRepository ticketRepository, TicketCommentRepository commentRepository) {
        this.ticketRepository = ticketRepository;
        this.commentRepository = commentRepository;
    }

    public TicketResponse create(CreateTicketRequest request) {
        if (!WORKFLOWS.contains(request.workflowType()) || !CATEGORIES.contains(request.category()) || !LOCATIONS.contains(request.location())) {
            throw new BusinessRuleException("Selecciona opciones válidas en todos los campos", HttpStatus.BAD_REQUEST);
        }
        if (request.description().trim().length() < 10 || request.description().codePoints().noneMatch(Character::isLetter)) {
            throw new BusinessRuleException("La descripción debe tener al menos 10 caracteres e incluir letras", HttpStatus.BAD_REQUEST);
        }
        if (!PRIORITIES.contains(request.priority())) {
            throw new BusinessRuleException("Prioridad invalida. Use: Baja, Media o Alta", HttpStatus.BAD_REQUEST);
        }

        LocalDate today = LocalDate.now();

        Ticket ticket = new Ticket();
        ticket.setId(generateId());
        ticket.setWorkflowType(request.workflowType().trim());
        ticket.setCategory(request.category().trim());
        ticket.setPriority(request.priority());
        ticket.setState("Pendiente");
        ticket.setCreationDate(today);
        ticket.setUpdateDate(today);
        ticket.setLocation(request.location().trim());
        ticket.setApplicantRole(request.applicantRole());
        ticket.setResolverTeam(isBlank(request.resolverTeam()) ? "Soporte TI" : request.resolverTeam());
        ticket.setResponsible(isBlank(request.responsible()) ? "Sin asignar" : request.responsible());
        ticket.setDescription(request.description().trim());
        ticket.setApplicantEmail(request.applicantEmail().trim());

        return TicketResponse.from(ticketRepository.save(ticket));
    }

    @Transactional(readOnly = true)
    public List<TicketResponse> findAll(String state, String applicantEmail, String responsible) {
        Sort sort = Sort.by(Sort.Direction.DESC, "creationDate", "id");

        return ticketRepository.findAll(sort).stream()
                .filter(ticket -> matches(state, ticket.getState()))
                .filter(ticket -> matches(applicantEmail, ticket.getApplicantEmail()))
                .filter(ticket -> matches(responsible, ticket.getResponsible()))
                .map(TicketResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public TicketResponse findById(String id) {
        return TicketResponse.from(getTicketOrThrow(id));
    }

    public TicketResponse updateStatus(String id, UpdateStatusRequest request) {
        Ticket ticket = getTicketOrThrow(id);
        String expectedNext = NEXT_STATE.get(ticket.getState());

        if (expectedNext == null) {
            throw new BusinessRuleException(
                    "La solicitud ya esta en estado final: " + ticket.getState(), HttpStatus.CONFLICT);
        }
        if (!expectedNext.equals(request.state())) {
            throw new BusinessRuleException(
                    "Transicion invalida: desde '" + ticket.getState() + "' solo se puede pasar a '" + expectedNext + "'",
                    HttpStatus.CONFLICT);
        }

        ticket.setState(request.state());
        ticket.setUpdateDate(LocalDate.now());
        return TicketResponse.from(ticketRepository.save(ticket));
    }

    public TicketResponse assignResponsible(String id, AssignResponsibleRequest request) {
        Ticket ticket = getTicketOrThrow(id);
        ticket.setResponsible(request.responsible().trim());
        ticket.setUpdateDate(LocalDate.now());
        return TicketResponse.from(ticketRepository.save(ticket));
    }

    public void delete(String id) {
        Ticket ticket = getTicketOrThrow(id);
        commentRepository.deleteByTicketId(id);
        ticketRepository.delete(ticket);
    }

    @Transactional(readOnly = true)
    public List<CommentResponse> getComments(String ticketId) {
        getTicketOrThrow(ticketId);
        return commentRepository.findByTicketIdOrderByCreatedAtAsc(ticketId).stream()
                .map(CommentResponse::from)
                .toList();
    }

    public CommentResponse addComment(String ticketId, CreateCommentRequest request) {
        getTicketOrThrow(ticketId);

        TicketComment comment = new TicketComment();
        comment.setTicketId(ticketId);
        comment.setAuthor(request.author().trim());
        comment.setText(request.text().trim());
        comment.setCreatedAt(LocalDateTime.now());

        return CommentResponse.from(commentRepository.save(comment));
    }

    private Ticket getTicketOrThrow(String id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe la solicitud " + id));
    }

    private String generateId() {
        String id;
        do {
            id = "TK-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        } while (ticketRepository.existsById(id));
        return id;
    }

    // Filtro opcional: si no viene el parametro, no filtra
    private boolean matches(String filter, String value) {
        return filter == null || filter.isBlank() || filter.trim().equalsIgnoreCase(value);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
