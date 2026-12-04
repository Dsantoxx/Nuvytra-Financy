package com.example.myfinance.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movimentacoes")
data class Movimentacao(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val descricao: String,
    val categoria: String,
    val valor: Double,
    val tipo: String,
    val data: String,
    val usuarioId: String = ""
)
