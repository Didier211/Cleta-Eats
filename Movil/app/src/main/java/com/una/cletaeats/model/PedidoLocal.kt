package com.una.cletaeats.model

data class PedidoLocal(
    val id: Int = 0,
    val idCliente: Int,
    val restauranteNombre: String,
    val restauranteId: Int,
    val fecha: String,
    val estado: String,
    val subtotal: Double,
    val iva: Double,
    val total: Double,
    val sincronizado: Boolean = false,
    val detalles: List<DetallePedidoLocal> = emptyList()
)

data class DetallePedidoLocal(
    val id: Int = 0,
    val pedidoId: Int = 0,
    val comboNombre: String,
    val comboId: Int,
    val precio: Double,
    val cantidad: Int
)
