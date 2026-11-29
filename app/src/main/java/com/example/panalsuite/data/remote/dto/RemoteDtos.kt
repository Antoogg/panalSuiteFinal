package com.example.panalsuite.data.remote.dto

import com.google.gson.annotations.SerializedName

// ---------- ticket-service ----------

data class TicketDto(
    val id: String,
    val workflowType: String,
    val category: String,
    val priority: String,
    val state: String,
    val creationDate: String,
    val updateDate: String,
    val location: String,
    val applicantRole: String,
    val resolverTeam: String,
    val responsible: String,
    val description: String,
    val applicantEmail: String
)

data class CreateTicketRequest(
    val workflowType: String,
    val category: String,
    val priority: String,
    val location: String,
    val applicantRole: String,
    val resolverTeam: String,
    val responsible: String,
    val description: String,
    val applicantEmail: String
)

data class UpdateStatusRequest(val state: String)

data class AssignResponsibleRequest(val responsible: String)

data class CommentDto(
    val id: Long,
    val ticketId: String,
    val author: String,
    val text: String,
    val date: String
)

data class CreateCommentRequest(
    val author: String,
    val text: String
)

// ---------- user-service ----------

data class LoginRequest(
    val email: String,
    val password: String
)

data class UserDto(
    val id: String,
    val name: String,
    val email: String,
    val role: String,
    val token: String? = null
)

// ---------- API externa (mindicador.cl) ----------

data class IndicatorDto(
    val codigo: String?,
    val nombre: String?,
    @SerializedName("unidad_medida") val unit: String?,
    val fecha: String?,
    val valor: Double?
)

data class IndicatorsResponse(
    val uf: IndicatorDto?,
    val dolar: IndicatorDto?,
    val euro: IndicatorDto?,
    val utm: IndicatorDto?
)
