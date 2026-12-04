package com.example.myfinance.api

import retrofit2.http.GET

interface CotacaoApi {

    @GET("rate/usd/brl")
    suspend fun buscarCotacao(): CotacaoResponse
}