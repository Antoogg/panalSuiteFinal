package com.example.panalsuite.repository

import com.example.panalsuite.data.remote.api.IndicatorsApiService
import com.example.panalsuite.data.remote.dto.IndicatorDto

/** Consume la API externa. No toca Room ni los microservicios propios. */
class IndicatorRepository(private val api: IndicatorsApiService) {

    suspend fun getIndicators(): List<IndicatorDto> {
        val response = api.getIndicators()
        return listOfNotNull(response.uf, response.dolar, response.euro, response.utm)
    }
}
