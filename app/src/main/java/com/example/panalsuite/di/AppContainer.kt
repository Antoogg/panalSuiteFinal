package com.example.panalsuite.di

import android.content.Context
import com.example.panalsuite.data.local.DatabaseProvider
import com.example.panalsuite.data.remote.RetrofitProvider
import com.example.panalsuite.notification.AndroidTicketNotifier
import com.example.panalsuite.notification.TicketNotifier
import com.example.panalsuite.repository.IndicatorRepository
import com.example.panalsuite.repository.TicketRepository
import com.example.panalsuite.repository.UserRepository

/**
 * Contenedor de dependencias: aqui se "arma" todo una sola vez
 * (Room + Retrofit + Repositories) para entregarselo a los ViewModels.
 */
class AppContainer(context: Context) {

    private val database = DatabaseProvider.getDatabase(context)

    val ticketRepository = TicketRepository(
        ticketDao = database.ticketDao(),
        commentDao = database.commentDao(),
        api = RetrofitProvider.ticketApi
    )

    val userRepository = UserRepository(RetrofitProvider.userApi)

    val indicatorRepository = IndicatorRepository(RetrofitProvider.indicatorsApi)

    val notifier: TicketNotifier = AndroidTicketNotifier(context)
}
