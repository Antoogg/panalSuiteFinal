package com.example.panalsuite.repository

import com.example.panalsuite.data.local.CommentDao
import com.example.panalsuite.data.local.TicketDao
import com.example.panalsuite.data.local.CommentEntity
import com.example.panalsuite.data.local.TicketEntity
import com.example.panalsuite.data.mapper.toEntity
import com.example.panalsuite.data.remote.api.TicketApiService
import com.example.panalsuite.data.remote.dto.AssignResponsibleRequest
import com.example.panalsuite.data.remote.dto.CommentDto
import com.example.panalsuite.data.remote.dto.CreateCommentRequest
import com.example.panalsuite.data.remote.dto.CreateTicketRequest
import com.example.panalsuite.data.remote.dto.UpdateStatusRequest
import com.example.panalsuite.sampleTicketDto
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import java.io.IOException

class TicketRepositoryTest {

    private val ticketDao = mockk<TicketDao>(relaxed = true)
    private val commentDao = mockk<CommentDao>(relaxed = true)
    private val api = mockk<TicketApiService>()

    private val repository = TicketRepository(ticketDao, commentDao, api)

    private val createRequest = CreateTicketRequest(
        workflowType = "Mesa de Ayuda",
        category = "Hardware",
        priority = "Alta",
        location = "Sucursal Central",
        applicantRole = "APPLICANT",
        resolverTeam = "Soporte TI",
        responsible = "Sin asignar",
        description = "El computador no enciende.",
        applicantEmail = "solicitante@panalsuite.cl"
    )

    // ---------- Lectura desde Room ----------

    @Test
    fun observeTicketsMapsEntitiesToModels() = runTest {
        val entity = sampleTicketDto(id = "TK-9").toEntity()
        every { ticketDao.getAllTickets() } returns kotlinx.coroutines.flow.flowOf(listOf(entity))

        val tickets = repository.observeTickets().first()

        assertEquals(1, tickets.size)
        assertEquals("TK-9", tickets[0].id)
        assertEquals("Hardware", tickets[0].category)
    }

    @Test
    fun observeCommentsReturnsDaoFlow() = runTest {
        val comment = CommentEntity("1", "TK-1", "Ana", "Hola", "2026-11-20 10:00:00")
        every { commentDao.getCommentsByTicket("TK-1") } returns kotlinx.coroutines.flow.flowOf(listOf(comment))

        assertEquals(listOf(comment), repository.observeComments("TK-1").first())
    }

    // ---------- Sincronizacion ----------

    @Test
    fun refreshTicketsSavesServerTicketsThenRemovesMissingOnes() = runTest {
        coEvery { api.getTickets() } returns listOf(sampleTicketDto("TK-1"), sampleTicketDto("TK-2"))

        repository.refreshTickets()

        coVerifyOrder {
            ticketDao.insertTickets(match { it.map { entity -> entity.id } == listOf("TK-1", "TK-2") })
            ticketDao.deleteTicketsNotIn(listOf("TK-1", "TK-2"))
        }
    }

    @Test
    fun refreshTicketsDoesNotTouchRoomWhenServerFails() = runTest {
        coEvery { api.getTickets() } throws IOException("sin red")
        var thrown: Throwable? = null

        try {
            repository.refreshTickets()
        } catch (e: IOException) {
            thrown = e
        }

        assertNotNull(thrown)
        coVerify(exactly = 0) { ticketDao.insertTickets(any()) }
        coVerify(exactly = 0) { ticketDao.deleteTicketsNotIn(any()) }
    }

    @Test
    fun refreshCommentsSavesServerComments() = runTest {
        coEvery { api.getComments("TK-1") } returns listOf(
            CommentDto(7, "TK-1", "Ana", "Revisado", "2026-11-20 10:00:00")
        )

        repository.refreshComments("TK-1")

        coVerify(exactly = 1) {
            commentDao.insertComments(match { it.size == 1 && it[0].id == "7" && it[0].text == "Revisado" })
        }
    }

    // ---------- CRUD: primero el servidor, luego Room ----------

    @Test
    fun createTicketCallsServerThenSavesInRoom() = runTest {
        val created = sampleTicketDto(id = "TK-NEW")
        coEvery { api.createTicket(createRequest) } returns created

        val result = repository.createTicket(createRequest)

        assertEquals("TK-NEW", result.id)
        coVerifyOrder {
            api.createTicket(createRequest)
            ticketDao.insertTicket(created.toEntity())
        }
    }

    @Test
    fun createTicketDoesNotSaveInRoomWhenServerFails() = runTest {
        coEvery { api.createTicket(any()) } throws IOException("sin red")
        var thrown: Throwable? = null

        try {
            repository.createTicket(createRequest)
        } catch (e: IOException) {
            thrown = e
        }

        assertNotNull(thrown)
        coVerify(exactly = 0) { ticketDao.insertTicket(any()) }
    }

    @Test
    fun updateStatusSavesServerResponseInRoom() = runTest {
        val updated = sampleTicketDto(id = "TK-1", state = "En Proceso")
        coEvery { api.updateStatus("TK-1", UpdateStatusRequest("En Proceso")) } returns updated

        repository.updateStatus("TK-1", "En Proceso")

        coVerify(exactly = 1) { ticketDao.insertTicket(match<TicketEntity> { it.state == "En Proceso" }) }
    }

    @Test
    fun assignResponsibleSavesServerResponseInRoom() = runTest {
        val updated = sampleTicketDto(id = "TK-1").copy(responsible = "Usuario Resolutor")
        coEvery {
            api.assignResponsible("TK-1", AssignResponsibleRequest("Usuario Resolutor"))
        } returns updated

        repository.assignResponsible("TK-1", "Usuario Resolutor")

        coVerify(exactly = 1) {
            ticketDao.insertTicket(match<TicketEntity> { it.responsible == "Usuario Resolutor" })
        }
    }

    @Test
    fun deleteTicketCallsServerThenRemovesFromRoom() = runTest {
        coEvery { api.deleteTicket("TK-1") } returns retrofit2.Response.success<Void>(204, null)

        repository.deleteTicket("TK-1")

        coVerifyOrder {
            api.deleteTicket("TK-1")
            ticketDao.deleteTicket("TK-1")
            commentDao.deleteByTicket("TK-1")
        }
    }

    @Test
    fun deleteTicketKeepsRoomWhenServerFails() = runTest {
        coEvery { api.deleteTicket(any()) } throws IOException("sin red")
        var thrown: Throwable? = null

        try {
            repository.deleteTicket("TK-1")
        } catch (e: IOException) {
            thrown = e
        }

        assertNotNull(thrown)
        coVerify(exactly = 0) { ticketDao.deleteTicket(any()) }
    }

    @Test
    fun addCommentSavesServerResponseInRoom() = runTest {
        coEvery {
            api.addComment("TK-1", CreateCommentRequest("Ana", "Hola"))
        } returns CommentDto(7, "TK-1", "Ana", "Hola", "2026-11-20 10:00:00")

        repository.addComment("TK-1", "Ana", "Hola")

        coVerify(exactly = 1) {
            commentDao.insertComment(match<CommentEntity> { it.id == "7" && it.author == "Ana" })
        }
    }
}
