package com.example.panalsuite.data.remote.api

import com.example.panalsuite.data.remote.dto.LoginRequest
import com.example.panalsuite.data.remote.dto.UserDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

/** Cliente Retrofit hacia el microservicio propio user-service. */
interface UserApiService {

    @POST("v1/auth/login")
    suspend fun login(@Body request: LoginRequest): UserDto

    @POST("v1/auth/logout")
    suspend fun logout(@Header("Authorization") authorization: String): retrofit2.Response<Void>

    @GET("v1/users")
    suspend fun getUsers(@Query("role") role: String? = null): List<UserDto>
}
