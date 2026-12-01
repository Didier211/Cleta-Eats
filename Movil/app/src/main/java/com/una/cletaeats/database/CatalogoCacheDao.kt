package com.una.cletaeats.database

import android.content.ContentValues
import android.content.Context
import com.una.cletaeats.model.Combo
import com.una.cletaeats.model.Restaurante

class CatalogoCacheDao(context: Context) {

    private val dbHelper = CletaEatsDatabaseHelper(context)

    fun insertarRestaurantes(restaurantes: List<Restaurante>) {
        val db = dbHelper.writableDatabase
        db.delete(CletaEatsDatabaseHelper.TABLE_REST_CACHE, null, null)
        restaurantes.forEach { r ->
            val cv = ContentValues().apply {
                put(CletaEatsDatabaseHelper.COL_REST_ID, r.id)
                put(CletaEatsDatabaseHelper.COL_REST_NOMBRE, r.nombre)
                put(CletaEatsDatabaseHelper.COL_REST_TIPO, r.tipoComida)
            }
            db.insertOrThrow(CletaEatsDatabaseHelper.TABLE_REST_CACHE, null, cv)
        }
    }

    fun insertarCombos(combos: List<Combo>) {
        val db = dbHelper.writableDatabase
        db.delete(CletaEatsDatabaseHelper.TABLE_COMBO_CACHE, null, null)
        combos.forEach { c ->
            val cv = ContentValues().apply {
                put(CletaEatsDatabaseHelper.COL_COMBO_ID, c.id)
                put(CletaEatsDatabaseHelper.COL_COMBO_REST_ID, c.idRestaurante)
                put(CletaEatsDatabaseHelper.COL_COMBO_NUMERO, c.numeroCombo)
                put(CletaEatsDatabaseHelper.COL_COMBO_DESC, c.descripcion)
                put(CletaEatsDatabaseHelper.COL_COMBO_PRECIO, c.precio.toDouble())
            }
            db.insertOrThrow(CletaEatsDatabaseHelper.TABLE_COMBO_CACHE, null, cv)
        }
    }

    fun obtenerRestaurantes(): List<Restaurante> {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            CletaEatsDatabaseHelper.TABLE_REST_CACHE,
            null, null, null, null, null,
            CletaEatsDatabaseHelper.COL_REST_NOMBRE
        )
        val lista = mutableListOf<Restaurante>()
        cursor.use {
            while (it.moveToNext()) {
                lista.add(
                    Restaurante(
                        id = it.getInt(it.getColumnIndexOrThrow(CletaEatsDatabaseHelper.COL_REST_ID)),
                        nombre = it.getString(it.getColumnIndexOrThrow(CletaEatsDatabaseHelper.COL_REST_NOMBRE)),
                        cedulaJuridica = "",
                        direccion = "",
                        tipoComida = it.getString(it.getColumnIndexOrThrow(CletaEatsDatabaseHelper.COL_REST_TIPO))
                    )
                )
            }
        }
        return lista
    }

    fun obtenerCombosPorRestaurante(idRestaurante: Int): List<Combo> {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            CletaEatsDatabaseHelper.TABLE_COMBO_CACHE,
            null,
            "${CletaEatsDatabaseHelper.COL_COMBO_REST_ID} = ?",
            arrayOf(idRestaurante.toString()),
            null, null,
            CletaEatsDatabaseHelper.COL_COMBO_NUMERO
        )
        val lista = mutableListOf<Combo>()
        cursor.use {
            while (it.moveToNext()) {
                lista.add(
                    Combo(
                        id = it.getInt(it.getColumnIndexOrThrow(CletaEatsDatabaseHelper.COL_COMBO_ID)),
                        numeroCombo = it.getInt(it.getColumnIndexOrThrow(CletaEatsDatabaseHelper.COL_COMBO_NUMERO)),
                        descripcion = it.getString(it.getColumnIndexOrThrow(CletaEatsDatabaseHelper.COL_COMBO_DESC)),
                        precio = it.getDouble(it.getColumnIndexOrThrow(CletaEatsDatabaseHelper.COL_COMBO_PRECIO)).toInt(),
                        urlImagen = null,
                        idRestaurante = idRestaurante
                    )
                )
            }
        }
        return lista
    }

    fun hayCatalogoGuardado(): Boolean {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery(
            "SELECT COUNT(*) FROM ${CletaEatsDatabaseHelper.TABLE_REST_CACHE}", null
        )
        cursor.use {
            it.moveToFirst()
            return it.getInt(0) > 0
        }
    }
}
