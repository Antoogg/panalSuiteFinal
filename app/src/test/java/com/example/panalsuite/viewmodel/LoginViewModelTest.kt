package com.example.panalsuite.viewmodel

import com.example.panalsuite.MainDispatcherRule
import com.example.panalsuite.model.User
import com.example.panalsuite.model.UserRole
import com.example.panalsuite.repository.UserRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class LoginViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repository = mockk<UserRepository>()
    private val user = User("USR-001", "Usuario Solicitante", "solicitante@panalsuite.cl", UserRole.APPLICANT)

    @Test
    fun blankFieldsShowErrorWithoutCallingServer() {
        val viewModel = LoginViewModel(repository)

        viewModel.login("", "123456")

        assertEquals("Debe ingresar correo y contraseña", viewModel.errorMessage.value)
        assertNull(viewModel.loggedUser.value)
        coVerify(exactly = 0) { repository.login(any(), any()) }
    }

    @Test
    fun validCredentialsSetLoggedUser() {
        coEvery { repository.login("solicitante@panalsuite.cl", "123456") } returns user
        val viewModel = LoginViewModel(repository)

        viewModel.login("solicitante@panalsuite.cl", "123456")

        assertEquals(user, viewModel.loggedUser.value)
        assertNull(viewModel.errorMessage.value)
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun invalidCredentialsShowError() {
        coEvery { repository.login(any(), any()) } returns null
        val viewModel = LoginViewModel(repository)

        viewModel.login("solicitante@panalsuite.cl", "incorrecta")

        assertEquals("Correo o contraseña incorrectos", viewModel.errorMessage.value)
        assertNull(viewModel.loggedUser.value)
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun networkFailureShowsConnectionMessage() {
        coEvery { repository.login(any(), any()) } throws IOException("sin red")
        val viewModel = LoginViewModel(repository)

        viewModel.login("solicitante@panalsuite.cl", "123456")

        assertEquals("No se pudo conectar con el servidor", viewModel.errorMessage.value)
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun unexpectedFailureShowsGenericMessage() {
        coEvery { repository.login(any(), any()) } throws IllegalStateException("fallo")
        val viewModel = LoginViewModel(repository)

        viewModel.login("solicitante@panalsuite.cl", "123456")

        assertEquals("Ocurrió un error al iniciar sesión", viewModel.errorMessage.value)
        assertFalse(viewModel.isLoading.value)
    }
}
