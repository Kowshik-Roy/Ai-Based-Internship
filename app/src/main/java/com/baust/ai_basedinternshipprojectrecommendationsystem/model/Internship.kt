package com.baust.ai_basedinternshipprojectrecommendationsystem.model

data class Internship(
    val id: String = "",
    val title: String = "",
    val company: String = "",
    val description: String = "",
    val requirements: List<String> = emptyList(),
    val domain: String = "",
    val location: String = "",
    val duration: String = "",
    val deadline: String = "",
    val applyLink: String = ""
)
