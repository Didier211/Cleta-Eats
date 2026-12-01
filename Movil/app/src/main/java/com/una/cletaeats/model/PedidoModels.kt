package com.una.cletaeats.model

import com.google.gson.annotations.SerializedName

// ==========================================
// RESPUESTA PRINCIPAL
// GET /api/pedido/asignado/:idRepartidor
// Sequelize devuelve el objeto Pedido con
// sus asociaciones anidadas directamente.
// ==========================================

data class PedidoAsignadoResponse(
    @SerializedName("id")               val id: Int,
    @SerializedName("idCliente")        val idCliente: Int,
    @SerializedName("idRestaurante")    val idRestaurante: Int,
    @SerializedName("idRepartidor")     val idRepartidor: Int,
    @SerializedName("estado")           val estado: String,
    @SerializedName("costoTransporte")  val costoTransporte: Double,
    @SerializedName("subTotal")         val subTotal: Double,
    @SerializedName("iva")              val iva: Double,
    @SerializedName("montoTotal")       val montoTotal: Double,
    @SerializedName("fechaHoraRealizacion") val fechaHoraRealizacion: String?,
    @SerializedName("fechaHoraEntrega") val fechaHoraEntrega: String?,

    @SerializedName("Cliente")          val cliente: ClientePedido?,
    @SerializedName("Restaurante")      val restaurante: RestaurantePedido?,
    @SerializedName("DetallePedidos")   val detallePedidos: List<DetallePedidoResponse>?
)

// ==========================================
// CLIENTE (anidado en el pedido)
// Solo los campos relevantes para mostrar
// en la pantalla del repartidor.
// ==========================================

data class ClientePedido(
    @SerializedName("id")               val id: Int,
    @SerializedName("nombre")           val nombre: String,
    @SerializedName("correoElectronico") val correoElectronico: String,
    @SerializedName("numeroCelular")    val numeroCelular: String,
    @SerializedName("direccionExacta")  val direccionExacta: String?,
    @SerializedName("latitud")          val latitud: Double?,
    @SerializedName("longitud")         val longitud: Double?
)

// ==========================================
// RESTAURANTE (anidado en el pedido)
// ==========================================

data class RestaurantePedido(
    @SerializedName("id")               val id: Int,
    @SerializedName("nombre")           val nombre: String,
    @SerializedName("direccion")        val direccion: String,
    @SerializedName("tipoComida")       val tipoComida: String,
    @SerializedName("latitud")          val latitud: Double?,
    @SerializedName("longitud")         val longitud: Double?
)

// ==========================================
// DETALLE DEL PEDIDO (lista anidada)
// Sequelize incluye: { model: Combo }
// dentro de DetallePedido → "Combo"
// ==========================================

data class DetallePedidoResponse(
    @SerializedName("id")               val id: Int,
    @SerializedName("idPedido")         val idPedido: Int,
    @SerializedName("idCombo")          val idCombo: Int,
    @SerializedName("cantidad")         val cantidad: Int,
    @SerializedName("montoLinea")       val montoLinea: Double,

    // include: [{ model: Combo }] → "Combo" (singular, Sequelize no pluraliza belongsTo)
    @SerializedName("Combo")            val combo: ComboPedido?
)

// ==========================================
// COMBO (anidado dentro de cada detalle)
// ==========================================

data class ComboPedido(
    @SerializedName("id")               val id: Int,
    @SerializedName("numeroCombo")      val numeroCombo: Int,
    @SerializedName("descripcion")      val descripcion: String,
    @SerializedName("precio")           val precio: Int,
    @SerializedName("urlImagen")        val urlImagen: String?
)

data class EntregaResponse(
    @SerializedName("mensaje") val mensaje: String,
    @SerializedName("fechaHoraEntrega") val fechaHoraEntrega: String?
)

// ==========================================
// QUEJAS
// ==========================================

data class QuejaRequest(
    @SerializedName("idRepartidor") val idRepartidor: Int,
    @SerializedName("idCliente") val idCliente: Int,
    @SerializedName("idPedido") val idPedido: Int,
    @SerializedName("amabilidad") val amabilidad: Int,
    @SerializedName("tiempoRespuesta") val tiempoRespuesta: Int,
    @SerializedName("presentacion") val presentacion: Int,
    @SerializedName("descripcion") val descripcion: String
)

data class QuejaResponse(
    @SerializedName("mensaje") val mensaje: String
)
