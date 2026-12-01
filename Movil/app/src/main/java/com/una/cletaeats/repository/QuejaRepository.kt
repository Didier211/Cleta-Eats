package com.una.cletaeats.repository


import com.una.cletaeats.model.QuejaRequest
import com.una.cletaeats.model.QuejaResponse
import com.una.cletaeats.network.RetrofitClient
import retrofit2.Response

class QuejaRepository {
    private val api = RetrofitClient.instance

    suspend fun crearQueja(request: QuejaRequest): Response<QuejaResponse> {
        return api.crearQueja(request)
    }
}