package com.baust.ai_basedinternshipprojectrecommendationsystem.model

data class UserProfile(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "student",
    val department: String = "",
    val cgpa: String = "",
    val semester: String = "",
    val careerGoal: String = "",
    val preferredDomain: String = "",
    val skills: List<String> = emptyList(),
    val interests: List<String> = emptyList()
)
