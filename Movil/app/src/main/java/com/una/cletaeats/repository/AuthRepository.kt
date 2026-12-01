package com.una.cletaeats.repository

import com.una.cletaeats.model.*
import com.una.cletaeats.network.RetrofitClient
import retrofit2.Response

class AuthRepository {
    private val api = RetrofitClient.instance

    suspend fun login(request: LoginRequest): Response<LoginResponse> {
        return api.login(request)
    }

    suspend fun registerCliente(request: ClienteRequest): Response<ClienteResponse> {
        return api.registerCliente(request)
    }

    suspend fun registerRepartidor(request: RepartidorRequest): Response<RepartidorResponse> {
        return api.registerRepartidor(request)
    }
}
