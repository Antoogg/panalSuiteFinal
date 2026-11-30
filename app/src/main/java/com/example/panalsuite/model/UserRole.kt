package com.example.panalsuite.model

enum class UserRole(
    val displayName: String,
    val canCreateTicket: Boolean = false,
    val canChangeStatus: Boolean = false,
    val canAddEvidence: Boolean = false
) {
    APPLICANT(
        displayName = "Solicitante",
        canCreateTicket = true
    ),
    RESOLVER(
        displayName = "Resolutor",
        canChangeStatus = true,
        canAddEvidence = true
    ),
    SUPERVISOR(
        displayName = "Supervisor",
        canCreateTicket = true,
        canChangeStatus = true,
        canAddEvidence = true
    ),
    MANAGEMENT(displayName = "Gerencia"),
    ADMINISTRATOR(
        displayName = "Administrador",
        canCreateTicket = true,
        canChangeStatus = true,
        canAddEvidence = true
    )
}