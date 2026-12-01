package com.una.cletaeats.repository.datasource

import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.una.cletaeats.database.PedidoLocalDao
import com.una.cletaeats.model.DetallePedidoLocal
import com.una.cletaeats.model.PedidoLocal
import com.una.cletaeats.repository.PedidosRepository
import com.una.cletaeats.utils.StorageMode
import kotlinx.coroutines.tasks.await

/**
 * Fuente de datos CLOUD: guarda en SQLite local con sincronizado=false,
 * y sube a Firebase Firestore cuando el usuario presiona "Sincronizar".
 */
class CloudDataSource(private val context: Context) : PedidosRepository {

    private val dao = PedidoLocalDao(context)
    private val firestore = Firebase.firestore
    private val coleccion = firestore.collection("pedidos")

    override suspend fun crearPedido(pedido: PedidoLocal): Long {
        return dao.insertar(pedido.copy(sincronizado = false))
    }

    override suspend fun obtenerPedidosPorCliente(idCliente: Int): List<PedidoLocal> {
        return dao.obtenerPorCliente(idCliente)
    }

    override suspend fun obtenerPedidosPendientes(): List<PedidoLocal> =
        dao.obtenerPendientes()

    override suspend fun actualizarEstado(idPedido: Int, nuevoEstado: String): Boolean =
        dao.actualizarEstado(idPedido, nuevoEstado)

    override suspend fun obtenerPendientesDeSincronizar(idCliente: Int): List<PedidoLocal> =
        dao.obtenerNoSincronizados(idCliente)

    override suspend fun marcarSincronizado(idPedido: Int) =
        dao.marcarSincronizado(idPedido)

    /** Sube un pedido local a Firestore y devuelve true si tuvo éxito. */
    suspend fun subirAFirestore(pedido: PedidoLocal): Boolean {
        return try {
            val detallesMap = pedido.detalles.map { d ->
                mapOf(
                    "comboNombre" to d.comboNombre,
                    "comboId"     to d.comboId,
                    "precio"      to d.precio,
                    "cantidad"    to d.cantidad
                )
            }
            val doc = mapOf(
                "idLocal"          to pedido.id,
                "idCliente"        to pedido.idCliente,
                "restauranteNombre" to pedido.restauranteNombre,
                "restauranteId"    to pedido.restauranteId,
                "fecha"            to pedido.fecha,
                "estado"           to pedido.estado,
                "subtotal"         to pedido.subtotal,
                "iva"              to pedido.iva,
                "total"            to pedido.total,
                "detalles"         to detallesMap
            )
            coleccion.add(doc).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    override fun getModoActivo(): StorageMode = StorageMode.CLOUD
}
