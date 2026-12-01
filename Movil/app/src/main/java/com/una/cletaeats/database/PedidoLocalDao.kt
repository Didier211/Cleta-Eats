package com.una.cletaeats.database

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import com.una.cletaeats.model.DetallePedidoLocal
import com.una.cletaeats.model.PedidoLocal

class PedidoLocalDao(context: Context) {

    private val dbHelper = CletaEatsDatabaseHelper(context)

    fun insertar(pedido: PedidoLocal): Long {
        val db = dbHelper.writableDatabase
        var pedidoId = -1L
        db.beginTransaction()
        try {
            val values = ContentValues().apply {
                put(CletaEatsDatabaseHelper.COL_ID_CLIENTE, pedido.idCliente)
                put(CletaEatsDatabaseHelper.COL_RESTAURANTE_NOMBRE, pedido.restauranteNombre)
                put(CletaEatsDatabaseHelper.COL_RESTAURANTE_ID, pedido.restauranteId)
                put(CletaEatsDatabaseHelper.COL_FECHA, pedido.fecha)
                put(CletaEatsDatabaseHelper.COL_ESTADO, pedido.estado)
                put(CletaEatsDatabaseHelper.COL_SUBTOTAL, pedido.subtotal)
                put(CletaEatsDatabaseHelper.COL_IVA, pedido.iva)
                put(CletaEatsDatabaseHelper.COL_TOTAL, pedido.total)
                put(CletaEatsDatabaseHelper.COL_SINCRONIZADO, if (pedido.sincronizado) 1 else 0)
            }
            pedidoId = db.insert(CletaEatsDatabaseHelper.TABLE_PEDIDOS, null, values)
            if (pedidoId != -1L) {
                pedido.detalles.forEach { detalle ->
                    insertarDetalle(db, detalle, pedidoId)
                }
                db.setTransactionSuccessful()
            }
        } finally {
            db.endTransaction()
        }
        return pedidoId
    }

    private fun insertarDetalle(db: SQLiteDatabase, detalle: DetallePedidoLocal, pedidoId: Long) {
        val values = ContentValues().apply {
            put(CletaEatsDatabaseHelper.COL_DET_PEDIDO_ID, pedidoId)
            put(CletaEatsDatabaseHelper.COL_DET_COMBO_NOMBRE, detalle.comboNombre)
            put(CletaEatsDatabaseHelper.COL_DET_COMBO_ID, detalle.comboId)
            put(CletaEatsDatabaseHelper.COL_DET_PRECIO, detalle.precio)
            put(CletaEatsDatabaseHelper.COL_DET_CANTIDAD, detalle.cantidad)
        }
        db.insert(CletaEatsDatabaseHelper.TABLE_DETALLES, null, values)
    }

