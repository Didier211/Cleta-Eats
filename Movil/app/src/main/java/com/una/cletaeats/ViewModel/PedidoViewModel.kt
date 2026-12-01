package com.una.cletaeats.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.una.cletaeats.model.EstadoRepartidorResponse
import com.una.cletaeats.model.PedidoAsignadoResponse
import com.una.cletaeats.repository.PedidoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import com.una.cletaeats.network.RetrofitClient
import kotlinx.coroutines.flow.asStateFlow

class PedidoViewModel : ViewModel() {
    private val repository = PedidoRepository()

    // ==========================================
    // ESTADOS
    // ==========================================

    private val _pedidoState = MutableStateFlow<UiState<PedidoAsignadoResponse>>(UiState.Idle)
    val pedidoState: StateFlow<UiState<PedidoAsignadoResponse>> = _pedidoState

    private val _accionState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val accionState: StateFlow<UiState<String>> = _accionState

    // NUEVO: estado para marcar entregados
    private val _entregaState = MutableStateFlow<UiState<String>>(UiState.Idle)

    val entregaState: StateFlow<UiState<String>> = _entregaState

    private val _estadoRepartidor = MutableStateFlow<UiState<EstadoRepartidorResponse>>(UiState.Idle)
    val estadoRepartidor: StateFlow<UiState<EstadoRepartidorResponse>> = _estadoRepartidor.asStateFlow()



    // ==========================================
    // CARGAR PEDIDO ASIGNADO
    // GET /api/pedido/asignado/{idRepartidor}
    // ==========================================

    fun cargarPedidoAsignado(idRepartidor: Int) {
        viewModelScope.launch {
            _pedidoState.value = UiState.Loading
            try {
                val response = repository.obtenerPedidoAsignado(idRepartidor)
                if (response.isSuccessful && response.body() != null) {
                    _pedidoState.value = UiState.Success(response.body()!!)
                } else {
                    val errorBody = response.errorBody()?.string()
                    _pedidoState.value = UiState.Error(parseError(errorBody))
                }
            } catch (e: Exception) {
                _pedidoState.value = UiState.Error("Error de conexión: ${e.message}")
            }
        }
    }

    // ==========================================
    // ACEPTAR PEDIDO
    // PUT /api/pedido/aceptar/{idPedido}
    // ==========================================

    fun aceptarPedido(idPedido: Int) {
        viewModelScope.launch {
            _accionState.value = UiState.Loading
            try {
                val response = repository.aceptarPedido(idPedido)
                if (response.isSuccessful && response.body() != null) {
                    _pedidoState.value = UiState.Success(response.body()!!)
                    _accionState.value = UiState.Success("Pedido aceptado. ¡En camino!")
                } else {
                    val errorBody = response.errorBody()?.string()
                    _accionState.value = UiState.Error(parseError(errorBody))
                }
            } catch (e: Exception) {
                _accionState.value = UiState.Error("Error de conexión: ${e.message}")
            }
        }
    }

    // ==========================================
    // RECHAZAR PEDIDO
    // PUT /api/pedido/rechazar/{idPedido}
    // ==========================================

    fun rechazarPedido(idPedido: Int, idRepartidor: Int) {
        viewModelScope.launch {
            _accionState.value = UiState.Loading
            try {
                val response = repository.rechazarPedido(idPedido)
                if (response.isSuccessful) {
                    _accionState.value = UiState.Success("Pedido rechazado exitosamente")
                    cargarPedidoAsignado(idRepartidor)
                } else {
                    val errorBody = response.errorBody()?.string()
                    _accionState.value = UiState.Error(parseError(errorBody))
                }
            } catch (e: Exception) {
                _accionState.value = UiState.Error("Error de conexión: ${e.message}")
            }
        }
    }

    // ==========================================
    // NUEVO: MARCAR PEDIDO ENTREGADO
    // PUT /api/pedido/{id}/entregar
    // ==========================================

    fun marcarEntregado(idPedido: Int) {
        viewModelScope.launch {
            _entregaState.value = UiState.Loading
            try {
                val response = repository.marcarEntregado(idPedido)
                if (response.isSuccessful && response.body() != null) {
                    _entregaState.value = UiState.Success(
                        response.body()?.mensaje ?: "Pedido entregado exitosamente"
                    )
                } else {
                    val errorBody = response.errorBody()?.string()
                    _entregaState.value = UiState.Error(parseError(errorBody))
                }
            } catch (e: Exception) {
                _entregaState.value = UiState.Error("Error de conexión: ${e.message}")
            }
        }
    }
    fun consultarEstadoRepartidor(idRepartidor: Int) {
        viewModelScope.launch {
            try {
                // Llama directo a tu ApiService
                val response = RetrofitClient.instance.getEstadoRepartidor(idRepartidor)
                if (response.isSuccessful && response.body() != null) {
                    _estadoRepartidor.value = UiState.Success(response.body()!!)
                } else {
                    _estadoRepartidor.value = UiState.Error("Error al obtener estado")
                }
            } catch (e: Exception) {
                _estadoRepartidor.value = UiState.Error("Fallo de conexión")
            }
        }
    }

    // ==========================================
    // UTILIDADES
    // ==========================================

    private fun parseError(jsonError: String?): String {
        if (jsonError.isNullOrBlank()) return "Error desconocido"
        return try {
            val obj = JSONObject(jsonError)
            obj.optString("error", "Ocurrió un error en el servidor")
        } catch (e: Exception) {
            "Ocurrió un error inesperado"
        }
    }

    fun resetStates() {
        _pedidoState.value = UiState.Idle
        _accionState.value = UiState.Idle
    }

    //  NUEVO: reset solo del estado de entrega
    fun resetEntregaState() {
        _entregaState.value = UiState.Idle
    }
}