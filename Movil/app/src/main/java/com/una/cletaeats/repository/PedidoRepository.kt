package com.una.cletaeats.repository

import com.una.cletaeats.model.EntregaResponse
import com.una.cletaeats.model.PedidoAsignadoResponse
import com.una.cletaeats.model.ErrorResponse
import com.una.cletaeats.network.RetrofitClient
import retrofit2.Response
//Repository
class PedidoRepository {
    private val api = RetrofitClient.instance

    suspend fun obtenerPedidoAsignado(idRepartidor: Int): Response<PedidoAsignadoResponse> {
        return api.getPedidoAsignado(idRepartidor)
    }

    suspend fun aceptarPedido(idPedido: Int): Response<PedidoAsignadoResponse> {
        return api.aceptarPedido(idPedido)
    }

    suspend fun rechazarPedido(idPedido: Int): Response<ErrorResponse> {
        return api.rechazarPedido(idPedido)
    }

    suspend fun marcarEntregado(idPedido: Int): Response<EntregaResponse> {
        return api.marcarPedidoEntregado(idPedido)
    }
}