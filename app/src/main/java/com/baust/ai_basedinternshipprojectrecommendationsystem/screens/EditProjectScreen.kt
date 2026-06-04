package com.baust.ai_basedinternshipprojectrecommendationsystem.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.baust.ai_basedinternshipprojectrecommendationsystem.model.ProjectIdea
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProjectScreen(navController: NavController, projectId: String) {
    val db = FirebaseFirestore.getInstance()
    val context = LocalContext.current

    var title by remember { mutableStateOf("") }
    var domain by remember { mutableStateOf("") }
    var difficulty by remember { mutableStateOf("") }
    var technologies by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var expectedOutcome by remember { mutableStateOf("") }
    
    var isLoading by remember { mutableStateOf(true) }
    var isUpdating by remember { mutableStateOf(false) }

    val difficulties = listOf("Beginner", "Intermediate", "Advanced")
    var expanded by remember { mutableStateOf(false) }

    LaunchedEffect(projectId) {
        db.collection("projects").document(projectId).get()
            .addOnSuccessListener { doc ->
                val item = doc.toObject(ProjectIdea::class.java)
                item?.let {
                    title = it.title
                    domain = it.category
                    difficulty = it.difficulty
                    technologies = it.technologies.joinToString(", ")
                    description = it.description
                    expectedOutcome = it.expectedOutcome
                }
                isLoading = false
            }
            .addOnFailureListener {
                isLoading = false
                Toast.makeText(context, "Failed to load project", Toast.LENGTH_SHORT).show()
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Project Idea") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Project Title") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = domain, onValueChange = { domain = it }, label = { Text("Domain") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = difficulty,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Difficulty Level") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        difficulties.forEach { level ->
                            DropdownMenuItem(
                                text = { Text(level) },
                                onClick = {
                                    difficulty = level
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = technologies, onValueChange = { technologies = it }, label = { Text("Technologies (Comma separated)") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = expectedOutcome, onValueChange = { expectedOutcome = it }, label = { Text("Expected Outcome") }, modifier = Modifier.fillMaxWidth(), minLines = 2)

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        isUpdating = true
                        val techList = technologies.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                        val updates = mapOf(
                            "title" to title,
                            "category" to domain,
                            "difficulty" to difficulty,
                            "technologies" to techList,
                            "description" to description,
                            "expectedOutcome" to expectedOutcome
                        )
                        db.collection("projects").document(projectId).update(updates)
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
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isUpdating
                ) {
                    if (isUpdating) CircularProgressIndicator(modifier = Modifier.size(24.dp)) else Text("Update Project Idea")
                }
            }
        }
    }
}
