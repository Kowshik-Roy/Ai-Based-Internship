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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditInternshipScreen(navController: NavController, internshipId: String) {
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
    
    var isLoading by remember { mutableStateOf(true) }
    var isUpdating by remember { mutableStateOf(false) }

    LaunchedEffect(internshipId) {
        db.collection("internships").document(internshipId).get()
            .addOnSuccessListener { doc ->
                val item = doc.toObject(Internship::class.java)
                item?.let {
                    title = it.title
                    company = it.company
                    description = it.description
                    location = it.location
                    deadline = it.deadline
                    applyLink = it.applyLink
                    skills = it.requirements.joinToString(", ")
                }
                isLoading = false
            }
            .addOnFailureListener {
                isLoading = false
                Toast.makeText(context, "Failed to load data", Toast.LENGTH_SHORT).show()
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
                Text("Edit Internship", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
            }
        }

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF6366F1))
            }
        } else {
            // Form
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        AdminFormField("Internship Title", "Enter internship title", title) { title = it }
                        Spacer(modifier = Modifier.height(16.dp))
                        AdminFormField("Company Name", "Enter company name", company) { company = it }
                        Spacer(modifier = Modifier.height(16.dp))
                        AdminFormField("Required Skills", "Enter skills (comma separated)", skills) { skills = it }
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Box(modifier = Modifier.weight(1f)) {
                                AdminFormField("Location", "Remote / On-site", location) { location = it }
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Box(modifier = Modifier.weight(1f)) {
                                AdminFormField("Deadline", "e.g. 30 June 2024", deadline) { deadline = it }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        AdminFormField("Description", "Enter description", description, isLarge = true) { description = it }
                        Spacer(modifier = Modifier.height(16.dp))
                        AdminFormField("Apply Link", "https://...", applyLink) { applyLink = it }

                        Spacer(modifier = Modifier.height(32.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            OutlinedButton(
                                onClick = { navController.popBackStack() },
                                modifier = Modifier.height(50.dp).padding(end = 12.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Cancel", color = Color.Gray)
                            }
                            Button(
                                onClick = {
                                    isUpdating = true
                                    val reqList = skills.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                                    val updates = mapOf(
                                        "title" to title,
                                        "company" to company,
                                        "description" to description,
                                        "location" to location,
                                        "deadline" to deadline,
                                        "applyLink" to applyLink,
                                        "requirements" to reqList
                                    )
                                    db.collection("internships").document(internshipId).update(updates)
                                        .addOnSuccessListener {
                                            isUpdating = false
                                            Toast.makeText(context, "Updated Successfully", Toast.LENGTH_SHORT).show()
                                            navController.popBackStack()
                                        }
                                        .addOnFailureListener {
                                            isUpdating = false
                                            Toast.makeText(context, "Update Failed", Toast.LENGTH_SHORT).show()
                                        }
                                },
                                modifier = Modifier.height(50.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                                enabled = !isUpdating
                            ) {
                                if (isUpdating) CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                                else Text("Update Internship", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
