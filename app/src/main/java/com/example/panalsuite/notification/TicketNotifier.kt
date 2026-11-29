package com.example.panalsuite.notification

import android.content.Context

/**
 * Interfaz para avisar al usuario. El ViewModel depende de esta interfaz (no de Context),
 * asi en las pruebas unitarias se reemplaza por un mock.
 */
interface TicketNotifier {
    fun showNotification(title: String, message: String)
}

/** Implementacion real: reutiliza tu NotificationHelper existente. */
class AndroidTicketNotifier(context: Context) : TicketNotifier {

    private val helper = NotificationHelper(context.applicationContext)

    override fun showNotification(title: String, message: String) {
        // Una notificación denegada no debe convertir un ticket guardado en un error.
        try { helper.sendNotification(title = title, message = message) } catch (_: SecurityException) { }
    }
}
