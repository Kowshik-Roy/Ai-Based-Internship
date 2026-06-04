package com.baust.ai_basedinternshipprojectrecommendationsystem.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items as listItems
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.baust.ai_basedinternshipprojectrecommendationsystem.model.Internship
import com.baust.ai_basedinternshipprojectrecommendationsystem.model.ProjectIdea
import com.baust.ai_basedinternshipprojectrecommendationsystem.navigation.Screen
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

data class DashboardItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector, 
    val route: String,
    val color: Color
)

@Composable
fun DashboardCard(item: DashboardItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().height(120.dp).clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.Center) {
            Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(item.color.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
                Icon(item.icon, null, modifier = Modifier.size(20.dp), tint = item.color)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(item.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1E293B))
            Text(item.subtitle, fontSize = 10.sp, color = Color.Gray)
        }
    }
}

@Composable
fun StudentDashboardScreen(navController: NavController) {
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()
    val user = auth.currentUser
    val userId = user?.uid ?: ""
    val userName = user?.displayName?.split(" ")?.get(0) ?: "User"

    var userSkills by remember { mutableStateOf<List<String>>(emptyList()) }
    var userInterests by remember { mutableStateOf<List<String>>(emptyList()) }
    var recommendedInternships by remember { mutableStateOf<List<Pair<Internship, Int>>>(emptyList()) }
    var recommendedProjects by remember { mutableStateOf<List<Pair<ProjectIdea, Int>>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(userId) {
        if (userId.isNotEmpty()) {
            db.collection("users").document(userId).get().addOnSuccessListener { userDoc ->
                @Suppress("UNCHECKED_CAST")
                userSkills = (userDoc.get("skills") as? List<String>) ?: emptyList()
                @Suppress("UNCHECKED_CAST")
                userInterests = (userDoc.get("interests") as? List<String>) ?: emptyList()

                // Fetch Internships & Calculate Match
                db.collection("internships").limit(10).get().addOnSuccessListener { internSnapshot ->
                    val allInternships = internSnapshot.toObjects(Internship::class.java)
                    val internRecs = allInternships.map { internship ->
                        val matchingSkills = internship.requirements.count { req ->
                            userSkills.any { skill -> skill.equals(req, ignoreCase = true) }
                        }
                        val skillScore = if (internship.requirements.isNotEmpty()) (matchingSkills * 100) / internship.requirements.size else 0
                        val domainMatch = if (userInterests.any { it.equals(internship.domain, ignoreCase = true) }) 100 else 0
                        val totalMatch = (skillScore + domainMatch) / 2
                        internship to totalMatch
                    }.sortedByDescending { it.second }.take(5)
                    recommendedInternships = internRecs

                    // Fetch Projects & Calculate Match
                    db.collection("projects").limit(10).get().addOnSuccessListener { projSnapshot ->
                        val allProjects = projSnapshot.toObjects(ProjectIdea::class.java)
                        val projRecs = allProjects.map { project ->
                            val commonSkills = project.technologies.count { tech ->
                                userSkills.any { skill -> skill.equals(tech, ignoreCase = true) }
                            }
                            val skillMatch = if (project.technologies.isNotEmpty()) (commonSkills * 100) / project.technologies.size else 0
                            val categoryMatch = if (userInterests.any { it.equals(project.category, ignoreCase = true) }) 100 else 0
                            val totalMatch = (skillMatch + categoryMatch) / 2
                            project to totalMatch
                        }.sortedByDescending { it.second }.take(5)
                        recommendedProjects = projRecs
                        isLoading = false
                    }
                }
            }
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
                NavigationBarItem(icon = { Icon(Icons.Default.Home, null) }, label = { Text("Home") }, selected = true, onClick = {})
                NavigationBarItem(icon = { Icon(Icons.Default.Search, null) }, label = { Text("Search") }, selected = false, onClick = { })
                NavigationBarItem(icon = { Icon(Icons.Default.Bookmark, null) }, label = { Text("Saved") }, selected = false, onClick = { navController.navigate(Screen.SavedRecommendation.route) })
                NavigationBarItem(icon = { Icon(Icons.Default.Person, null) }, label = { Text("Profile") }, selected = false, onClick = { navController.navigate(Screen.Profile.route) })
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF8FAFF))
                .verticalScroll(rememberScrollState())
        ) {
            // Dashboard Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                    .background(Color(0xFF6366F1))
                    .padding(horizontal = 24.dp, vertical = 32.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Hello, $userName! 👋", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text("Best opportunities based on your skills", fontSize = 14.sp, color = Color.White.copy(alpha = 0.8f))
                        }
                        IconButton(onClick = {
                            auth.signOut()
                            navController.navigate(Screen.Login.route) { popUpTo(0) { inclusive = true } }
                        }, modifier = Modifier.clip(CircleShape).background(Color.White.copy(alpha = 0.2f))) {
                            Icon(Icons.AutoMirrored.Filled.Logout, null, tint = Color.White)
                        }
                    }
                }
            }

            // Quick Actions
            val dashboardItems = listOf(
                DashboardItem("My Profile", "Update Info", Icons.Default.AccountCircle, Screen.Profile.route, Color(0xFF3B82F6)),
                DashboardItem("My Skills", "Add Skills", Icons.Default.Psychology, Screen.SkillSelection.route, Color(0xFF10B981)),
                DashboardItem("Internships", "AI Match", Icons.Default.Work, Screen.InternshipRecommendation.route, Color(0xFFF59E0B)),
                DashboardItem("Projects", "Top Ideas", Icons.Default.Lightbulb, Screen.ProjectRecommendation.route, Color(0xFF06B6D4))
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.height(280.dp).padding(20.dp)
            ) {
                gridItems(dashboardItems) { item: DashboardItem ->
                    DashboardCard(item) { navController.navigate(item.route) }
                }
            }

            // Recommended Internships
            SectionHeader("Recommended Internships") {
                navController.navigate(Screen.InternshipRecommendation.route)
            }
            
            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF6366F1))
                }
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listItems(recommendedInternships) { pair: Pair<Internship, Int> ->
                        val (intern, match) = pair
                        MiniMatchCard(intern.title, intern.company, match, Color(0xFF3B82F6)) {
                            navController.navigate(Screen.InternshipDetails.createRoute(intern.id))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Recommended Projects
            SectionHeader("Recommended Projects") {
                navController.navigate(Screen.ProjectRecommendation.route)
            }

            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF10B981))
                }
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listItems(recommendedProjects) { pair: Pair<ProjectIdea, Int> ->
                        val (project, match) = pair
                        MiniMatchCard(project.title, project.category, match, Color(0xFF10B981)) {
                            navController.navigate(Screen.ProjectDetails.createRoute(project.id))
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun SectionHeader(title: String, onSeeAll: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
        TextButton(onClick = onSeeAll) {
            Text("See All", color = Color(0xFF6366F1))
        }
    }
}

@Composable
fun MiniMatchCard(title: String, subtitle: String, match: Int, color: Color, onClick: () -> Unit) {
    Card(
        modifier = Modifier.width(260.dp).clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = Color(0xFF1E293B))
                Text(subtitle, fontSize = 12.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            
            Spacer(modifier = Modifier.width(12.dp))

            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(50.dp)) {
                Canvas(modifier = Modifier.size(40.dp)) {
                    drawArc(
                        color = color.copy(alpha = 0.1f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 4.dp.toPx())
                    )
                    drawArc(
                        color = color,
                        startAngle = -90f,
                        sweepAngle = match * 3.6f,
                        useCenter = false,
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Text("$match%", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = color)
            }
        }
    }
}
