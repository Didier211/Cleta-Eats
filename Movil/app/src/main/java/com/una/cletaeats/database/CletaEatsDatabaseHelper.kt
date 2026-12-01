package com.una.cletaeats.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class CletaEatsDatabaseHelper(context: Context) : SQLiteOpenHelper(
    context, DATABASE_NAME, null, DATABASE_VERSION
) {
    companion object {
        const val DATABASE_NAME = "cletaeats_local.db"
        const val DATABASE_VERSION = 2

        // Tabla pedidos_local
        const val TABLE_PEDIDOS = "pedidos_local"
        const val COL_ID = "id"
        const val COL_ID_CLIENTE = "id_cliente"
        const val COL_RESTAURANTE_NOMBRE = "restaurante_nombre"
        const val COL_RESTAURANTE_ID = "restaurante_id"
        const val COL_FECHA = "fecha"
        const val COL_ESTADO = "estado"
        const val COL_SUBTOTAL = "subtotal"
        const val COL_IVA = "iva"
        const val COL_TOTAL = "total"
        const val COL_SINCRONIZADO = "sincronizado"

        // Tabla detalles_pedido_local
        const val TABLE_DETALLES = "detalles_pedido_local"
        const val COL_DET_ID = "id"
        const val COL_DET_PEDIDO_ID = "pedido_id"
        const val COL_DET_COMBO_NOMBRE = "combo_nombre"
        const val COL_DET_COMBO_ID = "combo_id"
        const val COL_DET_PRECIO = "precio"
        const val COL_DET_CANTIDAD = "cantidad"

        // Tabla restaurantes_cache
        const val TABLE_REST_CACHE = "restaurantes_cache"
        const val COL_REST_ID = "id"
        const val COL_REST_NOMBRE = "nombre"
        const val COL_REST_TIPO = "tipo_comida"

        // Tabla combos_cache
        const val TABLE_COMBO_CACHE = "combos_cache"
        const val COL_COMBO_ID = "id"
        const val COL_COMBO_REST_ID = "id_restaurante"
        const val COL_COMBO_NUMERO = "numero_combo"
        const val COL_COMBO_DESC = "descripcion"
        const val COL_COMBO_PRECIO = "precio"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_PEDIDOS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_ID_CLIENTE INTEGER NOT NULL,
                $COL_RESTAURANTE_NOMBRE TEXT NOT NULL,
                $COL_RESTAURANTE_ID INTEGER NOT NULL,
                $COL_FECHA TEXT NOT NULL,
                $COL_ESTADO TEXT NOT NULL DEFAULT 'Pendiente',
                $COL_SUBTOTAL REAL NOT NULL,
                $COL_IVA REAL NOT NULL,
                $COL_TOTAL REAL NOT NULL,
                $COL_SINCRONIZADO INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_REST_CACHE (
                $COL_REST_ID INTEGER PRIMARY KEY,
                $COL_REST_NOMBRE TEXT NOT NULL,
                $COL_REST_TIPO TEXT NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_COMBO_CACHE (
                $COL_COMBO_ID INTEGER PRIMARY KEY,
                $COL_COMBO_REST_ID INTEGER NOT NULL,
                $COL_COMBO_NUMERO INTEGER NOT NULL,
                $COL_COMBO_DESC TEXT NOT NULL,
                $COL_COMBO_PRECIO REAL NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_DETALLES (
                $COL_DET_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_DET_PEDIDO_ID INTEGER NOT NULL,
                $COL_DET_COMBO_NOMBRE TEXT NOT NULL,
                $COL_DET_COMBO_ID INTEGER NOT NULL,
                $COL_DET_PRECIO REAL NOT NULL,
                $COL_DET_CANTIDAD INTEGER NOT NULL,
                FOREIGN KEY ($COL_DET_PEDIDO_ID) REFERENCES $TABLE_PEDIDOS($COL_ID) ON DELETE CASCADE
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL(
                """CREATE TABLE IF NOT EXISTS $TABLE_REST_CACHE (
                    $COL_REST_ID INTEGER PRIMARY KEY,
                    $COL_REST_NOMBRE TEXT NOT NULL,
                    $COL_REST_TIPO TEXT NOT NULL
                )"""
            )
            db.execSQL(
                """CREATE TABLE IF NOT EXISTS $TABLE_COMBO_CACHE (
                    $COL_COMBO_ID INTEGER PRIMARY KEY,
                    $COL_COMBO_REST_ID INTEGER NOT NULL,
                    $COL_COMBO_NUMERO INTEGER NOT NULL,
                    $COL_COMBO_DESC TEXT NOT NULL,
                    $COL_COMBO_PRECIO REAL NOT NULL
                )"""
            )
        }
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }
}
