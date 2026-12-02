package cl.duoc.gastos.data

// ---- Modelos que viajan entre la app y los microservicios (JSON <-> data class) ----

data class Gasto(
    val id: Long = 0,            // 0 = aún no existe en el servidor
    val titulo: String,
    val monto: Double,
    val categoria: String,
    val fecha: Long,
    val fotoUri: String? = null, // la foto queda en el teléfono; el servidor guarda la referencia
    val lat: Double? = null,
    val lng: Double? = null,
    val usuarioEmail: String
)

data class RegistroRequest(val nombre: String, val email: String, val clave: String)
data class LoginRequest(val email: String, val clave: String)
data class UsuarioDto(val email: String, val nombre: String)
data class PingDto(val estado: String)

// Respuesta de la API EXTERNA https://mindicador.cl/api/dolar
data class SerieItem(val fecha: String, val valor: Double)
data class DolarResponse(
    val codigo: String? = null,
    val nombre: String? = null,
    val serie: List<SerieItem> = emptyList()
)
