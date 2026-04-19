package com.kumarnishith.aistudyassistantapp

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizResultDao {
    @Query("SELECT * FROM quiz_results ORDER BY createdAt DESC")
    fun getAllResults(): Flow<List<QuizResult>>

    @Insert
    suspend fun insert(result: QuizResult)
}
