package com.una.cletaeats.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.una.cletaeats.model.*
import com.una.cletaeats.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject

class AuthViewModel : ViewModel() {
    private val repository = AuthRepository()

    private val _loginState = MutableStateFlow<UiState<LoginResponse>>(UiState.Idle)
    val loginState: StateFlow<UiState<LoginResponse>> = _loginState

    private val _registerState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val registerState: StateFlow<UiState<String>> = _registerState

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _loginState.value = UiState.Error("Todos los campos son obligatorios")
            return
        }

        viewModelScope.launch {
            _loginState.value = UiState.Loading
            try {
                val response = repository.login(LoginRequest(email, password))
                if (response.isSuccessful && response.body() != null) {
                    _loginState.value = UiState.Success(response.body()!!)
                } else {
                    val errorBody = response.errorBody()?.string()
                    val errorMessage = parseError(errorBody)
                    _loginState.value = UiState.Error(errorMessage)
                }
            } catch (e: Exception) {
                _loginState.value = UiState.Error("Error de conexión: ${e.message}")
            }
        }
    }

    fun registerCliente(request: ClienteRequest) {
        viewModelScope.launch {
            _registerState.value = UiState.Loading
            try {
                val response = repository.registerCliente(request)
                if (response.isSuccessful) {
                    _registerState.value = UiState.Success(response.body()?.mensaje ?: "Registro exitoso")
                } else {
                    val errorBody = response.errorBody()?.string()
                    _registerState.value = UiState.Error(parseError(errorBody))
                }
            } catch (e: Exception) {
                _registerState.value = UiState.Error("Error de red: ${e.message}")
            }
        }
    }

    fun registerRepartidor(request: RepartidorRequest) {
        viewModelScope.launch {
            _registerState.value = UiState.Loading
            try {
                val response = repository.registerRepartidor(request)
                if (response.isSuccessful) {
                    _registerState.value = UiState.Success(response.body()?.mensaje ?: "Registro exitoso")
                } else {
                    val errorBody = response.errorBody()?.string()
                    _registerState.value = UiState.Error(parseError(errorBody))
                }
            } catch (e: Exception) {
                _registerState.value = UiState.Error("Error de red: ${e.message}")
            }
        }
    }

    fun setLoginError(mensaje: String) {
        _loginState.value = UiState.Error(mensaje)
    }

    fun cerrarSesion() {
        _loginState.value = UiState.Idle
    }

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
        _loginState.value = UiState.Idle
        _registerState.value = UiState.Idle
    }
}

