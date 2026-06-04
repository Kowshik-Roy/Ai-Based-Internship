package com.baust.ai_basedinternshipprojectrecommendationsystem.viewmodel

import androidx.lifecycle.ViewModel
import com.baust.ai_basedinternshipprojectrecommendationsystem.model.Internship
import com.baust.ai_basedinternshipprojectrecommendationsystem.model.ProjectIdea
import com.baust.ai_basedinternshipprojectrecommendationsystem.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class RecommendationViewModel : ViewModel() {

    private val _recommendedInternships = MutableStateFlow<List<Pair<Internship, Int>>>(emptyList())
    val recommendedInternships: StateFlow<List<Pair<Internship, Int>>> = _recommendedInternships

    private val _recommendedProjects = MutableStateFlow<List<Pair<ProjectIdea, Int>>>(emptyList())
    val recommendedProjects: StateFlow<List<Pair<ProjectIdea, Int>>> = _recommendedProjects

    fun recommendInternships(userProfile: UserProfile, allInternships: List<Internship>) {
        val recommendations = allInternships.map { internship ->
            val matchPercentage = calculateMatch(userProfile.skills, internship.requirements)
            internship to matchPercentage
        }.filter { it.second > 0 }
            .sortedByDescending { it.second }
        
        _recommendedInternships.value = recommendations
    }

    fun recommendProjects(userProfile: UserProfile, allProjects: List<ProjectIdea>) {
        val recommendations = allProjects.map { project ->
            val matchPercentage = calculateMatch(userProfile.skills, project.technologies)
            project to matchPercentage
        }.filter { it.second > 0 }
            .sortedByDescending { it.second }
        
        _recommendedProjects.value = recommendations
    }

    private fun calculateMatch(userSkills: List<String>, requiredSkills: List<String>): Int {
        if (requiredSkills.isEmpty()) return 0
        val matches = userSkills.filter { userSkill -> 
            requiredSkills.any { reqSkill -> reqSkill.equals(userSkill, ignoreCase = true) }
        }.size
        return (matches.toDouble() / requiredSkills.size * 100).toInt()
    }
}
