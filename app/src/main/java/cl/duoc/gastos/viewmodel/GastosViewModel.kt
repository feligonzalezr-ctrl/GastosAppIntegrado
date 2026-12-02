package cl.duoc.gastos.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.gastos.data.Gasto
import cl.duoc.gastos.data.GastoRepository
import cl.duoc.gastos.util.Validador
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** CRUD de gastos: ahora la persistencia es REMOTA (microservicio gastos-service). */
class GastosViewModel(private val repo: GastoRepository) : ViewModel() {

    private var correo = ""
    private val _gastos = MutableStateFlow<List<Gasto>>(emptyList())
    val gastos: StateFlow<List<Gasto>> = _gastos.asStateFlow()

    var cargando by mutableStateOf(false)
    var error by mutableStateOf<String?>(null)

    // Estado del formulario
    var editandoId by mutableStateOf<Long?>(null)
    var titulo by mutableStateOf("")
    var monto by mutableStateOf("")
    var categoria by mutableStateOf("")
    var fotoUri by mutableStateOf<String?>(null)
    var lat by mutableStateOf<Double?>(null)
    var lng by mutableStateOf<Double?>(null)
    var intentado by mutableStateOf(false)
    private var fechaOriginal: Long? = null

    val categorias = listOf("Comida", "Transporte", "Hogar", "Ocio", "Salud", "Otros")

    val errTitulo get() = if (intentado) Validador.titulo(titulo) else null
    val errMonto get() = if (intentado) Validador.monto(monto) else null
    val errCategoria get() = if (intentado) Validador.categoria(categoria) else null

    fun setUsuario(email: String) {
        correo = email
        _gastos.value = emptyList()
    }

    /** GET /api/gastos?usuarioEmail=... */
    fun cargar() {
        if (correo.isBlank()) return
        viewModelScope.launch {
            cargando = true
            error = null
            try {
                _gastos.value = repo.listar(correo)
            } catch (e: Exception) {
                error = "No se pudo conectar con el servidor (${e.javaClass.simpleName}: ${e.message}). ¿Está encendido gastos-service?"
            }
            cargando = false
        }
    }

    fun nuevo() {
        editandoId = null; titulo = ""; monto = ""; categoria = ""
        fotoUri = null; lat = null; lng = null; intentado = false; fechaOriginal = null; error = null
    }

    fun editar(g: Gasto) {
        editandoId = g.id; titulo = g.titulo; monto = g.monto.toString(); categoria = g.categoria
        fotoUri = g.fotoUri; lat = g.lat; lng = g.lng; intentado = false; fechaOriginal = g.fecha; error = null
    }

    /** POST /api/gastos (nuevo) o PUT /api/gastos/{id} (edición). */
    fun guardar(alExito: () -> Unit) {
        intentado = true
        if (errTitulo != null || errMonto != null || errCategoria != null) return
        val g = Gasto(
            id = editandoId ?: 0L,
            titulo = titulo.trim(),
            monto = monto.replace(',', '.').toDouble(),
            categoria = categoria,
            fecha = fechaOriginal ?: System.currentTimeMillis(),
            fotoUri = fotoUri, lat = lat, lng = lng,
            usuarioEmail = correo
        )
        viewModelScope.launch {
            cargando = true
            error = null
            try {
                val id = editandoId
                if (id == null) repo.crear(g) else repo.actualizar(id, g)
                _gastos.value = repo.listar(correo)
                cargando = false
                alExito()
            } catch (e: Exception) {
                cargando = false
                error = "No se pudo guardar el gasto (${e.javaClass.simpleName}: ${e.message})"
            }
        }
    }

    /** DELETE /api/gastos/{id} */
    fun borrar(g: Gasto) {
        viewModelScope.launch {
            try {
                repo.eliminar(g.id)
                _gastos.value = repo.listar(correo)
            } catch (e: Exception) {
                error = "No se pudo eliminar el gasto."
            }
        }
    }
}
