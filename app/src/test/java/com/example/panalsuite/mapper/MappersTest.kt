package com.example.panalsuite.mapper

import com.example.panalsuite.data.local.TicketEntity
import com.example.panalsuite.data.mapper.toEntity
import com.example.panalsuite.data.mapper.toModel
import com.example.panalsuite.data.remote.dto.CommentDto
import com.example.panalsuite.data.remote.dto.UserDto
import com.example.panalsuite.model.UserRole
import com.example.panalsuite.sampleTicketDto
import org.junit.Assert.assertEquals
import org.junit.Test

class MappersTest {

    @Test
    fun ticketDtoMapsAllFieldsToEntity() {
        val dto = sampleTicketDto(id = "TK-7", state = "En Proceso")

        val entity = dto.toEntity()

        assertEquals("TK-7", entity.id)
        assertEquals(dto.workflowType, entity.workflowType)
        assertEquals(dto.category, entity.category)
        assertEquals(dto.priority, entity.priority)
        assertEquals("En Proceso", entity.state)
        assertEquals(dto.creationDate, entity.creationDate)
        assertEquals(dto.updateDate, entity.updateDate)
        assertEquals(dto.location, entity.location)
        assertEquals(dto.applicantRole, entity.applicantRole)
        assertEquals(dto.resolverTeam, entity.resolverTeam)
        assertEquals(dto.responsible, entity.responsible)
        assertEquals(dto.description, entity.description)
        assertEquals(dto.applicantEmail, entity.applicantEmail)
    }

    @Test
    fun ticketEntityMapsAllFieldsToModel() {
        val entity = TicketEntity(
            id = "TK-3",
            workflowType = "Mantenimiento",
            category = "Otros",
            priority = "Baja",
            state = "Resuelto",
            creationDate = "2026-11-01",
            updateDate = "2026-11-02",
            location = "Casa Matriz",
            applicantRole = "APPLICANT",
            resolverTeam = "Soporte TI",
            responsible = "Usuario Resolutor",
            description = "Cambio de ampolleta.",
            applicantEmail = "solicitante@panalsuite.cl"
        )

        val model = entity.toModel()

        assertEquals("TK-3", model.id)
        assertEquals("Mantenimiento", model.workflowType)
        assertEquals("Resuelto", model.state)
        assertEquals("Usuario Resolutor", model.responsible)
        assertEquals("Cambio de ampolleta.", model.description)
        assertEquals("solicitante@panalsuite.cl", model.applicantEmail)
    }

    @Test
    fun commentDtoUsesNumericIdAsTextForRoom() {
        val dto = CommentDto(42, "TK-1", "Ana", "Revisado", "2026-11-20 10:00:00")

        val entity = dto.toEntity()

        assertEquals("42", entity.id)
        assertEquals("TK-1", entity.ticketId)
        assertEquals("Ana", entity.author)
        assertEquals("Revisado", entity.text)
        assertEquals("2026-11-20 10:00:00", entity.date)
    }

    @Test
    fun userDtoMapsRoleNameToEnum() {
        val user = UserDto("USR-004", "Usuario Gerencia", "gerencia@panalsuite.cl", "MANAGEMENT").toModel()

        assertEquals("USR-004", user.id)
        assertEquals("Usuario Gerencia", user.name)
        assertEquals("gerencia@panalsuite.cl", user.email)
        assertEquals(UserRole.MANAGEMENT, user.role)
    }
}
