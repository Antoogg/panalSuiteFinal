package com.example.panalsuite.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.panalsuite.viewmodel.IndicatorsViewModel
import com.example.panalsuite.viewmodel.LoginViewModel
import com.example.panalsuite.viewmodel.TicketViewModel

/**
 * Le explica a Android como crear cada ViewModel que necesita parametros en su constructor.
 */
class AppViewModelFactory(
    private val container: AppContainer
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(TicketViewModel::class.java) ->
                TicketViewModel(
                    container.ticketRepository,
                    container.userRepository,
                    container.notifier
                ) as T

            modelClass.isAssignableFrom(LoginViewModel::class.java) ->
                LoginViewModel(container.userRepository) as T

            modelClass.isAssignableFrom(IndicatorsViewModel::class.java) ->
                IndicatorsViewModel(container.indicatorRepository) as T

            else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
        }
    }
}
