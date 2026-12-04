package com.example.myfinance.api

data class CotacaoResponse(
    val date: String,
    val base: String,
    val quote: String,
    val rate: Double
)