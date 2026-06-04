package com.baust.ai_basedinternshipprojectrecommendationsystem.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.baust.ai_basedinternshipprojectrecommendationsystem.model.ProjectIdea
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectDetailsScreen(navController: NavController, projectId: String) {
    val db = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()
    val userId = auth.currentUser?.uid ?: ""
    val context = LocalContext.current

    var project by remember { mutableStateOf<ProjectIdea?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var isSaved by remember { mutableStateOf(false) }

    LaunchedEffect(projectId) {
        db.collection("projects").document(projectId).get()
            .addOnSuccessListener { doc ->
                project = doc.toObject(ProjectIdea::class.java)
                isLoading = false
            }
        
        if (userId.isNotEmpty()) {
            db.collection("users").document(userId).collection("saved").document(projectId).get()
                .addOnSuccessListener { doc ->
                    isSaved = doc.exists()
                }
        }
    }

    Scaffold(
        containerColor = Color(0xFFF8FAFF),
        topBar = {
            TopAppBar(
                title = { Text("Project Idea", fontWeight = FontWeight.Bold, color = Color(0xFF1E293B)) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF1E293B))
                    }
                },
                actions = {
                    IconButton(onClick = {
                        if (userId.isEmpty()) return@IconButton
                        val savedRef = db.collection("users").document(userId).collection("saved").document(projectId)
                        if (isSaved) {
                            savedRef.delete().addOnSuccessListener { 
                                isSaved = false 
                                Toast.makeText(context, "Removed from saved", Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            project?.let {
                                val data = hashMapOf(
                                    "id" to it.id,
                                    "title" to it.title,
                                    "category" to it.category,
                                    "type" to "project",
                                    "savedAt" to System.currentTimeMillis()
                                )
                                savedRef.set(data).addOnSuccessListener { 
                                    isSaved = true 
                                    Toast.makeText(context, "Saved Successfully", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    }) {
                        Icon(
                            imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Save",
                            tint = if (isSaved) Color(0xFF6366F1) else Color(0xFF1E293B)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF6366F1))
            }
        } else if (project == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Project not found.")
            }
        } else {
            val item = project!!
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header Card
                Card(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(70.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFF59E0B).copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Lightbulb, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(36.dp))
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(text = item.title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                        Text(text = item.category, fontSize = 16.sp, color = Color(0xFFF59E0B), fontWeight = FontWeight.SemiBold)
                        
                        Spacer(modifier = Modifier.height(20.dp))
                        
                        Surface(
                            color = when(item.difficulty.lowercase()) {
                                "easy" -> Color(0xFFDCFCE7)
                                "hard" -> Color(0xFFFEE2E2)
                                else -> Color(0xFFFEF9C3)
                            },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "Difficulty: ${item.difficulty}",
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = when(item.difficulty.lowercase()) {
                                    "easy" -> Color(0xFF166534)
                                    "hard" -> Color(0xFF991B1B)
                                    else -> Color(0xFF854D0E)
                                }
                            )
                        }
                    }
                }

                // Info Sections
                InfoSection("Project Overview", item.description)
                
                InfoSection("Technologies", "")
                Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                    item.technologies.forEach { tech ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF6366F1)))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(text = tech, fontSize = 14.sp, color = Color(0xFF475569))
                        }
                    }
                }

                InfoSection("Expected Outcome", item.expectedOutcome)

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        Toast.makeText(context, "Project materials will be sent to your email.", Toast.LENGTH_LONG).show()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1))
                ) {
                    Text("Get Started", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}
