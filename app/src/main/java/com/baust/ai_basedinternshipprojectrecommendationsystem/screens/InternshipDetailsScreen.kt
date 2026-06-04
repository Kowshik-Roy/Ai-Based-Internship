package com.baust.ai_basedinternshipprojectrecommendationsystem.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.baust.ai_basedinternshipprojectrecommendationsystem.model.Internship
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InternshipDetailsScreen(navController: NavController, internshipId: String) {
    val db = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()
    val userId = auth.currentUser?.uid ?: ""
    val context = LocalContext.current

    var internship by remember { mutableStateOf<Internship?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var isSaved by remember { mutableStateOf(false) }

    LaunchedEffect(internshipId) {
        db.collection("internships").document(internshipId).get()
            .addOnSuccessListener { doc ->
                internship = doc.toObject(Internship::class.java)
                isLoading = false
            }
        
        if (userId.isNotEmpty()) {
            db.collection("users").document(userId).collection("saved").document(internshipId).get()
                .addOnSuccessListener { doc ->
                    isSaved = doc.exists()
                }
        }
    }

    Scaffold(
        containerColor = Color(0xFFF8FAFF),
        topBar = {
            TopAppBar(
                title = { Text("Details", fontWeight = FontWeight.Bold, color = Color(0xFF1E293B)) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF1E293B))
                    }
                },
                actions = {
                    IconButton(onClick = {
                        if (userId.isEmpty()) return@IconButton
                        val savedRef = db.collection("users").document(userId).collection("saved").document(internshipId)
                        if (isSaved) {
                            savedRef.delete().addOnSuccessListener { 
                                isSaved = false 
                                Toast.makeText(context, "Removed from saved", Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            internship?.let {
                                val data = hashMapOf(
                                    "id" to it.id,
                                    "title" to it.title,
                                    "company" to it.company,
                                    "type" to "internship",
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
        } else if (internship == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Internship details not available.")
            }
        } else {
            val item = internship!!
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
                                .background(Color(0xFF6366F1).copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Business, contentDescription = null, tint = Color(0xFF6366F1), modifier = Modifier.size(36.dp))
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(text = item.title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                        Text(text = item.company, fontSize = 16.sp, color = Color(0xFF6366F1), fontWeight = FontWeight.SemiBold)
                        
                        Spacer(modifier = Modifier.height(20.dp))
                        
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            DetailBadge(Icons.Default.LocationOn, item.location.ifEmpty { "Remote" })
                            DetailBadge(Icons.Default.Schedule, item.duration.ifEmpty { "Full Time" })
                        }
                    }
                }

                // Info Sections
                InfoSection("Description", item.description)
                
                InfoSection("Requirements", "")
                Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                    item.requirements.forEach { req ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF6366F1)))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(text = req, fontSize = 14.sp, color = Color(0xFF475569))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        if (item.applyLink.startsWith("http")) {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(item.applyLink))
                            context.startActivity(intent)
                        } else {
                            Toast.makeText(context, "Redirecting to Application Portal...", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1))
                ) {
                    Text("Apply Now", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
fun DetailBadge(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = text, fontSize = 13.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun InfoSection(title: String, content: String) {
    Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)) {
        Text(text = title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
        if (content.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = content, fontSize = 14.sp, color = Color(0xFF475569), lineHeight = 22.sp)
        }
    }
}
