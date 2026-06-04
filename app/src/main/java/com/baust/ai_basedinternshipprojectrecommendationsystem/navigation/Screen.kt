package com.baust.ai_basedinternshipprojectrecommendationsystem.navigation

sealed class Screen(val route: String) {
    // Auth & Common
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Signup : Screen("signup")

    // Student Side
    object StudentDashboard : Screen("student_dashboard")
    object Profile : Screen("profile")
    object SkillSelection : Screen("skill_selection")
    object InterestSelection : Screen("interest_selection")
    object InternshipRecommendation : Screen("internship_recommendation")
    object ProjectRecommendation : Screen("project_recommendation")
    object SkillImprovement : Screen("skill_improvement")
    object SavedRecommendation : Screen("saved_recommendation")
    object InternshipDetails : Screen("internship_details/{id}") {
        fun createRoute(id: String) = "internship_details/$id"
    }
    object ProjectDetails : Screen("project_details/{id}") {
        fun createRoute(id: String) = "project_details/$id"
    }
    object Feedback : Screen("feedback")

    // Admin Side
    object AdminDashboard : Screen("admin_dashboard")
    object AddInternship : Screen("add_internship")
    object InternshipManage : Screen("internship_manage")
    object EditInternship : Screen("edit_internship/{id}") {
        fun createRoute(id: String) = "edit_internship/$id"
    }
    object AddProject : Screen("add_project")
    object ProjectManage : Screen("project_manage")
    object EditProject : Screen("edit_project/{id}") {
        fun createRoute(id: String) = "edit_project/$id"
    }
    object ViewUsers : Screen("view_users")
    object UserDetails : Screen("user_details/{id}") {
        fun createRoute(id: String) = "user_details/$id"
    }
    object ViewFeedback : Screen("view_feedback")
    object AdminProfile : Screen("admin_profile")
}
