package com.una.cletaeats.repository

import android.content.Context
import com.una.cletaeats.database.PedidoLocalDao
import com.una.cletaeats.model.PedidoLocal

class PedidoLocalRepository(context: Context) {

    private val dao = PedidoLocalDao(context)

    fun obtenerPedidos(idCliente: Int): List<PedidoLocal> =
        dao.obtenerPorCliente(idCliente)

    fun buscarPedidos(idCliente: Int, texto: String): List<PedidoLocal> =
        dao.buscar(idCliente, texto)

    fun crearPedido(pedido: PedidoLocal): Long =
        dao.insertar(pedido)

    fun actualizarEstado(id: Int, nuevoEstado: String): Boolean =
        dao.actualizarEstado(id, nuevoEstado)

    fun eliminarPedido(id: Int): Boolean =
        dao.eliminar(id)

    fun obtenerNoSincronizados(idCliente: Int): List<PedidoLocal> =
        dao.obtenerNoSincronizados(idCliente)

    fun marcarSincronizado(id: Int) =
        dao.marcarSincronizado(id)
}
