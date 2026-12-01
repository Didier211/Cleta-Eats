package com.una.cletaeats.utils

import androidx.compose.runtime.mutableStateListOf
import com.una.cletaeats.model.Combo
import kotlin.math.*

// Modelo de datos para un ítem en el carrito
data class CartItem(
    val combo: Combo,
    val restauranteNombre: String,
    var cantidad: Int = 1
)

object CartManager {
    val items = mutableStateListOf<CartItem>()

    var currentRestauranteLat: Double? = null
    var currentRestauranteLon: Double? = null
    var currentRestauranteNombre: String = ""

    // --- NUEVO: FUNCIÓN PARA CONTAR ARTÍCULOS ---
    fun getTotalItemsCount(): Int {
        return items.sumOf { it.cantidad }
    }

    fun addItem(combo: Combo): Boolean {
        // Validar que sea del mismo restaurante
        if (items.isNotEmpty()) {
            val idRestauranteActual = items.first().combo.idRestaurante
            if (combo.idRestaurante != idRestauranteActual) {
                return false // Rechazamos la acción
            }
        }

        val existingItem = items.find { it.combo.id == combo.id }
        if (existingItem != null) {
            existingItem.cantidad++
        } else {
            items.add(CartItem(combo, currentRestauranteNombre))
        }
        return true
    }

    fun removeItem(comboId: Int) {
        items.removeAll { it.combo.id == comboId }
    }

    fun updateQuantity(comboId: Int, newQuantity: Int) {
        if (newQuantity <= 0) {
            removeItem(comboId)
        } else {
            val index = items.indexOfFirst { it.combo.id == comboId }
            if (index != -1) {
                val item = items[index]
                items[index] = item.copy(cantidad = newQuantity)
            }
        }
    }

    fun clearCart() {
        items.clear()
    }

    fun getSubtotal(): Int {
        return items.sumOf { it.combo.precio * it.cantidad }
    }

    private fun calcularDistanciaKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val R = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return R * c
    }

    fun getCostoTransporte(clienteLat: Double?, clienteLon: Double?, tarifaPorKm: Double = 600.0): Int {
        if (items.isEmpty() || clienteLat == null || clienteLon == null || currentRestauranteLat == null || currentRestauranteLon == null) {
            return 1500
        }

        val distanciaKm = calcularDistanciaKm(clienteLat, clienteLon, currentRestauranteLat!!, currentRestauranteLon!!)
        val costo = (distanciaKm * tarifaPorKm).toInt()

        return if (costo < 1500) 1500 else costo
    }
}