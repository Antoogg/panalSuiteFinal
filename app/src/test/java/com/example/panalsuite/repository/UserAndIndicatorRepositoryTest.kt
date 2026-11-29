package com.example.panalsuite.repository

import com.example.panalsuite.data.remote.api.IndicatorsApiService
import com.example.panalsuite.data.remote.api.UserApiService
import com.example.panalsuite.data.remote.dto.IndicatorDto
import com.example.panalsuite.data.remote.dto.IndicatorsResponse
import com.example.panalsuite.data.remote.dto.LoginRequest
import com.example.panalsuite.data.remote.dto.UserDto
import com.example.panalsuite.httpError
import com.example.panalsuite.model.UserRole
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import retrofit2.HttpException
import java.io.IOException

class UserRepositoryTest {

    private val api = mockk<UserApiService>()
    private val repository = UserRepository(api)

    private val applicantDto = UserDto("USR-001", "Usuario Solicitante", "solicitante@panalsuite.cl", "APPLICANT")

    @Test
    fun loginTrimsEmailAndReturnsUser() = runTest {
        coEvery {
            api.login(LoginRequest("solicitante@panalsuite.cl", "123456"))
        } returns applicantDto

        val user = repository.login("  solicitante@panalsuite.cl ", "123456")

        assertEquals("USR-001", user?.id)
        assertEquals(UserRole.APPLICANT, user?.role)
    }

    @Test
    fun loginReturnsNullWhenServerAnswers401() = runTest {
        coEvery { api.login(any()) } throws httpError(401)

        assertNull(repository.login("solicitante@panalsuite.cl", "incorrecta"))
    }

    @Test
    fun loginPropagatesOtherServerErrors() = runTest {
        coEvery { api.login(any()) } throws httpError(500)
        var thrown: Throwable? = null

        try {
            repository.login("solicitante@panalsuite.cl", "123456")
        } catch (e: HttpException) {
            thrown = e
        }

        assertNotNull(thrown)
        assertEquals(500, (thrown as HttpException).code())
    }

    @Test
    fun loginPropagatesNetworkErrors() = runTest {
        coEvery { api.login(any()) } throws IOException("sin red")
        var thrown: Throwable? = null

        try {
            repository.login("solicitante@panalsuite.cl", "123456")
        } catch (e: IOException) {
            thrown = e
        }

        assertNotNull(thrown)
    }

    @Test
    fun getResolversRequestsResolverRoleAndMapsUsers() = runTest {
        coEvery { api.getUsers("RESOLVER") } returns listOf(
            UserDto("USR-002", "Usuario Resolutor", "resolutor@panalsuite.cl", "RESOLVER")
        )

        val resolvers = repository.getResolvers()

        assertEquals(1, resolvers.size)
        assertEquals("Usuario Resolutor", resolvers[0].name)
        assertEquals(UserRole.RESOLVER, resolvers[0].role)
    }
}

class IndicatorRepositoryTest {

    private val api = mockk<IndicatorsApiService>()
    private val repository = IndicatorRepository(api)

    private fun indicator(code: String, value: Double) =
        IndicatorDto(code, code.uppercase(), "Pesos", "2026-11-20T03:00:00.000Z", value)

    @Test
    fun returnsOnlyIndicatorsPresentInResponse() = runTest {
        coEvery { api.getIndicators() } returns IndicatorsResponse(
            uf = indicator("uf", 39000.0),
            dolar = indicator("dolar", 950.5),
            euro = null,
            utm = indicator("utm", 68000.0)
        )

        val items = repository.getIndicators()

        assertEquals(listOf("uf", "dolar", "utm"), items.map { it.codigo })
    }

    @Test
    fun returnsEmptyListWhenResponseHasNoKnownIndicators() = runTest {
        coEvery { api.getIndicators() } returns IndicatorsResponse(null, null, null, null)

        assertEquals(emptyList<IndicatorDto>(), repository.getIndicators())
    }
}
