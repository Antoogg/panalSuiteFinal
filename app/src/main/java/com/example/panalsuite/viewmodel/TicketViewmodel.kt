package com.example.panalsuite.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.panalsuite.data.local.CommentEntity
import com.example.panalsuite.data.remote.dto.CreateTicketRequest
import com.example.panalsuite.model.User
import com.example.panalsuite.model.UserRole
import com.example.panalsuite.notification.TicketNotifier
import com.example.panalsuite.repository.TicketRepository
import com.example.panalsuite.repository.UserRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

/**
 * ViewModel de tickets. Ya no recibe Context ni crea sus dependencias:
 * se las entrega el AppViewModelFactory (inyeccion de dependencias manual).
 * Asi se puede probar con mocks, sin base de datos ni red.
 */
class TicketViewModel(
    private val repository: TicketRepository,
    private val userRepository: UserRepository,
    private val notifier: TicketNotifier
) : ViewModel() {

    private val _uiState = MutableStateFlow<TicketUiState>(TicketUiState.Loading)
    val uiState: StateFlow<TicketUiState> = _uiState.asStateFlow()

    private val _currentUser = MutableStateFlow(EMPTY_USER)
    val currentUser: StateFlow<User> = _currentUser.asStateFlow()

    /** Mensaje de error de sincronizacion (null = todo bien). */
    private val _syncMessage = MutableStateFlow<String?>(null)
    val syncMessage: StateFlow<String?> = _syncMessage.asStateFlow()

    /** Nombres de los resolutores para el desplegable "Asignar responsable". */
    private val _resolvers = MutableStateFlow(DEFAULT_RESOLVERS)
    val resolvers: StateFlow<List<String>> = _resolvers.asStateFlow()

    private var refreshJob: Job? = null

    init {
        // La UI siempre muestra lo que hay en Room (copia local del servidor)
        viewModelScope.launch {
            repository.observeTickets().collect { tickets ->
                _uiState.value = TicketUiState.Success(tickets)
            }
        }
    }

    // ---------- Sesion y permisos por rol ----------

    fun setCurrentUser(user: User) {
        _currentUser.value = user
    }

    fun logout() {
        refreshJob?.cancel()
        val token = userRepository.takeSession()
        if (!token.isNullOrBlank()) viewModelScope.launch {
            try { userRepository.revokeSession(token) } catch (e: CancellationException) { throw e } catch (_: Exception) { }
        }
        _currentUser.value = EMPTY_USER
    }

    fun canCreateTicket(): Boolean = _currentUser.value.email.isNotBlank() && when (_currentUser.value.role) {
        UserRole.APPLICANT, UserRole.SUPERVISOR, UserRole.ADMINISTRATOR -> true
        UserRole.RESOLVER, UserRole.MANAGEMENT -> false
    }

    fun canChangeStatus(): Boolean = _currentUser.value.email.isNotBlank() && when (_currentUser.value.role) {
        UserRole.RESOLVER, UserRole.SUPERVISOR, UserRole.ADMINISTRATOR -> true
        UserRole.APPLICANT, UserRole.MANAGEMENT -> false
    }

    fun canAddEvidence(): Boolean = canChangeStatus()

    fun canAssignResponsible(): Boolean = _currentUser.value.email.isNotBlank() && when (_currentUser.value.role) {
        UserRole.SUPERVISOR, UserRole.ADMINISTRATOR -> true
        UserRole.APPLICANT, UserRole.RESOLVER, UserRole.MANAGEMENT -> false
    }

    fun canDeleteTicket(): Boolean = _currentUser.value.email.isNotBlank() && when (_currentUser.value.role) {
        UserRole.SUPERVISOR, UserRole.ADMINISTRATOR -> true
        UserRole.APPLICANT, UserRole.RESOLVER, UserRole.MANAGEMENT -> false
    }

    // ---------- Lectura ----------

    fun refreshTickets() {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            try {
                repository.refreshTickets()
                _syncMessage.value = null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _syncMessage.value = OFFLINE_MESSAGE
            }
        }
    }

    fun observeComments(ticketId: String): Flow<List<CommentEntity>> =
        repository.observeComments(ticketId)

    fun refreshComments(ticketId: String) {
        viewModelScope.launch {
            try {
                repository.refreshComments(ticketId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _syncMessage.value = OFFLINE_MESSAGE
            }
        }
    }

    fun loadResolvers() {
        viewModelScope.launch {
            try {
                val names = userRepository.getResolvers().map { it.name }
                if (names.isNotEmpty()) {
                    _resolvers.value = names
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Sin conexion: se mantiene la lista por defecto
            }
        }
    }

    // ---------- Crear ----------

    fun createTicket(
        workflowType: String,
        category: String,
        priority: String,
        location: String,
        applicantRole: String,
        resolverTeam: String,
        responsible: String,
        description: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (_currentUser.value.email.isBlank()) {
            onError("Debes iniciar sesión para crear una solicitud.")
            return
        }
        if (!canCreateTicket()) {
            onError("No tienes permisos para crear solicitudes.")
            return
        }

        if (
            workflowType.isBlank() ||
            category.isBlank() ||
            priority.isBlank() ||
            location.isBlank()
        ) {
            onError("Por favor completa todos los campos obligatorios.")
            return
        }

        val trimmedDescription = description.trim()
        if (trimmedDescription.length !in 10..1000 || !trimmedDescription.any { it.isLetter() }) {
            onError("La descripción debe tener entre 10 y 1000 caracteres e incluir letras.")
            return
        }

        val applicantEmail = _currentUser.value.email.trim()
        if (applicantEmail.isBlank()) {
            onError("Debes iniciar sesión para crear una solicitud.")
            return
        }

        val request = CreateTicketRequest(
            workflowType = workflowType,
            category = category,
            priority = priority,
            location = location,
            applicantRole = _currentUser.value.role.name,
            resolverTeam = resolverTeam,
            responsible = responsible,
            description = trimmedDescription,
            applicantEmail = applicantEmail
        )

        viewModelScope.launch {
            try {
                val created = repository.createTicket(request)
                notifier.showNotification(
                    title = "Solicitud Creada",
                    message = "Se ha registrado con éxito la solicitud ${created.id} ($category)."
                )
                onSuccess()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onError(messageFor(e, "Error al guardar la solicitud"))
            }
        }
    }

    // ---------- Actualizar ----------

    fun updateTicketStatus(ticketId: String, newStatus: String) {
        if (!canChangeStatus()) return

        viewModelScope.launch {
            try {
                repository.updateStatus(ticketId, newStatus)
                _syncMessage.value = null
                notifier.showNotification(
                    title = "Estado Actualizado",
                    message = "La solicitud $ticketId cambió su estado a: '$newStatus'."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _syncMessage.value = messageFor(e, "No se pudo actualizar el estado")
            }
        }
    }

    fun assignTicketResponsible(
        ticketId: String,
        responsible: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (!canAssignResponsible()) {
            onError("No tienes permisos para asignar responsables.")
            return
        }

        if (responsible.isBlank()) {
            onError("Debes ingresar un responsable.")
            return
        }

        viewModelScope.launch {
            try {
                repository.assignResponsible(ticketId, responsible.trim())
                onSuccess()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onError(messageFor(e, "No se pudo asignar el responsable."))
            }
        }
    }

    // ---------- Eliminar ----------

    fun deleteTicket(
        ticketId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (!canDeleteTicket()) {
            onError("No tienes permisos para eliminar solicitudes.")
            return
        }

        viewModelScope.launch {
            try {
                repository.deleteTicket(ticketId)
                onSuccess()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onError(messageFor(e, "No se pudo eliminar la solicitud."))
            }
        }
    }

    // ---------- Comentarios ----------

    fun addComment(ticketId: String, text: String) {
        if (text.isBlank()) return
        if (_currentUser.value.email.isBlank() || _currentUser.value.role != UserRole.RESOLVER) return

        viewModelScope.launch {
            try {
                repository.addComment(
                    ticketId = ticketId,
                    author = _currentUser.value.name,
                    text = text.trim()
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _syncMessage.value = messageFor(e, "No se pudo guardar el comentario")
            }
        }
    }

    private fun messageFor(e: Exception, fallback: String): String = when (e) {
        is IOException -> "No se pudo conectar con el servidor."
        is HttpException -> "El servidor respondió con error (${e.code()})."
        else -> e.localizedMessage ?: fallback
    }

    companion object {
        const val OFFLINE_MESSAGE = "Sin conexión con el servidor. Mostrando datos guardados."

        private val DEFAULT_RESOLVERS = listOf("Usuario Resolutor")

        private val EMPTY_USER = User(
            id = "",
            name = "",
            email = "",
            role = UserRole.APPLICANT
        )
    }
}
