package cl.duoc.gastos.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import cl.duoc.gastos.data.GastoRepository
import cl.duoc.gastos.data.IndicadorRepository
import cl.duoc.gastos.data.UsuarioRepository
import cl.duoc.gastos.data.remote.RetrofitService

/** Arma cada ViewModel con su repositorio (inyección de dependencias manual). */
class FabricaVM : ViewModelProvider.Factory {

    private val usuarios = UsuarioRepository(RetrofitService.usuariosApi)
    private val gastos = GastoRepository(RetrofitService.gastosApi)
    private val indicadores = IndicadorRepository(RetrofitService.indicadoresApi)

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(AuthViewModel::class.java) -> AuthViewModel(usuarios) as T
        modelClass.isAssignableFrom(GastosViewModel::class.java) -> GastosViewModel(gastos) as T
        modelClass.isAssignableFrom(DolarViewModel::class.java) -> DolarViewModel(indicadores) as T
        else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    }
}
