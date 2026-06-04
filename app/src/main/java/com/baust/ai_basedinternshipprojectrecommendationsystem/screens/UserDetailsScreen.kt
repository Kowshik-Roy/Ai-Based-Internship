package com.baust.ai_basedinternshipprojectrecommendationsystem.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.baust.ai_basedinternshipprojectrecommendationsystem.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun UserDetailsScreen(navController: NavController, userId: String) {
    val db = FirebaseFirestore.getInstance()
    val context = LocalContext.current
    
    var userProfile by remember { mutableStateOf<UserProfile?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(userId) {
        db.collection("users").document(userId).get()
            .addOnSuccessListener { doc ->
                userProfile = doc.toObject(UserProfile::class.java)
                isLoading = false
            }
            .addOnFailureListener {
                isLoading = false
                Toast.makeText(context, "Failed to load user details", Toast.LENGTH_SHORT).show()
            }
    }

    // Main Content Area
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF1F5F9))
    ) {
        // Header
        Surface(color = Color.White, shadowElevation = 1.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.Gray)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("User Details", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
            }
        }

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF6366F1))
            }
        } else if (userProfile == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("User not found")
            }
        } else {
            val user = userProfile!!
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(0.9f),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Avatar
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF1F5F9)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(60.dp), tint = Color(0xFF6366F1))
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(text = user.name, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                        Text(text = user.email, fontSize = 14.sp, color = Color.Gray)
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Surface(
                            color = if (user.role.lowercase() == "admin") Color(0xFFF3E8FF) else Color(0xFFDCFCE7),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = user.role.replaceFirstChar { it.uppercase() },
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (user.role.lowercase() == "admin") Color(0xFF7E22CE) else Color(0xFF166534)
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(32.dp))
                        HorizontalDivider(color = Color(0xFFF1F5F9))
                        Spacer(modifier = Modifier.height(32.dp))
                        
                        // User Info Grid
                        Row(modifier = Modifier.fillMaxWidth()) {
                            UserInfoItem("Department", user.department.ifEmpty { "N/A" }, modifier = Modifier.weight(1f))
                            UserInfoItem("CGPA", user.cgpa.ifEmpty { "N/A" }, modifier = Modifier.weight(1f))
                        }
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Row(modifier = Modifier.fillMaxWidth()) {
                            UserInfoItem("Semester", user.semester.ifEmpty { "N/A" }, modifier = Modifier.weight(1f))
                            UserInfoItem("Joined On", "10 May 2024", modifier = Modifier.weight(1f))
                        }
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        UserInfoItem("Skills", user.skills.joinToString(", ").ifEmpty { "None" }, isFullWidth = true)
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        UserInfoItem("Interests", user.interests.joinToString(", ").ifEmpty { "None" }, isFullWidth = true)
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        UserInfoItem("Career Goal", user.careerGoal.ifEmpty { "Not specified" }, isFullWidth = true)
                    }
                }
            }
        }
    }
}

@Composable
fun UserInfoItem(label: String, value: String, modifier: Modifier = Modifier, isFullWidth: Boolean = false) {
    Column(modifier = if (isFullWidth) Modifier.fillMaxWidth() else modifier) {
        Text(text = label, fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = value, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
    }
}
