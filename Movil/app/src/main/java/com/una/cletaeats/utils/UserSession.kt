package com.una.cletaeats.utils

import android.content.Context
import android.content.SharedPreferences
import com.una.cletaeats.model.UserData

object UserSession {
    private const val PREF_NAME = "CletaEatsPrefs"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_STORAGE_MODE = "storage_mode"
    private const val KEY_USER_ROLE = "user_role"
    private const val KEY_USER_NAME = "user_name"
    private const val KEY_USER_EMAIL = "user_email"
    private const val KEY_USER_CEDULA = "user_cedula"
    private const val KEY_USER_PHONE = "user_phone"
    private const val KEY_USER_ADDRESS = "user_address"
    private const val KEY_USER_CARD = "user_card"
    private const val KEY_USER_WARNINGS = "user_warnings"
    private const val KEY_USER_LATITUDE = "user_latitude"
    private const val KEY_USER_LONGITUDE = "user_longitude"

    // NUEVO
    private const val KEY_PEDIDO_ACTIVO = "pedido_activo"

    private fun getPrefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    /**
     * Guarda la sesión completa al iniciar sesión.
     */
    fun saveSession(context: Context, user: UserData) {
        getPrefs(context).edit().apply {
            putInt(KEY_USER_ID, user.id)
            putString(KEY_USER_ROLE, user.rol)
            putString(KEY_USER_NAME, user.nombre)
            putString(KEY_USER_EMAIL, user.correoElectronico)
            putString(KEY_USER_CEDULA, user.cedula)
            putString(KEY_USER_PHONE, user.numeroCelular)
            putString(KEY_USER_ADDRESS, user.direccionExacta)
            putString(KEY_USER_CARD, user.numeroTarjeta)
            putInt(KEY_USER_WARNINGS, user.numeroAmonestaciones ?: 0)
            putString(KEY_USER_LATITUDE, user.latitud?.toString())
            putString(KEY_USER_LONGITUDE, user.longitud?.toString())
            apply()
        }
    }

    /**
     * Actualiza solo los datos editables del perfil.
     */
    fun updateClienteProfile(
        context: Context,
        nombre: String,
        cedula: String,
        correo: String,
        celular: String,
        direccion: String?,
        tarjeta: String?,
        latitud: Double?,
        longitud: Double?
    ) {
        getPrefs(context).edit().apply {
            putString(KEY_USER_NAME, nombre)
            putString(KEY_USER_CEDULA, cedula)
            putString(KEY_USER_EMAIL, correo)
            putString(KEY_USER_PHONE, celular)
            putString(KEY_USER_ADDRESS, direccion)
            putString(KEY_USER_CARD, tarjeta)
            putString(KEY_USER_LATITUDE, latitud?.toString())
            putString(KEY_USER_LONGITUDE, longitud?.toString())
            apply()
        }
    }

    // --- GETTERS ---
    fun getUserId(context: Context): Int = getPrefs(context).getInt(KEY_USER_ID, -1)
    fun getUserRole(context: Context): String? = getPrefs(context).getString(KEY_USER_ROLE, null)
    fun getUserName(context: Context): String? = getPrefs(context).getString(KEY_USER_NAME, "")
    fun getUserEmail(context: Context): String? = getPrefs(context).getString(KEY_USER_EMAIL, "")
    fun getUserCedula(context: Context): String? = getPrefs(context).getString(KEY_USER_CEDULA, "")
    fun getUserPhone(context: Context): String? = getPrefs(context).getString(KEY_USER_PHONE, "")
    fun getUserAddress(context: Context): String? = getPrefs(context).getString(KEY_USER_ADDRESS, "")
    fun getUserCard(context: Context): String? = getPrefs(context).getString(KEY_USER_CARD, "")
    fun getUserWarnings(context: Context): Int = getPrefs(context).getInt(KEY_USER_WARNINGS, 0)
    fun getUserLatitud(context: Context): Double? = getPrefs(context).getString(KEY_USER_LATITUDE, null)?.toDoubleOrNull()
    fun getUserLongitud(context: Context): Double? = getPrefs(context).getString(KEY_USER_LONGITUDE, null)?.toDoubleOrNull()

    /**
     * Limpia la sesión al cerrar sesión.
     */
    fun clear(context: Context) {
        getPrefs(context).edit().clear().apply()
    }
    // =========================================================
    // NUEVO: PEDIDO ACTIVO DEL REPARTIDOR
    // =========================================================

    fun savePedidoActivo(context: Context, idPedidoActivo: Int) {
        getPrefs(context).edit()
            .putInt(KEY_PEDIDO_ACTIVO, idPedidoActivo)
            .apply()
    }

    fun getPedidoActivo(context: Context): Int {
        return getPrefs(context).getInt(KEY_PEDIDO_ACTIVO, -1)
    }

    fun clearPedidoActivo(context: Context) {
        getPrefs(context).edit()
            .remove(KEY_PEDIDO_ACTIVO)
            .apply()
    }

    // =========================================================
    // MODO DE ALMACENAMIENTO
    // =========================================================

    fun saveStorageMode(context: Context, mode: StorageMode) {
        getPrefs(context).edit().putString(KEY_STORAGE_MODE, mode.name).apply()
    }

    fun getStorageMode(context: Context): StorageMode {
        val name = getPrefs(context).getString(KEY_STORAGE_MODE, StorageMode.REMOTE.name)
        return try {
            StorageMode.valueOf(name ?: StorageMode.REMOTE.name)
        } catch (e: Exception) {
            StorageMode.REMOTE
        }
    }
}