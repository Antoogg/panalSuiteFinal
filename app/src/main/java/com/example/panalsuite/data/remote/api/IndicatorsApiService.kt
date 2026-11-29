package com.example.panalsuite.data.remote.api

import com.example.panalsuite.data.remote.dto.IndicatorsResponse
import retrofit2.http.GET

/** Cliente Retrofit hacia la API EXTERNA (mindicador.cl). No es un servicio propio. */
interface IndicatorsApiService {

    @GET("api")
    suspend fun getIndicators(): IndicatorsResponse
}
