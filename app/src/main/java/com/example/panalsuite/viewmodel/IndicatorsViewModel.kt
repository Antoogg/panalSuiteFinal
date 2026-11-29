package com.example.panalsuite.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.panalsuite.data.remote.dto.IndicatorDto
import com.example.panalsuite.repository.IndicatorRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface IndicatorsUiState {
    data object Loading : IndicatorsUiState
    data class Success(val items: List<IndicatorDto>) : IndicatorsUiState
    data class Error(val message: String) : IndicatorsUiState
}

/** Estado de la tarjeta de indicadores (API externa). Es independiente de TicketViewModel. */
class IndicatorsViewModel(
    private val repository: IndicatorRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<IndicatorsUiState>(IndicatorsUiState.Loading)
    val uiState: StateFlow<IndicatorsUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = IndicatorsUiState.Loading
            try {
                val items = repository.getIndicators()
                _uiState.value = if (items.isEmpty()) {
                    IndicatorsUiState.Error("No hay indicadores disponibles")
                } else {
                    IndicatorsUiState.Success(items)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = IndicatorsUiState.Error("No se pudieron cargar los indicadores")
            }
        }
    }
}
