package com.una.cletaeats.utils

import java.text.NumberFormat
import java.util.Locale

/**
 * Helper para formatear precios en colones costarricenses (₡)
 */
object PriceHelper {

    fun formatPrice(amount: Double): String {
        val format = NumberFormat.getCurrencyInstance(Locale("es", "CR"))
        return format.format(amount).replace("CRC", "₡")
    }

    fun formatPrice(amount: Int): String {
        return formatPrice(amount.toDouble())
    }

    fun calculateIVA(subtotal: Double): Double {
        return subtotal * 0.13
    }

    fun calculateTotal(subtotal: Double, transport: Double): Double {
        val iva = calculateIVA(subtotal)
        return subtotal + iva + transport
    }
}
