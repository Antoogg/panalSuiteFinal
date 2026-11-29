package com.example.panalsuite.repository

import com.example.panalsuite.data.local.CommentDao
import com.example.panalsuite.data.local.TicketDao
import com.example.panalsuite.data.local.CommentEntity
import com.example.panalsuite.data.mapper.toEntity
import com.example.panalsuite.data.mapper.toModel
import com.example.panalsuite.data.remote.api.TicketApiService
import com.example.panalsuite.data.remote.dto.AssignResponsibleRequest
import com.example.panalsuite.data.remote.dto.CreateCommentRequest
import com.example.panalsuite.data.remote.dto.CreateTicketRequest
import com.example.panalsuite.data.remote.dto.UpdateStatusRequest
import com.example.panalsuite.model.Ticket
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Fuente unica de datos de tickets.
 *  - La verdad esta en el microservicio (ticket-service).
 *  - Room es una copia local: la UI siempre lee de Room y asi la app muestra
 *    los ultimos datos guardados aunque no haya conexion.
 *  - Room solo se modifica DESPUES de que el servidor responde bien.
 */
class TicketRepository(
    private val ticketDao: TicketDao,
    private val commentDao: CommentDao,
    private val api: TicketApiService
) {

    // ---------- Lectura (desde Room) ----------

    fun observeTickets(): Flow<List<Ticket>> =
        ticketDao.getAllTickets().map { entities -> entities.map { it.toModel() } }

    fun observeComments(ticketId: String): Flow<List<CommentEntity>> =
        commentDao.getCommentsByTicket(ticketId)

    // ---------- Sincronizacion (servidor -> Room) ----------

    suspend fun refreshTickets() {
        val remoteTickets = api.getTickets()
        // Primero se guardan/actualizan los del servidor y luego se borran los que ya no
        // existen: asi la lista en pantalla nunca queda vacia por un instante.
        ticketDao.insertTickets(remoteTickets.map { it.toEntity() })
        ticketDao.deleteTicketsNotIn(remoteTickets.map { it.id })
    }

    suspend fun refreshComments(ticketId: String) {
        val remoteComments = api.getComments(ticketId)
        commentDao.insertComments(remoteComments.map { it.toEntity() })
    }

    // ---------- Escritura (CRUD: servidor primero, luego Room) ----------

    suspend fun createTicket(request: CreateTicketRequest): Ticket {
        val created = api.createTicket(request)
        ticketDao.insertTicket(created.toEntity())
        return created.toEntity().toModel()
    }

    suspend fun updateStatus(ticketId: String, newStatus: String) {
        val updated = api.updateStatus(ticketId, UpdateStatusRequest(newStatus))
        ticketDao.insertTicket(updated.toEntity())
    }

    suspend fun assignResponsible(ticketId: String, responsible: String) {
        val updated = api.assignResponsible(ticketId, AssignResponsibleRequest(responsible))
        ticketDao.insertTicket(updated.toEntity())
    }

    suspend fun deleteTicket(ticketId: String) {
        val response = api.deleteTicket(ticketId)
        if (!response.isSuccessful) throw retrofit2.HttpException(response)
        ticketDao.deleteTicket(ticketId)
        commentDao.deleteByTicket(ticketId)
    }

    suspend fun addComment(ticketId: String, author: String, text: String) {
        val created = api.addComment(ticketId, CreateCommentRequest(author, text))
        commentDao.insertComment(created.toEntity())
    }
}
