package com.example.panalsuite.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.panalsuite.model.User
import com.example.panalsuite.repository.UserRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

class LoginViewModel(
    private val repository: UserRepository
) : ViewModel() {

    private val _loggedUser = MutableStateFlow<User?>(null)
    val loggedUser: StateFlow<User?> = _loggedUser.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _errorMessage.value = "Debe ingresar correo y contraseña"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            try {
                val user = repository.login(email, password)

                if (user != null) {
                    _loggedUser.value = user
                    _errorMessage.value = null
                } else {
                    _errorMessage.value = "Correo o contraseña incorrectos"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                _errorMessage.value = "No se pudo conectar con el servidor"
            } catch (e: Exception) {
                _errorMessage.value = "Ocurrió un error al iniciar sesión"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
