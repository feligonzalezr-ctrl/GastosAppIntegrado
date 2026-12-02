package cl.duoc.gastos

import cl.duoc.gastos.data.DolarResponse
import cl.duoc.gastos.data.Gasto
import cl.duoc.gastos.data.GastoRepository
import cl.duoc.gastos.data.IndicadorRepository
import cl.duoc.gastos.data.LoginRequest
import cl.duoc.gastos.data.PingDto
import cl.duoc.gastos.data.RegistroRequest
import cl.duoc.gastos.data.ResultadoAuth
import cl.duoc.gastos.data.SerieItem
import cl.duoc.gastos.data.UsuarioDto
import cl.duoc.gastos.data.UsuarioRepository
import cl.duoc.gastos.data.remote.GastosApi
import cl.duoc.gastos.data.remote.IndicadoresApi
import cl.duoc.gastos.data.remote.UsuariosApi
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

private fun errorHttp(codigo: Int): Response<UsuarioDto> =
    Response.error(codigo, "".toResponseBody("application/json".toMediaType()))

class UsuarioRepositoryTest {
    private val api = mockk<UsuariosApi>()
    private val repo = UsuarioRepository(api)

    @Test
    fun `registrar exitoso devuelve Exito`() = runTest {
        coEvery { api.registrar(RegistroRequest("Felipe", "f@duoc.cl", "clave123")) } returns
            Response.success(201, UsuarioDto("f@duoc.cl", "Felipe"))
        assertEquals(ResultadoAuth.Exito("f@duoc.cl", "Felipe"), repo.registrar("Felipe", "f@duoc.cl", "clave123"))
    }

    @Test
    fun `registrar con correo repetido (409) devuelve CorreoDuplicado`() = runTest {
        coEvery { api.registrar(any()) } returns errorHttp(409)
        assertEquals(ResultadoAuth.CorreoDuplicado, repo.registrar("Felipe", "f@duoc.cl", "clave123"))
    }

    @Test
    fun `login correcto devuelve Exito`() = runTest {
        coEvery { api.login(LoginRequest("f@duoc.cl", "clave123")) } returns
            Response.success(UsuarioDto("f@duoc.cl", "Felipe"))
        assertEquals(ResultadoAuth.Exito("f@duoc.cl", "Felipe"), repo.login("f@duoc.cl", "clave123"))
    }

    @Test
    fun `login con 401 devuelve CredencialesInvalidas`() = runTest {
        coEvery { api.login(any()) } returns errorHttp(401)
        assertEquals(ResultadoAuth.CredencialesInvalidas, repo.login("f@duoc.cl", "mala"))
    }

    @Test
    fun `otro codigo de error devuelve Falla con el codigo`() = runTest {
        coEvery { api.login(any()) } returns errorHttp(500)
        assertEquals(ResultadoAuth.Falla("El servidor respondió con error 500"), repo.login("f@duoc.cl", "x"))
    }

    @Test
    fun `ping correcto indica que el servidor responde`() = runTest {
        coEvery { api.ping() } returns PingDto("ok")
        assertTrue(repo.ping().startsWith("Servidor de usuarios OK"))
    }

    @Test
    fun `ping sin servidor explica el problema`() = runTest {
        coEvery { api.ping() } throws IOException("Failed to connect")
        assertTrue(repo.ping().startsWith("Sin respuesta de"))
    }

    @Test
    fun `sin red devuelve Falla`() = runTest {
        coEvery { api.login(any()) } throws IOException("sin red")
        val r = repo.login("f@duoc.cl", "x")
        assertTrue(r is ResultadoAuth.Falla && r.mensaje.startsWith("No se pudo conectar con el servidor"))
    }
}

class GastoRepositoryTest {
    private val api = mockk<GastosApi>()
    private val repo = GastoRepository(api)
    private val gasto = Gasto(1, "Almuerzo", 5000.0, "Comida", 1700000000000, usuarioEmail = "f@duoc.cl")

    @Test
    fun `listar pide los gastos del usuario`() = runTest {
        coEvery { api.listar("f@duoc.cl") } returns listOf(gasto)
        assertEquals(listOf(gasto), repo.listar("f@duoc.cl"))
        coVerify(exactly = 1) { api.listar("f@duoc.cl") }
    }

    @Test
    fun `crear envia el gasto`() = runTest {
        coEvery { api.crear(gasto) } returns gasto
        assertEquals(gasto, repo.crear(gasto))
    }

    @Test
    fun `actualizar usa el id`() = runTest {
        coEvery { api.actualizar(1, gasto) } returns gasto
        repo.actualizar(1, gasto)
        coVerify { api.actualizar(1, gasto) }
    }

    @Test
    fun `eliminar llama a la api`() = runTest {
        coEvery { api.eliminar(1) } just Runs
        repo.eliminar(1)
        coVerify { api.eliminar(1) }
    }
}

class IndicadorRepositoryTest {
    private val api = mockk<IndicadoresApi>()
    private val repo = IndicadorRepository(api)

    @Test
    fun `dolarActual toma el primer valor de la serie`() = runTest {
        coEvery { api.dolar() } returns DolarResponse(
            serie = listOf(SerieItem("2026-11-30", 950.5), SerieItem("2026-11-29", 940.0))
        )
        assertEquals(950.5, repo.dolarActual(), 0.0001)
    }

    @Test(expected = IllegalStateException::class)
    fun `dolarActual falla si la serie viene vacia`() = runTest {
        coEvery { api.dolar() } returns DolarResponse(serie = emptyList())
        repo.dolarActual()
    }
}
