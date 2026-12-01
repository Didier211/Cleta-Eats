package com.una.cletaeats.ViewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.una.cletaeats.model.PedidoClienteResponse
import com.una.cletaeats.model.PedidoLocal
import com.una.cletaeats.network.RetrofitClient
import com.una.cletaeats.repository.PedidoLocalRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MisPedidosViewModel(application: Application) : AndroidViewModel(application) {

    private val localRepository = PedidoLocalRepository(application)

    // Estado para pedidos remotos (API)
    private val _pedidosState = MutableStateFlow<UiState<List<PedidoClienteResponse>>>(UiState.Idle)
    val pedidosState: StateFlow<UiState<List<PedidoClienteResponse>>> = _pedidosState.asStateFlow()

    // Estado para pedidos locales (SQLite)
    private val _pedidosLocalState = MutableStateFlow<UiState<List<PedidoLocal>>>(UiState.Idle)
    val pedidosLocalState: StateFlow<UiState<List<PedidoLocal>>> = _pedidosLocalState.asStateFlow()

    // Pedido seleccionado para la factura (solo modo REMOTE)
    var pedidoSeleccionado: PedidoClienteResponse? = null

    /** Carga pedidos desde la API (modo REMOTE) */
    fun cargarMisPedidos(idCliente: Int) {
        viewModelScope.launch {
            _pedidosState.value = UiState.Loading
            try {
                val response = RetrofitClient.instance.getMisPedidos(idCliente)
                if (response.isSuccessful && response.body() != null) {
                    _pedidosState.value = UiState.Success(response.body()!!)
                } else {
                    _pedidosState.value = UiState.Error("Error al cargar los pedidos")
                }
            } catch (e: Exception) {
                _pedidosState.value = UiState.Error("Error de conexión: ${e.message}")
            }
        }
    }

    /** Carga pedidos desde SQLite (modo LOCAL) */
    fun cargarDesdeLocal(idCliente: Int) {
        viewModelScope.launch {
            _pedidosLocalState.value = UiState.Loading
            val pedidos = withContext(Dispatchers.IO) {
                localRepository.obtenerPedidos(idCliente)
            }
            _pedidosLocalState.value = UiState.Success(pedidos)
        }
    }

    /** Busca pedidos locales por texto */
    fun buscarDesdeLocal(idCliente: Int, texto: String) {
        viewModelScope.launch {
            _pedidosLocalState.value = UiState.Loading
            val pedidos = withContext(Dispatchers.IO) {
                if (texto.isBlank()) localRepository.obtenerPedidos(idCliente)
                else localRepository.buscarPedidos(idCliente, texto)
            }
            _pedidosLocalState.value = UiState.Success(pedidos)
        }
    }
}
