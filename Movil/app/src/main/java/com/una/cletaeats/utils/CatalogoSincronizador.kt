package com.una.cletaeats.utils

import android.content.Context
import com.una.cletaeats.database.CatalogoCacheDao
import com.una.cletaeats.model.Combo
import com.una.cletaeats.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object CatalogoSincronizador {

    /**
     * Descarga restaurantes y todos sus combos de la API y los guarda en SQLite.
     * Solo se ejecuta si hay internet. Útil para que modo LOCAL/CLOUD tenga
     * datos reales disponibles sin necesitar conexión al crear pedidos.
     */
    suspend fun sincronizarCatalogo(context: Context) {
        if (!ConectividadHelper.hayInternet(context)) return

        withContext(Dispatchers.IO) {
            try {
                val dao = CatalogoCacheDao(context)
                val respRestaurantes = RetrofitClient.instance.getRestaurantes()
                if (!respRestaurantes.isSuccessful) return@withContext

                val restaurantes = respRestaurantes.body() ?: return@withContext
                dao.insertarRestaurantes(restaurantes)

                val todosCombos = mutableListOf<Combo>()
                for (restaurante in restaurantes) {
                    val respCombos = RetrofitClient.instance.getCombosByRestaurante(restaurante.id)
                    if (respCombos.isSuccessful) {
                        respCombos.body()?.let { todosCombos.addAll(it) }
                    }
                }
                dao.insertarCombos(todosCombos)
            } catch (e: Exception) {
                // Fallo silencioso — el catálogo anterior sigue disponible si existe
            }
        }
    }
}
