package cl.duoc.gastos.data.remote

import cl.duoc.gastos.data.DolarResponse
import cl.duoc.gastos.data.Gasto
import cl.duoc.gastos.data.LoginRequest
import cl.duoc.gastos.data.PingDto
import cl.duoc.gastos.data.RegistroRequest
import cl.duoc.gastos.data.UsuarioDto
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

object ApiConfig {
    // 10.0.2.2 = "localhost" del PC visto desde el emulador de Android.
    // Con celular físico: usa la IP de tu PC en la WiFi, ej: "http://192.168.1.50:8081/"
    const val USUARIOS_URL = "http://10.0.2.2:8081/"
    const val GASTOS_URL = "http://10.0.2.2:8082/"

    // API externa (pública, sin API key)
    const val INDICADORES_URL = "https://mindicador.cl/"
}

// ---- Microservicio propio: usuarios-service (puerto 8081) ----
interface UsuariosApi {
    @GET("api/usuarios/ping")
    suspend fun ping(): PingDto

    @POST("api/usuarios/registro")
    suspend fun registrar(@Body req: RegistroRequest): Response<UsuarioDto>

    @POST("api/usuarios/login")
    suspend fun login(@Body req: LoginRequest): Response<UsuarioDto>
}

// ---- Microservicio propio: gastos-service (puerto 8082) ----
interface GastosApi {
    @GET("api/gastos/ping")
    suspend fun ping(): PingDto

    @GET("api/gastos")
    suspend fun listar(@Query("usuarioEmail") email: String): List<Gasto>

    @POST("api/gastos")
    suspend fun crear(@Body gasto: Gasto): Gasto

    @PUT("api/gastos/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body gasto: Gasto): Gasto

    @DELETE("api/gastos/{id}")
    suspend fun eliminar(@Path("id") id: Long)
}

// ---- API EXTERNA (de un tercero, solo la consumimos) ----
interface IndicadoresApi {
    @GET("api/dolar")
    suspend fun dolar(): DolarResponse
}

/**
 * Único lugar donde se construye Retrofit. Hay 3 clientes con 3 baseUrl distintas:
 * dos microservicios propios (http local) y una API externa (https).
 */
object RetrofitService {

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
            .build()
    }

    private fun <T> crear(baseUrl: String, servicio: Class<T>): T =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(servicio)

    val usuariosApi: UsuariosApi by lazy { crear(ApiConfig.USUARIOS_URL, UsuariosApi::class.java) }
    val gastosApi: GastosApi by lazy { crear(ApiConfig.GASTOS_URL, GastosApi::class.java) }
    val indicadoresApi: IndicadoresApi by lazy { crear(ApiConfig.INDICADORES_URL, IndicadoresApi::class.java) }
}
