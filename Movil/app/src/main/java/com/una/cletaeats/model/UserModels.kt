package com.una.cletaeats.model

import com.google.gson.annotations.SerializedName

/**
 * Data models for CletaEats using SerializedName for robust JSON parsing.
 */

// --- LOGIN ---

data class LoginRequest(
    @SerializedName("correoElectronico") val correoElectronico: String,
    @SerializedName("contrasena") val contrasena: String
)

data class LoginResponse(
    @SerializedName("mensaje") val mensaje: String,
    @SerializedName("usuario") val usuario: UserData?
)

data class UserData(
    @SerializedName("id") val id: Int,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("correoElectronico") val correoElectronico: String,
    @SerializedName("cedula") val cedula: String,
    @SerializedName("numeroCelular") val numeroCelular: String,
    @SerializedName("rol") val rol: String,
    @SerializedName("estado") val estado: String? = null,
    @SerializedName("direccionExacta") val direccionExacta: String? = null,
    @SerializedName("numeroAmonestaciones") val numeroAmonestaciones: Int? = null,
    @SerializedName("kmRecorridosDiarios") val kmRecorridosDiarios: Double? = null,
    @SerializedName("numeroTarjeta") val numeroTarjeta: String? = null,
    @SerializedName("latitud") val latitud: Double? = null,
    @SerializedName("longitud") val longitud: Double? = null
)

// --- REGISTRO ---

data class ClienteRequest(
    @SerializedName("cedula") val cedula: String,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("correoElectronico") val correoElectronico: String,
    @SerializedName("contrasena") val contrasena: String,
    @SerializedName("numeroCelular") val numeroCelular: String,
    @SerializedName("direccionExacta") val direccionExacta: String?,
    @SerializedName("latitud") val latitud: Double? = null,
    @SerializedName("longitud") val longitud: Double? = null
)

data class ClienteResponse(
    @SerializedName("mensaje") val mensaje: String,
    @SerializedName("cliente") val cliente: UserData?
)

data class RepartidorRequest(
    @SerializedName("cedula") val cedula: String,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("correoElectronico") val correoElectronico: String,
    @SerializedName("contrasena") val contrasena: String,
    @SerializedName("numeroCelular") val numeroCelular: String,
    @SerializedName("direccionExacta") val direccionExacta: String?,
    @SerializedName("latitud") val latitud: Double? = null,
    @SerializedName("longitud") val longitud: Double? = null
)

data class RepartidorResponse(
    @SerializedName("mensaje") val mensaje: String,
    @SerializedName("repartidor") val repartidor: UserData?
)

// --- UPDATE PERFIL ---

data class ClienteUpdateRequest(
    @SerializedName("nombre") val nombre: String,
    @SerializedName("cedula") val cedula: String,
    @SerializedName("correoElectronico") val correoElectronico: String,
    @SerializedName("direccionExacta") val direccionExacta: String?,
    @SerializedName("numeroCelular") val numeroCelular: String,
    @SerializedName("numeroTarjeta") val numeroTarjeta: String?,
    @SerializedName("latitud") val latitud: Double? = null,
    @SerializedName("longitud") val longitud: Double? = null
)

data class RepartidorUpdateRequest(
    @SerializedName("nombre") val nombre: String,
    @SerializedName("direccionExacta") val direccionExacta: String?,
    @SerializedName("numeroCelular") val numeroCelular: String,
    @SerializedName("estado") val estado: String?,
    @SerializedName("numeroTarjeta") val numeroTarjeta: String?,
    @SerializedName("latitud") val latitud: Double? = null,
    @SerializedName("longitud") val longitud: Double? = null
)

// --- RESTAURANTES Y COMBOS ---
data class Restaurante(
    @SerializedName("id") val id: Int,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("cedulaJuridica") val cedulaJuridica: String,
    @SerializedName("direccion") val direccion: String,
    @SerializedName("tipoComida") val tipoComida: String,
    @SerializedName("latitud") val latitud: Double? = null,
    @SerializedName("longitud") val longitud: Double? = null
)
data class Combo(
    @SerializedName("id") val id: Int,
    @SerializedName("numeroCombo") val numeroCombo: Int,
    @SerializedName("descripcion") val descripcion: String,
    @SerializedName("precio") val precio: Int,
    @SerializedName("urlImagen") val urlImagen: String?,
    @SerializedName("idRestaurante") val idRestaurante: Int
)

