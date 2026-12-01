package com.una.cletaeats.ViewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.una.cletaeats.model.PedidoLocal
import com.una.cletaeats.repository.PedidoLocalRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PedidoLocalViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PedidoLocalRepository(application)

    private val _pedidosState = MutableStateFlow<UiState<List<PedidoLocal>>>(UiState.Idle)
    val pedidosState: StateFlow<UiState<List<PedidoLocal>>> = _pedidosState.asStateFlow()

    private val _accionState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val accionState: StateFlow<UiState<String>> = _accionState.asStateFlow()

    fun cargarPedidos(idCliente: Int) {
        viewModelScope.launch {
            _pedidosState.value = UiState.Loading
            val pedidos = withContext(Dispatchers.IO) {
                repository.obtenerPedidos(idCliente)
            }
            _pedidosState.value = UiState.Success(pedidos)
        }
    }

    fun buscarPedidos(idCliente: Int, texto: String) {
        viewModelScope.launch {
            _pedidosState.value = UiState.Loading
            val pedidos = withContext(Dispatchers.IO) {
                if (texto.isBlank()) repository.obtenerPedidos(idCliente)
                else repository.buscarPedidos(idCliente, texto)
            }
            _pedidosState.value = UiState.Success(pedidos)
        }
    }

    fun crearPedido(pedido: PedidoLocal, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _accionState.value = UiState.Loading
            val id = withContext(Dispatchers.IO) {
                repository.crearPedido(pedido)
            }
            if (id != -1L) {
                _accionState.value = UiState.Success("Pedido guardado localmente")
                onSuccess()
            } else {
                _accionState.value = UiState.Error("No se pudo guardar el pedido")
            }
        }
    }

    fun actualizarEstado(id: Int, nuevoEstado: String, idCliente: Int) {
        viewModelScope.launch {
            val ok = withContext(Dispatchers.IO) {
                repository.actualizarEstado(id, nuevoEstado)
            }
            if (ok) cargarPedidos(idCliente)
        }
    }

    fun eliminarPedido(id: Int, idCliente: Int) {
        viewModelScope.launch {
            val ok = withContext(Dispatchers.IO) {
                repository.eliminarPedido(id)
            }
            if (ok) cargarPedidos(idCliente)
        }
    }

    fun resetAccionState() {
        _accionState.value = UiState.Idle
    }
}
