package com.kumarnishith.aistudyassistantapp

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quiz_results")
data class QuizResult(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val score: Int,
    val totalQuestions: Int,
    val createdAt: Long = System.currentTimeMillis()
)
