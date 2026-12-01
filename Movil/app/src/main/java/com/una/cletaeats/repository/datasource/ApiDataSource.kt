package com.una.cletaeats.repository.datasource

import com.una.cletaeats.model.DetallePedidoLocal
import com.una.cletaeats.model.DetallePedidoRequest
import com.una.cletaeats.model.PedidoLocal
import com.una.cletaeats.model.PedidoRequest
import com.una.cletaeats.network.RetrofitClient
import com.una.cletaeats.repository.PedidosRepository
import com.una.cletaeats.utils.StorageMode

class ApiDataSource : PedidosRepository {

    override suspend fun crearPedido(pedido: PedidoLocal): Long {
        val costoTransporte = pedido.total - pedido.subtotal - pedido.iva
        val request = PedidoRequest(
            idCliente = pedido.idCliente,
            idRestaurante = pedido.restauranteId,
            costoTransporte = costoTransporte,
            subTotal = pedido.subtotal,
            iva = pedido.iva,
            montoTotal = pedido.total,
            detalles = pedido.detalles.map { d ->
                DetallePedidoRequest(
                    idCombo = d.comboId,
                    cantidad = d.cantidad,
                    montoLinea = d.precio * d.cantidad
                )
            }
        )
        val response = RetrofitClient.instance.crearPedido(request)
        return if (response.isSuccessful) response.body()?.idPedido?.toLong() ?: -1L else -1L
    }

    override suspend fun obtenerPedidosPorCliente(idCliente: Int): List<PedidoLocal> {
        val response = RetrofitClient.instance.getMisPedidos(idCliente)
        if (!response.isSuccessful || response.body() == null) return emptyList()
        return response.body()!!.map { p ->
            PedidoLocal(
                id = p.id,
                idCliente = p.idCliente,
                restauranteNombre = p.restaurante.nombre,
                restauranteId = 0,
                fecha = p.fechaHoraRealizacion,
                estado = p.estado,
                subtotal = p.subTotal,
                iva = p.iva,
                total = p.montoTotal,
                sincronizado = true,
                detalles = p.detallePedidos.map { d ->
                    DetallePedidoLocal(
                        comboNombre = "Combo#${d.combo.numeroCombo}",
                        comboId = 0,
                        precio = if (d.cantidad > 0) d.montoLinea / d.cantidad else 0.0,
                        cantidad = d.cantidad
                    )
                }
            )
        }
    }

    override suspend fun obtenerPedidosPendientes(): List<PedidoLocal> = emptyList()

    override suspend fun actualizarEstado(idPedido: Int, nuevoEstado: String): Boolean {
        return when (nuevoEstado.lowercase()) {
            "en camino" -> RetrofitClient.instance.aceptarPedido(idPedido).isSuccessful
            "entregado"  -> RetrofitClient.instance.marcarPedidoEntregado(idPedido).isSuccessful
            "rechazado"  -> RetrofitClient.instance.rechazarPedido(idPedido).isSuccessful
            else -> false
        }
    }

    override suspend fun obtenerPendientesDeSincronizar(idCliente: Int): List<PedidoLocal> = emptyList()

    override suspend fun marcarSincronizado(idPedido: Int) {}

    override fun getModoActivo(): StorageMode = StorageMode.REMOTE
}
