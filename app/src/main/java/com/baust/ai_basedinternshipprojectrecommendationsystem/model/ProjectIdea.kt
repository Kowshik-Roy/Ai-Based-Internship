package com.baust.ai_basedinternshipprojectrecommendationsystem.model

data class ProjectIdea(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "",
    val difficulty: String = "",
    val technologies: List<String> = emptyList(),
    val expectedOutcome: String = ""
)
