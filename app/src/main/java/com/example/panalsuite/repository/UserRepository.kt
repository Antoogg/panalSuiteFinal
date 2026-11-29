package com.example.panalsuite.repository

import com.example.panalsuite.data.mapper.toModel
import com.example.panalsuite.data.remote.RetrofitProvider
import com.example.panalsuite.data.remote.api.UserApiService
import com.example.panalsuite.data.remote.dto.LoginRequest
import com.example.panalsuite.model.User
import retrofit2.HttpException

class UserRepository(private val api: UserApiService) {

    fun clearSession() { RetrofitProvider.setSession(null) }

    fun takeSession(): String? = RetrofitProvider.sessionToken.also { clearSession() }

    suspend fun revokeSession(token: String) {
        val response = api.logout("Bearer $token")
        if (!response.isSuccessful) throw HttpException(response)
    }


    /**
     * Devuelve el usuario si las credenciales son correctas, o null si el servidor
     * responde 401. Cualquier otro error (sin red, 500) se propaga.
     */
    suspend fun login(email: String, password: String): User? {
        clearSession()
        return try {
            api.login(LoginRequest(email.trim(), password)).let { dto ->
                RetrofitProvider.setSession(dto.token)
                dto.toModel()
            }
        } catch (e: HttpException) {
            if (e.code() == 401) null else throw e
        }
    }

    suspend fun getResolvers(): List<User> =
        api.getUsers("RESOLVER").map { it.toModel() }
}
