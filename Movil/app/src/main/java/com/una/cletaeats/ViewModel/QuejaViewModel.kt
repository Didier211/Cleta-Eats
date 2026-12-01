package com.una.cletaeats.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.una.cletaeats.ViewModel.UiState
import com.una.cletaeats.model.QuejaRequest
import com.una.cletaeats.model.QuejaResponse
import com.una.cletaeats.repository.QuejaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject

class QuejaViewModel : ViewModel() {

    private val repository = QuejaRepository()

    // ==========================================
    // ESTADOS
    // ==========================================

    private val _quejaState = MutableStateFlow<UiState<QuejaResponse>>(UiState.Idle)
    val quejaState: StateFlow<UiState<QuejaResponse>> = _quejaState

    // ==========================================
    // REGISTRAR QUEJA
    // POST /api/queja
    // ==========================================

    fun registrarQueja(request: QuejaRequest) {
        viewModelScope.launch {
            _quejaState.value = UiState.Loading

            try {
                val response = repository.crearQueja(request)

                if (response.isSuccessful && response.body() != null) {
                    _quejaState.value = UiState.Success(response.body()!!)
                } else {
                    val errorBody = response.errorBody()?.string()
                    _quejaState.value = UiState.Error(parseError(errorBody))
                }

            } catch (e: Exception) {
                _quejaState.value = UiState.Error("Error de conexión: ${e.message}")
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
            obj.optString("mensaje", "Ocurrió un error en el servidor")
        } catch (e: Exception) {
            "Ocurrió un error inesperado"
        }
    }

    fun resetState() {
        _quejaState.value = UiState.Idle
    }
}
