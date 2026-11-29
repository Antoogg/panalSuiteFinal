package com.example.panalsuite.data.mapper

import com.example.panalsuite.data.local.CommentEntity
import com.example.panalsuite.data.local.TicketEntity
import com.example.panalsuite.data.remote.dto.CommentDto
import com.example.panalsuite.data.remote.dto.TicketDto
import com.example.panalsuite.data.remote.dto.UserDto
import com.example.panalsuite.model.Ticket
import com.example.panalsuite.model.User
import com.example.panalsuite.model.UserRole

/** Convierte lo que llega del servidor (DTO) en lo que guarda Room (Entity). */
fun TicketDto.toEntity() = TicketEntity(
    id = id,
    workflowType = workflowType,
    category = category,
    priority = priority,
    state = state,
    creationDate = creationDate,
    updateDate = updateDate,
    location = location,
    applicantRole = applicantRole,
    resolverTeam = resolverTeam,
    responsible = responsible,
    description = description,
    applicantEmail = applicantEmail
)

/** Convierte lo que guarda Room (Entity) en lo que usa la UI (Model). */
fun TicketEntity.toModel() = Ticket(
    id = id,
    workflowType = workflowType,
    category = category,
    priority = priority,
    state = state,
    creationDate = creationDate,
    updateDate = updateDate,
    location = location,
    applicantRole = applicantRole,
    resolverTeam = resolverTeam,
    responsible = responsible,
    description = description,
    applicantEmail = applicantEmail
)

fun CommentDto.toEntity() = CommentEntity(
    id = id.toString(),
    ticketId = ticketId,
    author = author,
    text = text,
    date = date
)

fun UserDto.toModel() = User(
    id = id,
    name = name,
    email = email,
    role = UserRole.valueOf(role)
)
