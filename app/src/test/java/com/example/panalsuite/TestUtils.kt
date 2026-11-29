package com.example.panalsuite

import com.example.panalsuite.data.remote.dto.TicketDto
import com.example.panalsuite.model.Ticket
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import okhttp3.ResponseBody
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import retrofit2.HttpException
import retrofit2.Response

/**
 * Reemplaza el hilo principal de Android por uno de prueba.
 * Sin esto, viewModelScope no funciona en pruebas unitarias (JVM).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    private val dispatcher: TestDispatcher = UnconfinedTestDispatcher()
) : TestWatcher() {

    override fun starting(description: Description) {
        Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}

/** Crea un error HTTP como el que lanza Retrofit (por ejemplo 401 o 500). */
fun httpError(code: Int): HttpException =
    HttpException(Response.error<Any>(code, ResponseBody.create(null, "")))

fun sampleTicket(
    id: String = "TK-1",
    state: String = "Pendiente",
    applicantEmail: String = "solicitante@panalsuite.cl"
) = Ticket(
    id = id,
    workflowType = "Mesa de Ayuda",
    category = "Hardware",
    priority = "Alta",
    state = state,
    creationDate = "2026-11-20",
    updateDate = "2026-11-20",
    location = "Sucursal Central",
    applicantRole = "APPLICANT",
    resolverTeam = "Soporte TI",
    responsible = "Sin asignar",
    description = "El computador no enciende.",
    applicantEmail = applicantEmail
)

fun sampleTicketDto(
    id: String = "TK-1",
    state: String = "Pendiente"
) = TicketDto(
    id = id,
    workflowType = "Mesa de Ayuda",
    category = "Hardware",
    priority = "Alta",
    state = state,
    creationDate = "2026-11-20",
    updateDate = "2026-11-20",
    location = "Sucursal Central",
    applicantRole = "APPLICANT",
    resolverTeam = "Soporte TI",
    responsible = "Sin asignar",
    description = "El computador no enciende.",
    applicantEmail = "solicitante@panalsuite.cl"
)
