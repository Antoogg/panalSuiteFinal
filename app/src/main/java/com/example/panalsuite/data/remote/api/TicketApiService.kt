package com.example.panalsuite.data.remote.api

import com.example.panalsuite.data.remote.dto.AssignResponsibleRequest
import com.example.panalsuite.data.remote.dto.CommentDto
import com.example.panalsuite.data.remote.dto.CreateCommentRequest
import com.example.panalsuite.data.remote.dto.CreateTicketRequest
import com.example.panalsuite.data.remote.dto.TicketDto
import com.example.panalsuite.data.remote.dto.UpdateStatusRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

/** Cliente Retrofit hacia el microservicio propio ticket-service. */
interface TicketApiService {

    @POST("v1/tickets")
    suspend fun createTicket(@Body request: CreateTicketRequest): TicketDto

    @GET("v1/tickets")
    suspend fun getTickets(): List<TicketDto>

    @GET("v1/tickets/{id}")
    suspend fun getTicket(@Path("id") id: String): TicketDto

    @PATCH("v1/tickets/{id}/status")
    suspend fun updateStatus(
        @Path("id") id: String,
        @Body request: UpdateStatusRequest
    ): TicketDto

    @PATCH("v1/tickets/{id}/responsible")
    suspend fun assignResponsible(
        @Path("id") id: String,
        @Body request: AssignResponsibleRequest
    ): TicketDto

    @DELETE("v1/tickets/{id}")
    suspend fun deleteTicket(@Path("id") id: String): retrofit2.Response<Void>

    @GET("v1/tickets/{id}/comments")
    suspend fun getComments(@Path("id") id: String): List<CommentDto>

    @POST("v1/tickets/{id}/comments")
    suspend fun addComment(
        @Path("id") id: String,
        @Body request: CreateCommentRequest
    ): CommentDto
}
