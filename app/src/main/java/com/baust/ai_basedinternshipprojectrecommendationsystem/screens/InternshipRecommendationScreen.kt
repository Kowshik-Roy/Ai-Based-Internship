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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.baust.ai_basedinternshipprojectrecommendationsystem.model.Internship
import com.baust.ai_basedinternshipprojectrecommendationsystem.navigation.Screen
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InternshipRecommendationScreen(navController: NavController) {
    val db = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()
    val userId = auth.currentUser?.uid ?: ""

    var userSkills by remember { mutableStateOf<List<String>>(emptyList()) }
    var userInterests by remember { mutableStateOf<List<String>>(emptyList()) }
    var recommendedInternships by remember { mutableStateOf<List<Pair<Internship, Int>>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(userId) {
        if (userId.isNotEmpty()) {
            db.collection("users").document(userId).get().addOnSuccessListener { userDoc ->
                @Suppress("UNCHECKED_CAST")
                userSkills = (userDoc.get("skills") as? List<String>) ?: emptyList()
                @Suppress("UNCHECKED_CAST")
                userInterests = (userDoc.get("interests") as? List<String>) ?: emptyList()

                db.collection("internships").get().addOnSuccessListener { querySnapshot ->
                    val allInternships = querySnapshot.toObjects(Internship::class.java)
                    
                    val recommendations = allInternships.map { internship ->
                        // 1. Skill Match Score
                        val matchingSkills = internship.requirements.filter { req ->
                            userSkills.any { skill -> skill.equals(req, ignoreCase = true) }
                        }.size
                        val totalRequired = internship.requirements.size
                        val skillScore = if (totalRequired > 0) (matchingSkills * 100) / totalRequired else 0
                        
                        // 2. Domain Match Score
                        val domainMatch = if (userInterests.any { it.equals(internship.domain, ignoreCase = true) || it.contains(internship.domain, ignoreCase = true) }) 100 else 0
                        
                        // 3. AI Weighted Average (as per System Design Logic)
                        val totalMatchPercentage = (skillScore + domainMatch) / 2
                        
                        internship to totalMatchPercentage
                    }.filter { it.second > 10 } // Filter out very low matches
                    .sortedByDescending { it.second }

                    recommendedInternships = recommendations
                    isLoading = false
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Internship Matches", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF3B82F6))
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF8FAFF))
        ) {
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF3B82F6))
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(
                            "Smart Recommendations for You",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color(0xFF1E293B),
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                    items(recommendedInternships) { (internship, match) ->
                        MatchInternshipCard(internship, match) {
                            navController.navigate(Screen.InternshipDetails.createRoute(internship.id))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MatchInternshipCard(internship: Internship, match: Int, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF3B82F6).copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Business, contentDescription = null, tint = Color(0xFF3B82F6))
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = internship.title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                    Text(text = internship.company, fontSize = 14.sp, color = Color(0xFF64748B))
                }

                // AI Match Score Circle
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
                text = "Skills: " + internship.requirements.joinToString(", "),
                fontSize = 13.sp,
                color = Color(0xFF64748B),
                fontWeight = FontWeight.Medium
            )
        }
    }
}
