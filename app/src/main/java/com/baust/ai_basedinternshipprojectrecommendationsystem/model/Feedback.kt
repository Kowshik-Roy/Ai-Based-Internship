package com.baust.ai_basedinternshipprojectrecommendationsystem.model

data class Feedback(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val message: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
