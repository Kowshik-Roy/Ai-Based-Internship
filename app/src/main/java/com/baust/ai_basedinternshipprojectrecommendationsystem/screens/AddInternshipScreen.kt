package com.baust.ai_basedinternshipprojectrecommendationsystem.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.baust.ai_basedinternshipprojectrecommendationsystem.model.Internship
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddInternshipScreen(navController: NavController) {
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()
    val context = LocalContext.current

    var title by remember { mutableStateOf("") }
    var company by remember { mutableStateOf("") }
    var skills by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var deadline by remember { mutableStateOf("") }
    var applyLink by remember { mutableStateOf("") }
    var domain by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("") }
    
    var isLoading by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add New Internship", fontWeight = FontWeight.Bold, color = Color(0xFF1E293B)) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color(0xFF1E293B))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color(0xFFF8FAFF)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    AdminFormField("Internship Title", "e.g. Android Developer Intern", title) { title = it }
                    
                    AdminFormField("Company Name", "e.g. Google, Microsoft", company) { company = it }
                    
                    AdminFormField("Preferred Domain", "e.g. App Development, AI, Web", domain) { domain = it }

                    AdminFormField("Required Skills", "Kotlin, Java, Firebase (comma separated)", skills) { skills = it }
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(modifier = Modifier.weight(1f)) {
                            AdminFormField("Location", "Remote / On-site", location) { location = it }
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            AdminFormField("Duration", "e.g. 3 Months", duration) { duration = it }
                        }
                    }
                    
                    AdminFormField("Deadline", "e.g. 30 June 2024", deadline) { deadline = it }
                    
                    AdminFormField("Description", "Detail about the role and responsibilities...", description, isLarge = true) { description = it }
                    
                    AdminFormField("Apply Link", "https://company.com/careers/job-id", applyLink) { applyLink = it }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (title.isBlank() || company.isBlank() || applyLink.isBlank()) {
                                Toast.makeText(context, "Please fill Title, Company and Apply Link", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            
                            isLoading = true
                            val id = UUID.randomUUID().toString()
                            val internship = Internship(
                                id = id,
                                title = title,
                                company = company,
                                description = description,
                                requirements = skills.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                                location = location,
                                deadline = deadline,
                                applyLink = applyLink,
                                domain = domain,
                                duration = duration
                            )
                            
                            db.collection("internships").document(id).set(internship)
                                .addOnSuccessListener {
                                    isLoading = false
                                    Toast.makeText(context, "Internship Added Successfully!", Toast.LENGTH_SHORT).show()
                                    navController.popBackStack()
                                }
                                .addOnFailureListener { e ->
                                    isLoading = false
                                    Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                                }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Text("Save Internship", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    
                    OutlinedButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Gray),
                        border = null
                    ) {
                        Text("Cancel")
                    }
                }
            }
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
