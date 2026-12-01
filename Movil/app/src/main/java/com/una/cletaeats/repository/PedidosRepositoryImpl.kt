package com.una.cletaeats.repository

import android.content.Context
import com.una.cletaeats.model.PedidoLocal
import com.una.cletaeats.repository.datasource.ApiDataSource
import com.una.cletaeats.repository.datasource.CloudDataSource
import com.una.cletaeats.repository.datasource.LocalDataSource
import com.una.cletaeats.utils.StorageMode
import com.una.cletaeats.utils.UserSession

class PedidosRepositoryImpl(context: Context) : PedidosRepository {

    private val modo: StorageMode = UserSession.getStorageMode(context)

    private val dataSource: PedidosRepository = when (modo) {
        StorageMode.LOCAL  -> LocalDataSource(context)
        StorageMode.REMOTE -> ApiDataSource()
        StorageMode.CLOUD  -> CloudDataSource(context)
    }

    override suspend fun crearPedido(pedido: PedidoLocal): Long =
        dataSource.crearPedido(pedido)

    override suspend fun obtenerPedidosPorCliente(idCliente: Int): List<PedidoLocal> =
        dataSource.obtenerPedidosPorCliente(idCliente)

    override suspend fun obtenerPedidosPendientes(): List<PedidoLocal> =
        dataSource.obtenerPedidosPendientes()

    override suspend fun actualizarEstado(idPedido: Int, nuevoEstado: String): Boolean =
        dataSource.actualizarEstado(idPedido, nuevoEstado)

    override suspend fun obtenerPendientesDeSincronizar(idCliente: Int): List<PedidoLocal> =
        dataSource.obtenerPendientesDeSincronizar(idCliente)

    override suspend fun marcarSincronizado(idPedido: Int) =
        dataSource.marcarSincronizado(idPedido)

    override fun getModoActivo(): StorageMode = modo
}
