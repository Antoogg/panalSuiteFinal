package com.example.panalsuite.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TicketDao {

    @Query("SELECT * FROM tickets ORDER BY creationDate DESC, id DESC")
    fun getAllTickets(): Flow<List<TicketEntity>>

    @Query("SELECT * FROM tickets WHERE id = :ticketId LIMIT 1")
    suspend fun getTicketById(ticketId: String): TicketEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTicket(ticket: TicketEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTickets(tickets: List<TicketEntity>)

    @Query("DELETE FROM tickets WHERE id = :ticketId")
    suspend fun deleteTicket(ticketId: String)

    // Borra los tickets que ya no existen en el servidor (sin vaciar toda la tabla)
    @Query("DELETE FROM tickets WHERE id NOT IN (:keepIds)")
    suspend fun deleteTicketsNotIn(keepIds: List<String>)

    @Query(
        "UPDATE tickets SET state = :newStatus, " +
                "updateDate = :updateDate WHERE id = :ticketId"
    )
    suspend fun updateTicketStatus(
        ticketId: String,
        newStatus: String,
        updateDate: String
    )

    @Query(
        "UPDATE tickets SET responsible = :responsible, " +
                "updateDate = :updateDate WHERE id = :ticketId"
    )
    suspend fun updateTicketResponsible(
        ticketId: String,
        responsible: String,
        updateDate: String
    )
}
