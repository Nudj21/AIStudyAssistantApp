package com.kumarnishith.aistudyassistantapp

data class AskRequest(
    val subject: String,
    val question: String
)

data class AskResponse(
    val subject: String = "General",
    val shortExplanation: String = "",
    val keyPoints: List<String> = emptyList(),
    val practiceTask: String = ""
)

data class QuizRequest(
    val subject: String,
    val difficulty: String,
    val questionCount: Int
)

data class QuizResponse(
    val questions: List<QuizQuestion> = emptyList()
)
