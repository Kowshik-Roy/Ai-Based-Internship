package com.baust.ai_basedinternshipprojectrecommendationsystem.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.baust.ai_basedinternshipprojectrecommendationsystem.navigation.Screen
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

@Composable
fun AdminDashboardScreen(navController: NavController) {
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()

    var totalStudents by remember { mutableIntStateOf(0) }
    var totalInternships by remember { mutableIntStateOf(0) }
    var totalProjects by remember { mutableIntStateOf(0) }
    var totalFeedbacks by remember { mutableIntStateOf(0) }
    var lastStudentName by remember { mutableStateOf("No users yet") }

    LaunchedEffect(Unit) {
        // Real-time listener for Students
        db.collection("users")
            .whereEqualTo("role", "student")
            .addSnapshotListener { snapshot, error ->
                if (error == null && snapshot != null) {
                    totalStudents = snapshot.size()
                    if (!snapshot.isEmpty) {
                        // Assuming you might want to order by a timestamp if you had one, 
                        // otherwise this just takes the last one in the current snapshot
                        lastStudentName = snapshot.documents.lastOrNull()?.getString("name") ?: "New Student"
                    }
                }
            }

        // Real-time listener for Internships
        db.collection("internships").addSnapshotListener { snapshot, _ ->
            if (snapshot != null) totalInternships = snapshot.size()
        }

        // Real-time listener for Projects
        db.collection("projects").addSnapshotListener { snapshot, _ ->
            if (snapshot != null) totalProjects = snapshot.size()
        }

        // Real-time listener for Feedbacks
        db.collection("feedbacks").addSnapshotListener { snapshot, _ ->
            if (snapshot != null) totalFeedbacks = snapshot.size()
        }
    }

    val headerGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF1E293B), Color(0xFF334155))
    )

    Scaffold(
        containerColor = Color(0xFFF1F5F9)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // Header Section
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                    .background(headerGradient)
                    .padding(horizontal = 24.dp, vertical = 32.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "Admin Dashboard", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            Text(text = "Real-time Platform Statistics", fontSize = 14.sp, color = Color.White.copy(alpha = 0.7f))
                        }
                        IconButton(
                            onClick = {
                                auth.signOut()
                                navController.navigate(Screen.Login.route) { popUpTo(0) { inclusive = true } }
                            },
                            modifier = Modifier.clip(CircleShape).background(Color.White.copy(alpha = 0.1f))
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout", tint = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AdminStatCard("Students", totalStudents.toString(), Icons.Default.People, Color(0xFF3B82F6), Modifier.weight(1f))
                        AdminStatCard("Internships", totalInternships.toString(), Icons.Default.BusinessCenter, Color(0xFF10B981), Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AdminStatCard("Projects", totalProjects.toString(), Icons.Default.Lightbulb, Color(0xFFF59E0B), Modifier.weight(1f))
                        AdminStatCard("Feedbacks", totalFeedbacks.toString(), Icons.Default.RateReview, Color(0xFFEC4899), Modifier.weight(1f))
                    }
                }
            }

            // Recent Activity Section
            Text("Recent Activity", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B), modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp))
            
            Card(
                modifier = Modifier.padding(horizontal = 24.dp).fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    ActivityItem("Last Student Joined", lastStudentName, "Recently", Icons.Default.PersonAdd, Color(0xFF3B82F6))
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFF1F5F9))
                    ActivityItem("System Status", "All Services Active", "Online", Icons.Default.CheckCircle, Color(0xFF10B981))
                }
            }

            // Quick Management Actions
            Text("Quick Actions", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B), modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp))

            val managementItems = listOf(
                AdminNavItem("Manage Internships", "Add or Update", Icons.Default.BusinessCenter, Screen.InternshipManage.route, Color(0xFF3B82F6)),
                AdminNavItem("Manage Projects", "Ideas & Details", Icons.Default.Assignment, Screen.ProjectManage.route, Color(0xFF10B981)),
                AdminNavItem("View Users", "Student Directory", Icons.Default.People, Screen.ViewUsers.route, Color(0xFFF59E0B)),
                AdminNavItem("Feedback", "User Reviews", Icons.Default.RateReview, Screen.ViewFeedback.route, Color(0xFFEC4899))
            )

            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                managementItems.chunked(2).forEach { row ->
                    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        row.forEach { item ->
                            AdminNavCard(item, modifier = Modifier.weight(1f)) {
                                navController.navigate(item.route)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminStatCard(label: String, count: String, icon: ImageVector, color: Color, modifier: Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(color.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(count, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(label, color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun ActivityItem(title: String, subtitle: String, time: String, icon: ImageVector, iconColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(iconColor.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            Text(text = subtitle, fontSize = 12.sp, color = Color.Gray)
        }
        Text(text = time, fontSize = 11.sp, color = iconColor, fontWeight = FontWeight.Bold)
    }
}

data class AdminNavItem(val title: String, val subtitle: String, val icon: ImageVector, val route: String, val color: Color)

@Composable
fun AdminNavCard(item: AdminNavItem, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.96f else 1f, label = "")

    Card(
        modifier = modifier.height(130.dp).scale(scale).clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(item.color.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
                Icon(item.icon, contentDescription = null, tint = item.color, modifier = Modifier.size(22.dp))
            }
            Column {
                Text(item.title, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Color.Black)
                Text(item.subtitle, fontSize = 9.sp, color = Color.Gray)
            }
        }
    }
}
