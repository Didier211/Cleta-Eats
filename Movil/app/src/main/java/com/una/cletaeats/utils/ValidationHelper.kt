package com.una.cletaeats.utils

import android.util.Patterns

/**
 * Helper para validaciones de formularios en CletaEats
 */
object ValidationHelper {

    fun isEmailValid(email: String): Boolean {
        return email.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    fun isPasswordValid(password: String): Boolean {
        return password.length >= 6
    }

    fun isPhoneValid(phone: String): Boolean {
        return phone.isNotBlank() && phone.replace("-", "").length >= 8
    }

    fun isCedulaValid(cedula: String): Boolean {
        return cedula.isNotBlank() && cedula.length >= 9
    }

    fun isNameValid(name: String): Boolean {
        return name.isNotBlank()
    }

    fun isCardValid(card: String): Boolean {
        if (card.isBlank()) return true
        val cleanCard = card.replace(" ", "").replace("-", "")
        return cleanCard.length == 16 && cleanCard.all { it.isDigit() }
    }

    fun isCoordinateValid(coordStr: String, min: Double, max: Double): Boolean {
        if (coordStr.isBlank()) return true
        val coord = coordStr.toDoubleOrNull()
        return coord != null && coord in min..max
    }
}