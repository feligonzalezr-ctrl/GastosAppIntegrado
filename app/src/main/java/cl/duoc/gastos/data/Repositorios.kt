package cl.duoc.gastos.data

import cl.duoc.gastos.data.remote.GastosApi
import cl.duoc.gastos.data.remote.IndicadoresApi
import cl.duoc.gastos.data.remote.UsuariosApi
import cl.duoc.gastos.data.remote.ApiConfig
import java.io.IOException
import retrofit2.Response

// Los repositorios aíslan al ViewModel de Retrofit (así se pueden mockear en las pruebas).

/** Resultado de registrar/iniciar sesión, ya traducido del código HTTP. */
sealed interface ResultadoAuth {
    data class Exito(val email: String, val nombre: String) : ResultadoAuth
    object CorreoDuplicado : ResultadoAuth
    object CredencialesInvalidas : ResultadoAuth
    data class Falla(val mensaje: String) : ResultadoAuth
}

class UsuarioRepository(private val api: UsuariosApi) {

    suspend fun registrar(nombre: String, email: String, clave: String): ResultadoAuth =
        llamar { api.registrar(RegistroRequest(nombre, email, clave)) }

    suspend fun login(email: String, clave: String): ResultadoAuth =
        llamar { api.login(LoginRequest(email, clave)) }

    /** Prueba si usuarios-service responde y devuelve un texto legible para mostrar en pantalla. */
    suspend fun ping(): String =
        try {
            api.ping()
            "Servidor de usuarios OK (${ApiConfig.USUARIOS_URL})"
        } catch (e: Exception) {
            "Sin respuesta de ${ApiConfig.USUARIOS_URL} -> ${e.javaClass.simpleName}: ${e.message}"
        }

    private suspend fun llamar(bloque: suspend () -> Response<UsuarioDto>): ResultadoAuth =
        try {
            val r = bloque()
            val cuerpo = r.body()
            when {
                r.isSuccessful && cuerpo != null -> ResultadoAuth.Exito(cuerpo.email, cuerpo.nombre)
                r.code() == 409 -> ResultadoAuth.CorreoDuplicado
                r.code() == 401 -> ResultadoAuth.CredencialesInvalidas
                else -> {
                    val detalle = runCatching { r.errorBody()?.string() }.getOrNull().orEmpty().take(200)
                    ResultadoAuth.Falla(
                        "El servidor respondió con error ${r.code()}" + if (detalle.isBlank()) "" else ": $detalle"
                    )
                }
            }
        } catch (e: IOException) {
            ResultadoAuth.Falla("No se pudo conectar con el servidor (${ApiConfig.USUARIOS_URL}): ${e.message}")
        } catch (e: Exception) {
            ResultadoAuth.Falla("Respuesta inesperada del servidor: ${e.javaClass.simpleName} ${e.message}")
        }
}

class GastoRepository(private val api: GastosApi) {
    suspend fun listar(email: String): List<Gasto> = api.listar(email)
    suspend fun crear(gasto: Gasto): Gasto = api.crear(gasto)
    suspend fun actualizar(id: Long, gasto: Gasto): Gasto = api.actualizar(id, gasto)
    suspend fun eliminar(id: Long) = api.eliminar(id)
}

class IndicadorRepository(private val api: IndicadoresApi) {
    /** mindicador entrega la serie ordenada de la fecha más nueva a la más antigua. */
    suspend fun dolarActual(): Double =
        api.dolar().serie.firstOrNull()?.valor
            ?: throw IllegalStateException("La API externa no entregó valores del dólar")
}
