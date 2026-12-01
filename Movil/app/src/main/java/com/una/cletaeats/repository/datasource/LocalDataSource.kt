package com.una.cletaeats.repository.datasource

import android.content.Context
import com.una.cletaeats.database.PedidoLocalDao
import com.una.cletaeats.model.PedidoLocal
import com.una.cletaeats.repository.PedidosRepository
import com.una.cletaeats.utils.StorageMode

class LocalDataSource(context: Context) : PedidosRepository {

    private val dao = PedidoLocalDao(context)

    override suspend fun crearPedido(pedido: PedidoLocal): Long =
        dao.insertar(pedido)

    override suspend fun obtenerPedidosPorCliente(idCliente: Int): List<PedidoLocal> =
        dao.obtenerPorCliente(idCliente)

    override suspend fun obtenerPedidosPendientes(): List<PedidoLocal> =
        dao.obtenerPendientes()

    override suspend fun actualizarEstado(idPedido: Int, nuevoEstado: String): Boolean =
        dao.actualizarEstado(idPedido, nuevoEstado)

    override suspend fun obtenerPendientesDeSincronizar(idCliente: Int): List<PedidoLocal> =
        dao.obtenerNoSincronizados(idCliente)

    override suspend fun marcarSincronizado(idPedido: Int) =
        dao.marcarSincronizado(idPedido)

    override fun getModoActivo(): StorageMode = StorageMode.LOCAL
}
