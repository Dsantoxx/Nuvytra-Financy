package com.example.myfinance.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.myfinance.model.Movimentacao
import kotlinx.coroutines.flow.Flow

@Dao
interface MovimentacaoDao {

    @Query(
        "SELECT * FROM movimentacoes " +
        "WHERE usuarioId = :usuarioId ORDER BY id DESC"
    )
    fun listarPorUsuario(
        usuarioId: String
    ): Flow<List<Movimentacao>>

    @Insert
    suspend fun inserir(movimentacao: Movimentacao)

    @Update
    suspend fun atualizar(movimentacao: Movimentacao)

    @Query(
        "DELETE FROM movimentacoes " +
        "WHERE id = :id AND usuarioId = :usuarioId"
    )
    suspend fun excluir(id: Int, usuarioId: String)
}
