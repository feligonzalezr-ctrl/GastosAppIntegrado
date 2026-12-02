package cl.duoc.gastos.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.gastos.data.ResultadoAuth
import cl.duoc.gastos.data.UsuarioRepository
import cl.duoc.gastos.util.Validador
import kotlinx.coroutines.launch

/** Registro e inicio de sesión: ahora se hacen contra el microservicio usuarios-service. */
class AuthViewModel(private val repo: UsuarioRepository) : ViewModel() {

    var nombre by mutableStateOf("")
    var email by mutableStateOf("")
    var clave by mutableStateOf("")
    var intentado by mutableStateOf(false)
    var error by mutableStateOf<String?>(null)
    var usuario by mutableStateOf<String?>(null)
    var cargando by mutableStateOf(false)
    var info by mutableStateOf<String?>(null)

    val errNombre get() = if (intentado) Validador.nombre(nombre) else null
    val errEmail get() = if (intentado) Validador.email(email) else null
    val errClave get() = if (intentado) Validador.clave(clave) else null
    val errClaveLogin get() = if (intentado && clave.isBlank()) "Ingresa tu contraseña" else null

    fun limpiar() {
        nombre = ""; email = ""; clave = ""; intentado = false; error = null
    }

    fun registrar(alExito: () -> Unit) {
        intentado = true
        if (errNombre != null || errEmail != null || errClave != null) return
        viewModelScope.launch {
            cargando = true
            val resultado = repo.registrar(nombre.trim(), email.trim().lowercase(), clave)
            cargando = false
            procesar(resultado, alExito)
        }
    }

    fun login(alExito: () -> Unit) {
        intentado = true
        if (errEmail != null || errClaveLogin != null) return
        viewModelScope.launch {
            cargando = true
            val resultado = repo.login(email.trim().lowercase(), clave)
            cargando = false
            procesar(resultado, alExito)
        }
    }

    private fun procesar(resultado: ResultadoAuth, alExito: () -> Unit) {
        when (resultado) {
            is ResultadoAuth.Exito -> { usuario = resultado.email; limpiar(); alExito() }
            ResultadoAuth.CorreoDuplicado -> error = "Ese correo ya está registrado"
            ResultadoAuth.CredencialesInvalidas -> error = "Correo o contraseña incorrectos"
            is ResultadoAuth.Falla -> error = resultado.mensaje
        }
    }

    /** Botón de diagnóstico de la pantalla de login. */
    fun probarConexion() {
        viewModelScope.launch {
            info = "Probando conexión..."
            info = repo.ping()
        }
    }

    fun cerrarSesion() {
        usuario = null
        limpiar()
    }
}
