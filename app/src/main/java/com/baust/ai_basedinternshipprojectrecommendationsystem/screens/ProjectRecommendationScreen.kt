package com.baust.ai_basedinternshipprojectrecommendationsystem.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.baust.ai_basedinternshipprojectrecommendationsystem.model.ProjectIdea
import com.baust.ai_basedinternshipprojectrecommendationsystem.navigation.Screen
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectRecommendationScreen(navController: NavController) {
    val db = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()
    val userId = auth.currentUser?.uid ?: ""

    var userSkills by remember { mutableStateOf<List<String>>(emptyList()) }
    var recommendedProjects by remember { mutableStateOf<List<Pair<ProjectIdea, Int>>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(userId) {
        if (userId.isNotEmpty()) {
            db.collection("users").document(userId).get().addOnSuccessListener { userDoc ->
                @Suppress("UNCHECKED_CAST")
                userSkills = (userDoc.get("skills") as? List<String>) ?: emptyList()

                db.collection("projects").get().addOnSuccessListener { querySnapshot ->
                    val allProjects = querySnapshot.toObjects(ProjectIdea::class.java)
                    
                    // Implementing Matching Logic: (Common Skills / Total Required Skills) * 100
                    val recommendations = allProjects.map { project ->
                        val commonSkills = project.technologies.filter { tech ->
                            userSkills.any { skill -> skill.equals(tech, ignoreCase = true) }
                        }.size
                        val totalRequired = project.technologies.size
                        val matchPercentage = if (totalRequired > 0) (commonSkills * 100) / totalRequired else 0
                        project to matchPercentage
                    }.filter { it.second > 0 }.sortedByDescending { it.second }

                    recommendedProjects = recommendations
                    isLoading = false
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Project Recommendations", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF6366F1))
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding).background(Color(0xFFF8FAFF))) {
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { 
                    CircularProgressIndicator(color = Color(0xFF6366F1)) 
                }
            } else if (recommendedProjects.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No matching projects found for your skills.", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp), 
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item { 
                        Text(
                            "Based on your Skill Set", 
                            fontWeight = FontWeight.Bold, 
                            fontSize = 16.sp, 
                            color = Color(0xFF1E293B), 
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) 
                    }
                    items(recommendedProjects) { (project, match) ->
                        ProjectMatchCard(project, match) {
                            navController.navigate(Screen.ProjectDetails.createRoute(project.id))
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProjectMatchCard(project: ProjectIdea, match: Int, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF6366F1).copy(alpha = 0.1f)), 
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Lightbulb, null, tint = Color(0xFF6366F1), modifier = Modifier.size(26.dp))
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(project.title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                    Text(project.category, fontSize = 12.sp, color = Color(0xFF6366F1), fontWeight = FontWeight.Bold)
                }

                // Match Score Indicator (Circular)
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(55.dp)) {
                    val color = if (match >= 80) Color(0xFF10B981) else if (match >= 50) Color(0xFFF59E0B) else Color(0xFFEF4444)
                    Canvas(modifier = Modifier.size(45.dp)) {
                        drawArc(
                            color = color.copy(alpha = 0.1f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = color,
                            startAngle = -90f,
                            sweepAngle = (match * 3.6f),
                            useCenter = false,
                            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Text(text = "$match%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = color)
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = project.description, 
                fontSize = 14.sp, 
                color = Color.Gray, 
                maxLines = 2, 
                overflow = TextOverflow.Ellipsis
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            FlowRow(
                modifier = Modifier.fillMaxWidth(), 
                horizontalArrangement = Arrangement.spacedBy(8.dp), 
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                project.technologies.take(3).forEach { tech ->
                    Surface(
                        color = Color(0xFFF1F5F9),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = tech, 
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            fontSize = 11.sp,
                            color = Color(0xFF475569)
                        )
                    }
                }
                
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            when(project.difficulty.lowercase()) {
                                "easy" -> Color(0xFFDCFCE7)
                                "hard" -> Color(0xFFFEE2E2)
                                else -> Color(0xFFFEF9C3)
                            }
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = project.difficulty, 
                        color = when(project.difficulty.lowercase()) {
                            "easy" -> Color(0xFF166534)
                            "hard" -> Color(0xFF991B1B)
                            else -> Color(0xFF854D0E)
                        }, 
                        fontSize = 11.sp, 
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
