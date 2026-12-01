package com.una.cletaeats.utils

import android.content.Context
import com.una.cletaeats.repository.datasource.CloudDataSource
import com.una.cletaeats.repository.datasource.LocalDataSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object PedidoSincronizador {

    /**
     * Sube a Firebase Firestore todos los pedidos SQLite aún no sincronizados.
     * Solo se ejecuta si hay conexión a internet.
     * Devuelve el número de pedidos sincronizados exitosamente.
     */
    suspend fun sincronizar(context: Context, idCliente: Int): Int {
        if (!ConectividadHelper.hayInternet(context)) return 0

        val local = LocalDataSource(context)
        val cloud = CloudDataSource(context)

        return withContext(Dispatchers.IO) {
            val pendientes = local.obtenerPendientesDeSincronizar(idCliente)
            var sincronizados = 0
            for (pedido in pendientes) {
                val exito = cloud.subirAFirestore(pedido)
                if (exito) {
                    local.marcarSincronizado(pedido.id)
                    sincronizados++
                }
            }
            sincronizados
        }
    }
}
