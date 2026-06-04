package com.baust.ai_basedinternshipprojectrecommendationsystem.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.Logout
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
import com.baust.ai_basedinternshipprojectrecommendationsystem.navigation.Screen
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewFeedbackScreen(navController: NavController) {
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()
    val context = LocalContext.current
    
    var feedbacks by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        db.collection("feedbacks").orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .get().addOnSuccessListener { snapshot ->
                feedbacks = snapshot.documents.map { it.data?.plus("id" to it.id) ?: emptyMap() }
                isLoading = false
            }
            .addOnFailureListener {
                isLoading = false
                Toast.makeText(context, "Failed to load feedback", Toast.LENGTH_SHORT).show()
            }
    }

    val filteredList = feedbacks.filter { 
        it["userName"].toString().contains(searchQuery, ignoreCase = true) || 
        it["message"].toString().contains(searchQuery, ignoreCase = true)
    }

    Row(modifier = Modifier.fillMaxSize()) {
        // Dark Sidebar
        Column(
            modifier = Modifier
                .width(240.dp)
                .fillMaxHeight()
                .background(Color(0xFF0F172A))
                .padding(vertical = 24.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text("Admin Panel", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            
            Spacer(modifier = Modifier.height(30.dp))

            SidebarMenuItem("Dashboard", Icons.Default.Dashboard, false) { navController.navigate(Screen.AdminDashboard.route) }
            SidebarMenuItem("Internships", Icons.Default.BusinessCenter, false) { navController.navigate(Screen.InternshipManage.route) }
            SidebarMenuItem("Projects", Icons.AutoMirrored.Filled.Assignment, false) { navController.navigate(Screen.ProjectManage.route) }
            SidebarMenuItem("Users", Icons.Default.People, false) { navController.navigate(Screen.ViewUsers.route) }
            SidebarMenuItem("Feedback", Icons.Default.RateReview, true) { }
            SidebarMenuItem("Reports", Icons.Default.Analytics, false) { }
            SidebarMenuItem("Settings", Icons.Default.Settings, false) { navController.navigate(Screen.AdminProfile.route) }

            Spacer(modifier = Modifier.weight(1f))

            SidebarMenuItem("Logout", Icons.AutoMirrored.Filled.Logout, false) {
                auth.signOut()
                navController.navigate(Screen.Login.route) { popUpTo(0) }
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
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("All Feedback", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                }
            }

            // Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search feedback...", fontSize = 14.sp) },
                    modifier = Modifier.width(300.dp),
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(20.dp), tint = Color.Gray) },
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = Color(0xFFE2E8F0),
                        focusedBorderColor = Color(0xFF6366F1),
                        unfocusedContainerColor = Color.White,
                        focusedContainerColor = Color.White
                    )
                )
                Spacer(modifier = Modifier.width(16.dp))
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("All Ratings", color = Color.Gray, fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = Color.Gray)
                    }
                }
            }

            // Content
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF6366F1))
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(filteredList) { feedback ->
                        AdminFeedbackCard(feedback) {
                            val id = feedback["id"].toString()
                            db.collection("feedbacks").document(id).delete()
                                .addOnSuccessListener {
                                    feedbacks = feedbacks.filter { it["id"] != id }
                                }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminFeedbackCard(feedback: Map<String, Any>, onDelete: () -> Unit) {
    val message = feedback["message"].toString()
    val userName = feedback["userName"].toString()
    val userEmail = feedback["userEmail"]?.toString() ?: "No email provided"
    val rating = (feedback["rating"] as? Long)?.toInt() ?: 0
    val timestamp = (feedback["timestamp"] as? Long) ?: 0L
    
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    val dateStr = sdf.format(Date(timestamp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF1F5F9)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = userName.take(1), fontWeight = FontWeight.Bold, color = Color(0xFF6366F1))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(text = userName, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1E293B))
                            Text(text = userEmail, fontSize = 12.sp, color = Color.Gray)
                        }
                        Text(text = dateStr, fontSize = 12.sp, color = Color.Gray)
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row {
                        repeat(5) { index ->
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = if (index < rating) Color(0xFFF59E0B) else Color(0xFFE2E8F0),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text(
                        text = message,
                        fontSize = 14.sp,
                        color = Color(0xFF475569),
                        lineHeight = 20.sp
                    )
                }
                
                IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}