    fun obtenerPorCliente(idCliente: Int): List<PedidoLocal> {
        val pedidos = mutableListOf<PedidoLocal>()
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            CletaEatsDatabaseHelper.TABLE_PEDIDOS,
            null,
            "${CletaEatsDatabaseHelper.COL_ID_CLIENTE} = ?",
            arrayOf(idCliente.toString()),
            null, null,
            "${CletaEatsDatabaseHelper.COL_FECHA} DESC"
        )
        cursor.use {
            while (it.moveToNext()) {
                val pedido = cursorAPedido(it)
                val detalles = obtenerDetalles(db, pedido.id)
                pedidos.add(pedido.copy(detalles = detalles))
            }
        }
        return pedidos
    }

    fun buscar(idCliente: Int, texto: String): List<PedidoLocal> {
        val pedidos = mutableListOf<PedidoLocal>()
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            CletaEatsDatabaseHelper.TABLE_PEDIDOS,
            null,
            "${CletaEatsDatabaseHelper.COL_ID_CLIENTE} = ? AND " +
                "(${CletaEatsDatabaseHelper.COL_RESTAURANTE_NOMBRE} LIKE ? OR " +
                "${CletaEatsDatabaseHelper.COL_ESTADO} LIKE ?)",
            arrayOf(idCliente.toString(), "%$texto%", "%$texto%"),
            null, null,
            "${CletaEatsDatabaseHelper.COL_FECHA} DESC"
        )
        cursor.use {
            while (it.moveToNext()) {
                val pedido = cursorAPedido(it)
                val detalles = obtenerDetalles(db, pedido.id)
                pedidos.add(pedido.copy(detalles = detalles))
            }
        }
        return pedidos
    }

    fun actualizarEstado(id: Int, nuevoEstado: String): Boolean {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(CletaEatsDatabaseHelper.COL_ESTADO, nuevoEstado)
        }
        val filas = db.update(
            CletaEatsDatabaseHelper.TABLE_PEDIDOS,
            values,
            "${CletaEatsDatabaseHelper.COL_ID} = ?",
            arrayOf(id.toString())
        )
        return filas > 0
    }

    fun eliminar(id: Int): Boolean {
        val db = dbHelper.writableDatabase
        val filas = db.delete(
            CletaEatsDatabaseHelper.TABLE_PEDIDOS,
            "${CletaEatsDatabaseHelper.COL_ID} = ?",
            arrayOf(id.toString())
        )
        return filas > 0
    }

    fun obtenerPendientes(): List<PedidoLocal> {
        val pedidos = mutableListOf<PedidoLocal>()
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            CletaEatsDatabaseHelper.TABLE_PEDIDOS,
            null,
            "${CletaEatsDatabaseHelper.COL_ESTADO} = ?",
            arrayOf("Pendiente"),
            null, null,
            "${CletaEatsDatabaseHelper.COL_FECHA} ASC"
        )
        cursor.use {
            while (it.moveToNext()) {
                val pedido = cursorAPedido(it)
                val detalles = obtenerDetalles(db, pedido.id)
                pedidos.add(pedido.copy(detalles = detalles))
            }
        }
        return pedidos
    }

    fun obtenerNoSincronizados(idCliente: Int): List<PedidoLocal> {
        val pedidos = mutableListOf<PedidoLocal>()
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            CletaEatsDatabaseHelper.TABLE_PEDIDOS,
            null,
            "${CletaEatsDatabaseHelper.COL_ID_CLIENTE} = ? AND ${CletaEatsDatabaseHelper.COL_SINCRONIZADO} = 0",
            arrayOf(idCliente.toString()),
            null, null, null
        )
        cursor.use {
            while (it.moveToNext()) {
                val pedido = cursorAPedido(it)
                val detalles = obtenerDetalles(db, pedido.id)
                pedidos.add(pedido.copy(detalles = detalles))
            }
        }
        return pedidos
    }

    fun marcarSincronizado(id: Int) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(CletaEatsDatabaseHelper.COL_SINCRONIZADO, 1)
        }
        db.update(
            CletaEatsDatabaseHelper.TABLE_PEDIDOS,
            values,
            "${CletaEatsDatabaseHelper.COL_ID} = ?",
            arrayOf(id.toString())
        )
    }

    private fun obtenerDetalles(db: SQLiteDatabase, pedidoId: Int): List<DetallePedidoLocal> {
        val detalles = mutableListOf<DetallePedidoLocal>()
        val cursor = db.query(
            CletaEatsDatabaseHelper.TABLE_DETALLES,
            null,
            "${CletaEatsDatabaseHelper.COL_DET_PEDIDO_ID} = ?",
            arrayOf(pedidoId.toString()),
            null, null, null
        )
        cursor.use {
            while (it.moveToNext()) {
                detalles.add(
                    DetallePedidoLocal(
                        id = it.getInt(it.getColumnIndexOrThrow(CletaEatsDatabaseHelper.COL_DET_ID)),
                        pedidoId = pedidoId,
                        comboNombre = it.getString(it.getColumnIndexOrThrow(CletaEatsDatabaseHelper.COL_DET_COMBO_NOMBRE)),
                        comboId = it.getInt(it.getColumnIndexOrThrow(CletaEatsDatabaseHelper.COL_DET_COMBO_ID)),
                        precio = it.getDouble(it.getColumnIndexOrThrow(CletaEatsDatabaseHelper.COL_DET_PRECIO)),
                        cantidad = it.getInt(it.getColumnIndexOrThrow(CletaEatsDatabaseHelper.COL_DET_CANTIDAD))
                    )
                )
            }
        }
        return detalles
    }

    private fun cursorAPedido(cursor: Cursor): PedidoLocal {
        return PedidoLocal(
            id = cursor.getInt(cursor.getColumnIndexOrThrow(CletaEatsDatabaseHelper.COL_ID)),
            idCliente = cursor.getInt(cursor.getColumnIndexOrThrow(CletaEatsDatabaseHelper.COL_ID_CLIENTE)),
            restauranteNombre = cursor.getString(cursor.getColumnIndexOrThrow(CletaEatsDatabaseHelper.COL_RESTAURANTE_NOMBRE)),
            restauranteId = cursor.getInt(cursor.getColumnIndexOrThrow(CletaEatsDatabaseHelper.COL_RESTAURANTE_ID)),
            fecha = cursor.getString(cursor.getColumnIndexOrThrow(CletaEatsDatabaseHelper.COL_FECHA)),
            estado = cursor.getString(cursor.getColumnIndexOrThrow(CletaEatsDatabaseHelper.COL_ESTADO)),
            subtotal = cursor.getDouble(cursor.getColumnIndexOrThrow(CletaEatsDatabaseHelper.COL_SUBTOTAL)),
            iva = cursor.getDouble(cursor.getColumnIndexOrThrow(CletaEatsDatabaseHelper.COL_IVA)),
            total = cursor.getDouble(cursor.getColumnIndexOrThrow(CletaEatsDatabaseHelper.COL_TOTAL)),
            sincronizado = cursor.getInt(cursor.getColumnIndexOrThrow(CletaEatsDatabaseHelper.COL_SINCRONIZADO)) == 1
        )
    }
}
