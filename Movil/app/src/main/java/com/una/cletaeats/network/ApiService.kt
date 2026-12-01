package com.una.cletaeats.network

import com.una.cletaeats.model.*
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.POST

interface ApiService {

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("api/cliente/register")
    suspend fun registerCliente(@Body request: ClienteRequest): Response<ClienteResponse>

    @POST("api/repartidor/register")
    suspend fun registerRepartidor(@Body request: RepartidorRequest): Response<RepartidorResponse>

    @PUT("api/cliente/{id}")
    suspend fun updateCliente(@Path("id") id: Int, @Body request: ClienteUpdateRequest): Response<ClienteResponse>

    @PUT("api/repartidor/{id}")
    suspend fun updateRepartidor(@Path("id") id: Int, @Body request: RepartidorUpdateRequest): Response<RepartidorResponse>

    @GET("api/repartidor/{id}")
    suspend fun getPerfilRepartidor(@Path("id") idRepartidor: Int): Response<RepartidorResponse>

    @GET("api/restaurante")
    suspend fun getRestaurantes(): Response<List<Restaurante>>

    @GET("api/combo/restaurante/{idRestaurante}")
    suspend fun getCombosByRestaurante(@Path("idRestaurante") idRestaurante: Int): Response<List<Combo>>

    @POST("api/pedido")
    suspend fun crearPedido(@Body request: PedidoRequest): Response<PedidoResponse>

    @GET("api/pedido/asignado/{idRepartidor}")
    suspend fun getPedidoAsignado(
        @Path("idRepartidor") idRepartidor: Int
    ): Response<PedidoAsignadoResponse>

    @PUT("api/pedido/aceptar/{idPedido}")
    suspend fun aceptarPedido(
        @Path("idPedido") idPedido: Int
    ): Response<PedidoAsignadoResponse>

    @PUT("api/pedido/rechazar/{idPedido}")
    suspend fun rechazarPedido(
        @Path("idPedido") idPedido: Int
    ): Response<ErrorResponse>

    @PUT("api/pedido/{id}/entregar")
    suspend fun marcarPedidoEntregado(
        @Path("id") idPedido: Int
    ): Response<EntregaResponse>

    @GET("api/pedido/cliente/{idCliente}")
    suspend fun getMisPedidos(@Path("idCliente") idCliente: Int): Response<List<PedidoClienteResponse>>

    @GET("api/pedido/repartidor/{idRepartidor}")
    suspend fun getMisEntregas(@Path("idRepartidor") idRepartidor: Int): Response<List<EntregaRepartidorResponse>>

    @PUT("api/pedido/{id}/suspender")
    suspend fun suspenderPedido(@Path("id") idPedido: Int): Response<ErrorResponse> // Reutilizamos ErrorResponse para atrapar el campo "mensaje"

    @GET("api/repartidor/{id}/estado")
    suspend fun getEstadoRepartidor(@Path("id") idRepartidor: Int): Response<EstadoRepartidorResponse>

    @POST("api/queja")
    suspend fun crearQueja(
        @Body request: QuejaRequest
    ): Response<QuejaResponse>


}
