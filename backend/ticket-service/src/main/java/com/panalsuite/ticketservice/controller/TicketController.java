package com.panalsuite.ticketservice.controller;

import com.panalsuite.ticketservice.dto.AssignResponsibleRequest;
import com.panalsuite.ticketservice.dto.CommentResponse;
import com.panalsuite.ticketservice.dto.CreateCommentRequest;
import com.panalsuite.ticketservice.dto.CreateTicketRequest;
import com.panalsuite.ticketservice.dto.TicketResponse;
import com.panalsuite.ticketservice.dto.UpdateStatusRequest;
import com.panalsuite.ticketservice.service.TicketService;
import com.panalsuite.ticketservice.service.AccessService;
import org.springframework.web.bind.annotation.RequestHeader;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Capa Controller: recibe las peticiones HTTP de la app y delega en el Service.
 */
@RestController
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/v1/tickets")
@Tag(name = "Tickets", description = "CRUD de solicitudes y sus comentarios")
public class TicketController {

    private final TicketService ticketService;
    private final AccessService access;

    public TicketController(TicketService ticketService, AccessService access) {
        this.ticketService = ticketService;
        this.access = access;
    }

    @PostMapping
    @Operation(summary = "Crear una solicitud")
    public ResponseEntity<TicketResponse> create(@Valid @RequestBody CreateTicketRequest request, @RequestHeader(value = "Authorization", required = false) String authorization) {
        var actor = access.authenticate(authorization);
        access.allow(actor, "APPLICANT", "SUPERVISOR", "ADMINISTRATOR");
        request = new CreateTicketRequest(request.workflowType(), request.category(), request.priority(), request.location(), actor.role(), "Soporte TI", "Sin asignar", request.description(), actor.email());
        return ResponseEntity.status(HttpStatus.CREATED).body(ticketService.create(request));
    }

    @GetMapping
    @Operation(summary = "Listar solicitudes (filtros opcionales)")
    public List<TicketResponse> findAll(
            @RequestParam(name = "state", required = false) String state,
            @RequestParam(name = "applicantEmail", required = false) String applicantEmail,
            @RequestParam(name = "responsible", required = false) String responsible, @RequestHeader(value = "Authorization", required = false) String authorization) {
        var actor = access.authenticate(authorization);
        if ("APPLICANT".equals(actor.role())) applicantEmail = actor.email();
        return ticketService.findAll(state, applicantEmail, responsible);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener el detalle de una solicitud")
    public TicketResponse findById(@PathVariable("id") String id, @RequestHeader(value = "Authorization", required = false) String authorization) {
        var actor = access.authenticate(authorization);
        var ticket = ticketService.findById(id);
        access.view(actor, ticket);
        return ticket;
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Cambiar el estado (Pendiente -> En Proceso -> Resuelto)")
    public TicketResponse updateStatus(@PathVariable("id") String id,
                                       @Valid @RequestBody UpdateStatusRequest request, @RequestHeader(value = "Authorization", required = false) String authorization) {
        access.allow(access.authenticate(authorization), "RESOLVER", "SUPERVISOR", "ADMINISTRATOR");
        return ticketService.updateStatus(id, request);
    }

    @PatchMapping("/{id}/responsible")
    @Operation(summary = "Asignar responsable")
    public TicketResponse assignResponsible(@PathVariable("id") String id,
                                            @Valid @RequestBody AssignResponsibleRequest request, @RequestHeader(value = "Authorization", required = false) String authorization) {
        access.allow(access.authenticate(authorization), "SUPERVISOR", "ADMINISTRATOR");
        return ticketService.assignResponsible(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una solicitud y sus comentarios")
    public ResponseEntity<Void> delete(@PathVariable("id") String id, @RequestHeader(value = "Authorization", required = false) String authorization) {
        access.allow(access.authenticate(authorization), "SUPERVISOR", "ADMINISTRATOR");
        ticketService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/comments")
    @Operation(summary = "Listar comentarios de una solicitud")
    public List<CommentResponse> getComments(@PathVariable("id") String id, @RequestHeader(value = "Authorization", required = false) String authorization) {
        access.view(access.authenticate(authorization), ticketService.findById(id));
        return ticketService.getComments(id);
    }

    @PostMapping("/{id}/comments")
    @Operation(summary = "Agregar un comentario")
    public ResponseEntity<CommentResponse> addComment(@PathVariable("id") String id,
                                                      @Valid @RequestBody CreateCommentRequest request, @RequestHeader(value = "Authorization", required = false) String authorization) {
        var actor = access.authenticate(authorization);
        access.allow(actor, "RESOLVER");
        request = new CreateCommentRequest(actor.name(), request.text());
        return ResponseEntity.status(HttpStatus.CREATED).body(ticketService.addComment(id, request));
    }
}
