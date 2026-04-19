package com.kumarnishith.aistudyassistantapp

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AiChatDao {
    @Query("SELECT * FROM ai_chat_history ORDER BY createdAt DESC")
    fun getAllChats(): Flow<List<AiChatMessage>>

    @Insert
    suspend fun insert(chat: AiChatMessage)

    @Query("DELETE FROM ai_chat_history")
    suspend fun clearAll()
}
