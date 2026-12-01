package com.una.cletaeats.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.una.cletaeats.model.EntregaRepartidorResponse
import com.una.cletaeats.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MisEntregasViewModel : ViewModel() {

    private val _entregasState = MutableStateFlow<UiState<List<EntregaRepartidorResponse>>>(UiState.Idle)
    val entregasState: StateFlow<UiState<List<EntregaRepartidorResponse>>> = _entregasState.asStateFlow()

    private val _accionState = MutableStateFlow<UiState<String>>(UiState.Idle)

    var entregaSeleccionada: EntregaRepartidorResponse? = null
    val accionState: StateFlow<UiState<String>> = _accionState.asStateFlow()

    // Nuevo estado para controlar el popup de éxito
    private val _showSuccessPopup = MutableStateFlow(false)
    val showSuccessPopup: StateFlow<Boolean> = _showSuccessPopup.asStateFlow()

    fun cargarMisEntregas(idRepartidor: Int) {
        viewModelScope.launch {
            _entregasState.value = UiState.Loading
            try {
                val response = RetrofitClient.instance.getMisEntregas(idRepartidor)
                if (response.isSuccessful && response.body() != null) {
                    // Guardamos TODA la lista, la vista se encargará de separar en pestañas
                    _entregasState.value = UiState.Success(response.body()!!)
                } else {
                    _entregasState.value = UiState.Error("No se pudieron cargar las entregas.")
                }
            } catch (e: Exception) {
                _entregasState.value = UiState.Error("Error de red: Revisa tu conexión.")
            }
        }
    }

    fun marcarComoEntregado(idPedido: Int, idRepartidor: Int) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.marcarPedidoEntregado(idPedido)
                if (response.isSuccessful) {
                    _showSuccessPopup.value = true // Mostramos el popup
                    cargarMisEntregas(idRepartidor) // Recargamos para que pase a "Completadas"
                }
            } catch (e: Exception) {
                _accionState.value = UiState.Error("Error al entregar: ${e.message}")
            }
        }
    }

    fun suspenderEntrega(idPedido: Int, idRepartidor: Int) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.suspenderPedido(idPedido)
                if (response.isSuccessful) {
                    _accionState.value = UiState.Success("Entrega suspendida correctamente")
                    cargarMisEntregas(idRepartidor)
                }
            } catch (e: Exception) {
                _accionState.value = UiState.Error("Error al suspender: ${e.message}")
            }
        }
    }

    fun resetAccionState() {
        _accionState.value = UiState.Idle
    }

    fun dismissSuccessPopup() {
        _showSuccessPopup.value = false
    }
}