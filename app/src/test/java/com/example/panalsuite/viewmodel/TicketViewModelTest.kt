package com.example.panalsuite.viewmodel

import com.example.panalsuite.MainDispatcherRule
import com.example.panalsuite.httpError
import com.example.panalsuite.model.User
import com.example.panalsuite.model.UserRole
import com.example.panalsuite.notification.TicketNotifier
import com.example.panalsuite.repository.TicketRepository
import com.example.panalsuite.repository.UserRepository
import com.example.panalsuite.sampleTicket
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.flowOf
import com.example.panalsuite.model.Ticket
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class TicketViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repository = mockk<TicketRepository>(relaxed = true)
    private val userRepository = mockk<UserRepository>(relaxed = true)
    private val notifier = mockk<TicketNotifier>(relaxed = true)

    private fun createViewModel(
        role: UserRole? = null,
        name: String = "Usuario Prueba",
        email: String = "solicitante@panalsuite.cl"
    ): TicketViewModel {
        every { repository.observeTickets() } returns flowOf(emptyList<Ticket>())
        val viewModel = TicketViewModel(repository, userRepository, notifier)
        if (role != null) {
            viewModel.setCurrentUser(User(id = "USR-1", name = name, email = email, role = role))
        }
        return viewModel
    }

    private data class Permissions(
        val create: Boolean,
        val changeStatus: Boolean,
        val assign: Boolean,
        val delete: Boolean
    )

    // ---------- Estado y sesion ----------

    @Test
    fun uiStateShowsTicketsFromRepository() {
        val ticket = sampleTicket()
        every { repository.observeTickets() } returns flowOf(listOf(ticket))

        val viewModel = TicketViewModel(repository, userRepository, notifier)

        val state = viewModel.uiState.value
        assertTrue(state is TicketUiState.Success)
        assertEquals(listOf(ticket), (state as TicketUiState.Success).tickets)
    }

    @Test
    fun logoutClearsCurrentUser() {
        val viewModel = createViewModel(UserRole.ADMINISTRATOR)

        viewModel.logout()

        assertEquals("", viewModel.currentUser.value.email)
        assertEquals(UserRole.APPLICANT, viewModel.currentUser.value.role)
    }

    @Test
    fun noSessionHasNoPermissions() {
        val viewModel = createViewModel()
        assertFalse(viewModel.canCreateTicket())
        assertFalse(viewModel.canChangeStatus())
        assertFalse(viewModel.canAddEvidence())
        assertFalse(viewModel.canAssignResponsible())
        assertFalse(viewModel.canDeleteTicket())
    }

    // ---------- Permisos por rol ----------

    @Test
    fun permissionsDependOnRole() {
        val expected = mapOf(
            UserRole.APPLICANT to Permissions(create = true, changeStatus = false, assign = false, delete = false),
            UserRole.RESOLVER to Permissions(create = false, changeStatus = true, assign = false, delete = false),
            UserRole.SUPERVISOR to Permissions(create = true, changeStatus = true, assign = true, delete = true),
            UserRole.MANAGEMENT to Permissions(create = false, changeStatus = false, assign = false, delete = false),
            UserRole.ADMINISTRATOR to Permissions(create = true, changeStatus = true, assign = true, delete = true)
        )

        for ((role, permissions) in expected) {
            val viewModel = createViewModel(role)

            assertEquals("create $role", permissions.create, viewModel.canCreateTicket())
            assertEquals("changeStatus $role", permissions.changeStatus, viewModel.canChangeStatus())
            assertEquals("evidence $role", permissions.changeStatus, viewModel.canAddEvidence())
            assertEquals("assign $role", permissions.assign, viewModel.canAssignResponsible())
            assertEquals("delete $role", permissions.delete, viewModel.canDeleteTicket())
        }
    }

    // ---------- Crear ----------

    private fun TicketViewModel.createWith(
        category: String = "Hardware",
        description: String = "El computador no enciende.",
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        createTicket(
            workflowType = "Mesa de Ayuda",
            category = category,
            priority = "Alta",
            location = "Sucursal Central",
            applicantRole = "APPLICANT",
            resolverTeam = "Soporte TI",
            responsible = "Sin asignar",
            description = description,
            onSuccess = onSuccess,
            onError = onError
        )
    }

    @Test
    fun createTicketIsDeniedWithoutPermission() {
        val viewModel = createViewModel(UserRole.RESOLVER)
        var error: String? = null

        viewModel.createWith(onSuccess = { fail("No deberia crear") }, onError = { error = it })

        assertEquals("No tienes permisos para crear solicitudes.", error)
        coVerify(exactly = 0) { repository.createTicket(any()) }
    }

    @Test
    fun createTicketRejectsBlankFields() {
        val viewModel = createViewModel(UserRole.APPLICANT)
        var error: String? = null

        viewModel.createWith(category = "", onError = { error = it })

        assertEquals("Por favor completa todos los campos obligatorios.", error)
        coVerify(exactly = 0) { repository.createTicket(any()) }
    }

    @Test
    fun createTicketRejectsDescriptionsOutsideTheAllowedRange() {
        val viewModel = createViewModel(UserRole.APPLICANT)
        val errors = mutableListOf<String>()

        listOf("Muy corta", "a".repeat(1001), "1234567890").forEach { description ->
            viewModel.createWith(description = description, onError = { errors.add(it) })
        }

        assertEquals(
            List(3) { "La descripción debe tener entre 10 y 1000 caracteres e incluir letras." },
            errors
        )
        coVerify(exactly = 0) { repository.createTicket(any()) }
    }

    @Test
    fun createTicketRequiresLoggedUserEmail() {
        val viewModel = createViewModel(UserRole.APPLICANT, email = "")
        var error: String? = null

        viewModel.createWith(onError = { error = it })

        assertEquals("Debes iniciar sesión para crear una solicitud.", error)
        coVerify(exactly = 0) { repository.createTicket(any()) }
    }

    @Test
    fun createTicketSendsRequestAndNotifies() {
        val viewModel = createViewModel(UserRole.APPLICANT, email = "  solicitante@panalsuite.cl ")
        coEvery { repository.createTicket(any()) } returns sampleTicket(id = "TK-ABC123")
        var success = false

        viewModel.createWith(onSuccess = { success = true }, onError = { fail("No deberia fallar") })

        assertTrue(success)
        coVerify(exactly = 1) {
            repository.createTicket(
                match {
                    it.applicantEmail == "solicitante@panalsuite.cl" &&
                            it.category == "Hardware" &&
                            it.priority == "Alta"
                }
            )
        }
        verify(exactly = 1) {
            notifier.showNotification(eq("Solicitud Creada"), match { it.contains("TK-ABC123") })
        }
    }

    @Test
    fun createTicketReportsConnectionError() {
        val viewModel = createViewModel(UserRole.APPLICANT)
        coEvery { repository.createTicket(any()) } throws IOException("sin red")
        var error: String? = null

        viewModel.createWith(onError = { error = it })

        assertEquals("No se pudo conectar con el servidor.", error)
        verify(exactly = 0) { notifier.showNotification(any(), any()) }
    }

    @Test
    fun createTicketReportsServerError() {
        val viewModel = createViewModel(UserRole.APPLICANT)
        coEvery { repository.createTicket(any()) } throws httpError(500)
        var error: String? = null

        viewModel.createWith(onError = { error = it })

        assertEquals("El servidor respondió con error (500).", error)
    }

    // ---------- Actualizar estado ----------

    @Test
    fun updateStatusCallsRepositoryAndNotifies() {
        val viewModel = createViewModel(UserRole.RESOLVER)

        viewModel.updateTicketStatus("TK-1", "En Proceso")

        coVerify(exactly = 1) { repository.updateStatus("TK-1", "En Proceso") }
        verify(exactly = 1) {
            notifier.showNotification(eq("Estado Actualizado"), match { it.contains("En Proceso") })
        }
        assertNull(viewModel.syncMessage.value)
    }

    @Test
    fun updateStatusIsIgnoredWithoutPermission() {
        val viewModel = createViewModel(UserRole.APPLICANT)

        viewModel.updateTicketStatus("TK-1", "En Proceso")

        coVerify(exactly = 0) { repository.updateStatus(any(), any()) }
    }

    @Test
    fun updateStatusFailureSetsSyncMessage() {
        val viewModel = createViewModel(UserRole.RESOLVER)
        coEvery { repository.updateStatus(any(), any()) } throws IOException()

        viewModel.updateTicketStatus("TK-1", "En Proceso")

        assertEquals("No se pudo conectar con el servidor.", viewModel.syncMessage.value)
        verify(exactly = 0) { notifier.showNotification(any(), any()) }
    }

    // ---------- Asignar responsable ----------

    @Test
    fun assignResponsibleIsDeniedWithoutPermission() {
        val viewModel = createViewModel(UserRole.RESOLVER)
        var error: String? = null

        viewModel.assignTicketResponsible("TK-1", "Usuario Resolutor", { fail("No deberia asignar") }, { error = it })

        assertEquals("No tienes permisos para asignar responsables.", error)
        coVerify(exactly = 0) { repository.assignResponsible(any(), any()) }
    }

    @Test
    fun assignResponsibleRejectsBlankName() {
        val viewModel = createViewModel(UserRole.SUPERVISOR)
        var error: String? = null

        viewModel.assignTicketResponsible("TK-1", "   ", { fail("No deberia asignar") }, { error = it })

        assertEquals("Debes ingresar un responsable.", error)
        coVerify(exactly = 0) { repository.assignResponsible(any(), any()) }
    }

    @Test
    fun assignResponsibleSucceeds() {
        val viewModel = createViewModel(UserRole.SUPERVISOR)
        var success = false

        viewModel.assignTicketResponsible("TK-1", " Usuario Resolutor ", { success = true }, { fail("No deberia fallar") })

        assertTrue(success)
        coVerify(exactly = 1) { repository.assignResponsible("TK-1", "Usuario Resolutor") }
    }

    @Test
    fun assignResponsibleReportsFailure() {
        val viewModel = createViewModel(UserRole.ADMINISTRATOR)
        coEvery { repository.assignResponsible(any(), any()) } throws httpError(404)
        var error: String? = null

        viewModel.assignTicketResponsible("TK-1", "Usuario Resolutor", { fail("No deberia asignar") }, { error = it })

        assertEquals("El servidor respondió con error (404).", error)
    }

    // ---------- Eliminar ----------

    @Test
    fun deleteIsDeniedWithoutPermission() {
        val viewModel = createViewModel(UserRole.RESOLVER)
        var error: String? = null

        viewModel.deleteTicket("TK-1", { fail("No deberia eliminar") }, { error = it })

        assertEquals("No tienes permisos para eliminar solicitudes.", error)
        coVerify(exactly = 0) { repository.deleteTicket(any()) }
    }

    @Test
    fun deleteSucceedsForSupervisor() {
        val viewModel = createViewModel(UserRole.SUPERVISOR)
        coEvery { repository.deleteTicket("TK-1") } just Runs
        var success = false

        viewModel.deleteTicket("TK-1", { success = true }, { fail("No deberia fallar") })

        assertTrue(success)
        coVerify(exactly = 1) { repository.deleteTicket("TK-1") }
    }

    @Test
    fun deleteReportsFailure() {
        val viewModel = createViewModel(UserRole.ADMINISTRATOR)
        coEvery { repository.deleteTicket(any()) } throws IOException()
        var error: String? = null

        viewModel.deleteTicket("TK-1", { fail("No deberia eliminar") }, { error = it })

        assertEquals("No se pudo conectar con el servidor.", error)
    }

    // ---------- Comentarios ----------

    @Test
    fun addCommentUsesCurrentUserNameAndTrimsText() {
        val viewModel = createViewModel(UserRole.RESOLVER, name = "Usuario Resolutor")

        viewModel.addComment("TK-1", "  Revisado  ")

        coVerify(exactly = 1) { repository.addComment("TK-1", "Usuario Resolutor", "Revisado") }
    }

    @Test
    fun addCommentIsIgnoredForNonResolverOrBlankText() {
        val applicant = createViewModel(UserRole.APPLICANT)
        applicant.addComment("TK-1", "Hola")

        val resolver = createViewModel(UserRole.RESOLVER)
        resolver.addComment("TK-1", "   ")

        coVerify(exactly = 0) { repository.addComment(any(), any(), any()) }
    }

    @Test
    fun addCommentFailureSetsSyncMessage() {
        val viewModel = createViewModel(UserRole.RESOLVER)
        coEvery { repository.addComment(any(), any(), any()) } throws IOException()

        viewModel.addComment("TK-1", "Hola")

        assertEquals("No se pudo conectar con el servidor.", viewModel.syncMessage.value)
    }

    // ---------- Sincronizacion ----------

    @Test
    fun refreshTicketsFailureShowsOfflineMessageAndSuccessClearsIt() {
        val viewModel = createViewModel()
        coEvery { repository.refreshTickets() } throws IOException()

        viewModel.refreshTickets()
        assertEquals(TicketViewModel.OFFLINE_MESSAGE, viewModel.syncMessage.value)

        coEvery { repository.refreshTickets() } just Runs
        viewModel.refreshTickets()
        assertNull(viewModel.syncMessage.value)
    }

    @Test
    fun refreshingAgainAndLoggingOutCancelPreviousRequests() {
        val viewModel = createViewModel(UserRole.APPLICANT)
        var cancelledRequests = 0
        coEvery { repository.refreshTickets() } coAnswers {
            try {
                awaitCancellation()
            } finally {
                cancelledRequests++
            }
        }

        viewModel.refreshTickets()
        viewModel.refreshTickets()
        assertEquals(1, cancelledRequests)

        viewModel.logout()
        assertEquals(2, cancelledRequests)
        coVerify(exactly = 2) { repository.refreshTickets() }
    }

    @Test
    fun refreshCommentsFailureShowsOfflineMessage() {
        val viewModel = createViewModel()
        coEvery { repository.refreshComments(any()) } throws IOException()

        viewModel.refreshComments("TK-1")

        assertEquals(TicketViewModel.OFFLINE_MESSAGE, viewModel.syncMessage.value)
    }

    @Test
    fun observeCommentsDelegatesToRepository() {
        val viewModel = createViewModel()
        every { repository.observeComments("TK-1") } returns flowOf(emptyList())

        viewModel.observeComments("TK-1")

        verify(exactly = 1) { repository.observeComments("TK-1") }
    }

    // ---------- Resolutores ----------

    @Test
    fun loadResolversUsesNamesFromServer() {
        val viewModel = createViewModel()
        coEvery { userRepository.getResolvers() } returns listOf(
            User("USR-2", "Ana Resolutora", "ana@panalsuite.cl", UserRole.RESOLVER),
            User("USR-6", "Luis Resolutor", "luis@panalsuite.cl", UserRole.RESOLVER)
        )

        viewModel.loadResolvers()

        assertEquals(listOf("Ana Resolutora", "Luis Resolutor"), viewModel.resolvers.value)
    }

    @Test
    fun loadResolversKeepsDefaultListWhenServerFailsOrIsEmpty() {
        val viewModel = createViewModel()
        val defaultList = listOf("Usuario Resolutor")
        assertEquals(defaultList, viewModel.resolvers.value)

        coEvery { userRepository.getResolvers() } throws IOException()
        viewModel.loadResolvers()
        assertEquals(defaultList, viewModel.resolvers.value)

        coEvery { userRepository.getResolvers() } returns emptyList()
        viewModel.loadResolvers()
        assertFalse(viewModel.resolvers.value.isEmpty())
        assertEquals(defaultList, viewModel.resolvers.value)
    }
}
