package com.una.cletaeats.ViewModel

/**
 * Representa el estado de la interfaz de usuario para operaciones asíncronas.
 * [T] es el tipo de dato que esperamos en caso de éxito.
 */
sealed class UiState<out T> {
    object Idle : UiState<Nothing>()
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}
