package cl.duoc.gastos.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.gastos.data.IndicadorRepository
import kotlinx.coroutines.launch

/** Consume la API EXTERNA (mindicador.cl). Si falla, la app sigue funcionando con sus datos propios. */
class DolarViewModel(private val repo: IndicadorRepository) : ViewModel() {

    var valor by mutableStateOf<Double?>(null)
    var error by mutableStateOf<String?>(null)

    fun cargar() {
        viewModelScope.launch {
            try {
                valor = repo.dolarActual()
                error = null
            } catch (e: Exception) {
                error = "Dólar no disponible"
            }
        }
    }
}
