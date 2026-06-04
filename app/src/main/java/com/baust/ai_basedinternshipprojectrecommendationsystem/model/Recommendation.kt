package com.baust.ai_basedinternshipprojectrecommendationsystem.model

data class Recommendation(
    val id: String = "",
    val userId: String = "",
    val type: String = "", // "internship" or "project"
    val itemId: String = "",
    val score: Double = 0.0,
    val reason: String = ""
)
