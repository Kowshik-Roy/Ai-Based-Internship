package com.baust.ai_basedinternshipprojectrecommendationsystem.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.baust.ai_basedinternshipprojectrecommendationsystem.screens.*

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.Splash.route) {
        // Common
        composable(Screen.Splash.route) { SplashScreen(navController) }
        composable(Screen.Login.route) { LoginScreen(navController) }
        composable(Screen.Signup.route) { SignupScreen(navController) }

        // Student Side
        composable(Screen.StudentDashboard.route) { StudentDashboardScreen(navController) }
        composable(Screen.Profile.route) { ProfileScreen(navController) }
        composable(Screen.SkillSelection.route) { SkillSelectionScreen(navController) }
        composable(Screen.InterestSelection.route) { InterestSelectionScreen(navController) }
        composable(Screen.InternshipRecommendation.route) { InternshipRecommendationScreen(navController) }
        composable(Screen.ProjectRecommendation.route) { ProjectRecommendationScreen(navController) }
        composable(Screen.SkillImprovement.route) { SkillImprovementScreen(navController) }
        composable(Screen.SavedRecommendation.route) { SavedRecommendationScreen(navController) }
        composable(Screen.Feedback.route) { FeedbackScreen(navController) }
        
        composable(
            route = Screen.InternshipDetails.route,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id") ?: ""
            InternshipDetailsScreen(navController, id)
        }
        
        composable(
            route = Screen.ProjectDetails.route,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id") ?: ""
            ProjectDetailsScreen(navController, id)
        }

        // Admin Side
        composable(Screen.AdminDashboard.route) { AdminDashboardScreen(navController) }
        composable(Screen.AddInternship.route) { AddInternshipScreen(navController) }
        composable(Screen.InternshipManage.route) { InternshipManageScreen(navController) }
        composable(
            route = Screen.EditInternship.route,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id") ?: ""
            EditInternshipScreen(navController, id)
        }
        
        composable(Screen.AddProject.route) { AddProjectScreen(navController) }
        composable(Screen.ProjectManage.route) { ProjectManageScreen(navController) }
        composable(
            route = Screen.EditProject.route,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id") ?: ""
            EditProjectScreen(navController, id)
        }
        
        composable(Screen.ViewUsers.route) { ViewUsersScreen(navController) }
        composable(
            route = Screen.UserDetails.route,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id") ?: ""
            UserDetailsScreen(navController, id)
        }
        
        composable(Screen.ViewFeedback.route) { ViewFeedbackScreen(navController) }
        composable(Screen.AdminProfile.route) { AdminProfileScreen(navController) }
    }
}
