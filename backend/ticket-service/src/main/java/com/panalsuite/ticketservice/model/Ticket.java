package com.panalsuite.ticketservice.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

/**
 * Entidad JPA: cada objeto Ticket es una fila de la tabla "tickets".
 * Los nombres de los campos coinciden con los de la app Android (TicketEntity).
 */
@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @Column(length = 20)
    private String id;

    @Column(nullable = false)
    private String workflowType;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private String priority;

    @Column(nullable = false)
    private String state;

    @Column(nullable = false)
    private LocalDate creationDate;

    @Column(nullable = false)
    private LocalDate updateDate;

    @Column(nullable = false)
    private String location;

    private String applicantRole;

    private String resolverTeam;

    private String responsible;

    @Column(nullable = false, length = 1000)
    private String description;

    private String applicantEmail;

    public Ticket() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getWorkflowType() { return workflowType; }
    public void setWorkflowType(String workflowType) { this.workflowType = workflowType; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public LocalDate getCreationDate() { return creationDate; }
    public void setCreationDate(LocalDate creationDate) { this.creationDate = creationDate; }

    public LocalDate getUpdateDate() { return updateDate; }
    public void setUpdateDate(LocalDate updateDate) { this.updateDate = updateDate; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getApplicantRole() { return applicantRole; }
    public void setApplicantRole(String applicantRole) { this.applicantRole = applicantRole; }

    public String getResolverTeam() { return resolverTeam; }
    public void setResolverTeam(String resolverTeam) { this.resolverTeam = resolverTeam; }

    public String getResponsible() { return responsible; }
    public void setResponsible(String responsible) { this.responsible = responsible; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getApplicantEmail() { return applicantEmail; }
    public void setApplicantEmail(String applicantEmail) { this.applicantEmail = applicantEmail; }
}