// --- PEDIDOS ---

data class DetallePedidoRequest(
    @SerializedName("idCombo") val idCombo: Int,
    @SerializedName("cantidad") val cantidad: Int,
    @SerializedName("montoLinea") val montoLinea: Double
)

data class PedidoRequest(
    @SerializedName("idCliente") val idCliente: Int,
    @SerializedName("idRestaurante") val idRestaurante: Int,
    @SerializedName("costoTransporte") val costoTransporte: Double,
    @SerializedName("subTotal") val subTotal: Double,
    @SerializedName("iva") val iva: Double,
    @SerializedName("montoTotal") val montoTotal: Double,
    @SerializedName("detalles") val detalles: List<DetallePedidoRequest>
)

data class PedidoResponse(
    @SerializedName("mensaje") val mensaje: String,
    @SerializedName("idPedido") val idPedido: Int,
    @SerializedName("repartidorAsignado") val repartidorAsignado: String?
)

// --- HISTORIAL Y FACTURA DEL CLIENTE ---

data class PedidoClienteResponse(
    @SerializedName("id") val id: Int,
    @SerializedName("idCliente") val idCliente: Int,
    @SerializedName("estado") val estado: String,
    @SerializedName("fechaHoraRealizacion") val fechaHoraRealizacion: String,
    @SerializedName("fechaHoraEntrega") val fechaHoraEntrega: String?,
    @SerializedName("costoTransporte") val costoTransporte: Double,
    @SerializedName("subTotal") val subTotal: Double,
    @SerializedName("iva") val iva: Double,
    @SerializedName("montoTotal") val montoTotal: Double,
    @SerializedName("Restaurante") val restaurante: RestauranteInfo,
    @SerializedName("Repartidor") val repartidor: RepartidorInfo?,
    @SerializedName("DetallePedidos") val detallePedidos: List<DetallePedidoFactura>
)

data class RestauranteInfo(
    @SerializedName("nombre") val nombre: String,
    @SerializedName("latitud") val latitud: Double? = null,
    @SerializedName("longitud") val longitud: Double? = null
)

data class RepartidorInfo(
    @SerializedName("id") val id: Int,
    @SerializedName("nombre") val nombre: String
)

data class DetallePedidoFactura(
    @SerializedName("cantidad") val cantidad: Int,
    @SerializedName("montoLinea") val montoLinea: Double,
    @SerializedName("Combo") val combo: ComboInfo
)

data class ComboInfo(
    @SerializedName("numeroCombo") val numeroCombo: Int,
    @SerializedName("descripcion") val descripcion: String
)

data class EntregaRepartidorResponse(
    @SerializedName("id") val id: Int,
    @SerializedName("estado") val estado: String,
    @SerializedName("fechaHoraRealizacion") val fechaHoraRealizacion: String,
    @SerializedName("fechaHoraEntrega") val fechaHoraEntrega: String?,
    @SerializedName("montoTotal") val montoTotal: Double,
    @SerializedName("Restaurante") val restaurante: RestauranteInfo,
    @SerializedName("Cliente") val cliente: ClienteInfo,
    @SerializedName("DetallePedidos") val detallePedidos: List<DetallePedidoFactura>
)

data class ClienteInfo(
    @SerializedName("nombre") val nombre: String,
    @SerializedName("direccionExacta") val direccionExacta: String?,
    @SerializedName("numeroCelular") val numeroCelular: String,
    @SerializedName("latitud") val latitud: Double? = null,
    @SerializedName("longitud") val longitud: Double? = null
)

data class EstadoRepartidorResponse(
    @SerializedName("estado") val estado: String
)


// --- ERROR ---

data class ErrorResponse(
    @SerializedName("error") val error: String
)
