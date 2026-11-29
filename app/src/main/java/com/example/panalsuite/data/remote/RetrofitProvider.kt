package com.example.panalsuite.data.remote

import com.example.panalsuite.data.remote.api.IndicatorsApiService
import com.example.panalsuite.data.remote.api.TicketApiService
import com.example.panalsuite.data.remote.api.UserApiService
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Tres clientes Retrofit separados:
 *  - ticket-service y user-service: microservicios propios (Spring Boot)
 *  - mindicador.cl: API externa
 *
 * 10.0.2.2 es la direccion con la que el EMULADOR ve el localhost del computador.
 * Si usas un celular fisico, cambia 10.0.2.2 por la IP del computador (ej: 192.168.1.50).
 */
object RetrofitProvider {

    const val TICKET_BASE_URL = "http://10.0.2.2:8081/"
    const val USER_BASE_URL = "http://10.0.2.2:8082/"
    const val INDICATORS_BASE_URL = "https://mindicador.cl/"

    @Volatile var sessionToken: String? = null
        private set

    fun setSession(token: String?) { sessionToken = token }

    private fun build(baseUrl: String, authenticated: Boolean = true): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okhttp3.OkHttpClient.Builder().addInterceptor { chain ->
                val token = if (authenticated) sessionToken else null
                val request = if (token.isNullOrBlank() || chain.request().header("Authorization") != null) chain.request() else
                    chain.request().newBuilder().header("Authorization", "Bearer $token").build()
                chain.proceed(request)
            }.build())
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    val ticketApi: TicketApiService by lazy {
        build(TICKET_BASE_URL).create(TicketApiService::class.java)
    }

    val userApi: UserApiService by lazy {
        build(USER_BASE_URL).create(UserApiService::class.java)
    }

    val indicatorsApi: IndicatorsApiService by lazy {
        build(INDICATORS_BASE_URL, authenticated = false).create(IndicatorsApiService::class.java)
    }
}
