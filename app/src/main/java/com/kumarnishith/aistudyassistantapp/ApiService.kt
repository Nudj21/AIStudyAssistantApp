package com.kumarnishith.aistudyassistantapp

import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    @POST("api/ask")
    suspend fun askAi(@Body request: AskRequest): AskResponse

    @POST("api/quiz")
    suspend fun generateQuiz(@Body request: QuizRequest): QuizResponse
}
