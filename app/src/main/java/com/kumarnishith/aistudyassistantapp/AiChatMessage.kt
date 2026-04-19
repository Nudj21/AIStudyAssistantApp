package com.kumarnishith.aistudyassistantapp

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ai_chat_history")
data class AiChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val question: String,
    val answer: String,
    val createdAt: Long = System.currentTimeMillis()
)
