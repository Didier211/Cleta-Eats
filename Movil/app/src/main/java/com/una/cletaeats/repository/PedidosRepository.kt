package com.una.cletaeats.repository

import com.una.cletaeats.model.PedidoLocal
import com.una.cletaeats.utils.StorageMode

/**
 * Contrato único del repositorio de pedidos.
 * Las tres fuentes de datos (API, Local, Cloud) implementan esta interfaz.
 * El ViewModel solo conoce esta interfaz, nunca la fuente concreta.
 */
interface PedidosRepository {

    // ── Cliente ──────────────────────────────────────────────
    suspend fun crearPedido(pedido: PedidoLocal): Long
    suspend fun obtenerPedidosPorCliente(idCliente: Int): List<PedidoLocal>

    // ── Repartidor (offline) ──────────────────────────────────
    // En LOCAL: lee pedidos con estado='Pendiente' de la misma SQLite.
    // En REMOTE/CLOUD: delega al backend/nube.
    suspend fun obtenerPedidosPendientes(): List<PedidoLocal>
    suspend fun actualizarEstado(idPedido: Int, nuevoEstado: String): Boolean

    // ── Sincronización (Local → Cloud) ────────────────────────
    suspend fun obtenerPendientesDeSincronizar(idCliente: Int): List<PedidoLocal>
    suspend fun marcarSincronizado(idPedido: Int)

    // ── Modo activo ───────────────────────────────────────────
    fun getModoActivo(): StorageMode
}
