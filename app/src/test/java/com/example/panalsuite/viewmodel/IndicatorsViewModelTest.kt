package com.example.panalsuite.viewmodel

import com.example.panalsuite.MainDispatcherRule
import com.example.panalsuite.data.remote.dto.IndicatorDto
import com.example.panalsuite.repository.IndicatorRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class IndicatorsViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repository = mockk<IndicatorRepository>()

    private val dolar = IndicatorDto("dolar", "Dólar observado", "Pesos", "2026-11-20T03:00:00.000Z", 950.5)

    @Test
    fun loadsIndicatorsOnCreation() {
        coEvery { repository.getIndicators() } returns listOf(dolar)

        val viewModel = IndicatorsViewModel(repository)

        assertEquals(IndicatorsUiState.Success(listOf(dolar)), viewModel.uiState.value)
    }

    @Test
    fun emptyListIsAnError() {
        coEvery { repository.getIndicators() } returns emptyList()

        val viewModel = IndicatorsViewModel(repository)

        assertEquals(
            IndicatorsUiState.Error("No hay indicadores disponibles"),
            viewModel.uiState.value
        )
    }

    @Test
    fun failureShowsErrorAndRetryRecovers() {
        coEvery { repository.getIndicators() } throws IOException("sin red")
        val viewModel = IndicatorsViewModel(repository)

        assertEquals(
            IndicatorsUiState.Error("No se pudieron cargar los indicadores"),
            viewModel.uiState.value
        )

        coEvery { repository.getIndicators() } returns listOf(dolar)
        viewModel.load()

        assertTrue(viewModel.uiState.value is IndicatorsUiState.Success)
        coVerify(exactly = 2) { repository.getIndicators() }
    }
}
