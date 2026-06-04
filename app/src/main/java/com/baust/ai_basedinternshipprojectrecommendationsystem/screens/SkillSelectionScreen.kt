package com.baust.ai_basedinternshipprojectrecommendationsystem.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

data class SkillItem(
    val name: String,
    val icon: ImageVector,
    val iconColor: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SkillSelectionScreen(navController: NavController) {
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()
    val userId = auth.currentUser?.uid ?: ""
    val context = LocalContext.current

    val skillsList = listOf(
        SkillItem("Kotlin", Icons.Default.Code, Color(0xFF7F52FF)),
        SkillItem("Java", Icons.Default.Code, Color(0xFFE76F00)),
        SkillItem("Python", Icons.Default.Terminal, Color(0xFF3776AB)),
        SkillItem("Firebase", Icons.Default.Storage, Color(0xFFFFCA28)),
        SkillItem("React", Icons.Default.Javascript, Color(0xFF61DAFB)),
        SkillItem("UI/UX Design", Icons.Default.Palette, Color(0xFFF24E1E)),
        SkillItem("Machine Learning", Icons.Default.Psychology, Color(0xFF00B0FF)),
        SkillItem("Data Analysis", Icons.Default.BarChart, Color(0xFF4CAF50))
    )

    var selectedSkills by remember { mutableStateOf(setOf<String>()) }
    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }

    LaunchedEffect(userId) {
        if (userId.isNotEmpty()) {
            db.collection("users").document(userId).get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        @Suppress("UNCHECKED_CAST")
                        val skills = document.get("skills") as? List<String>
                        if (skills != null) {
                            selectedSkills = skills.toSet()
                        }
                    }
                    isLoading = false
                }
                .addOnFailureListener {
                    isLoading = false
                }
        }
    }

    Scaffold(
        containerColor = Color(0xFFF8FAFF),
        topBar = {
            TopAppBar(
                title = { Text("Select Your Skills", fontWeight = FontWeight.Bold, color = Color(0xFF1E293B)) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF1E293B))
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
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Select the skills you know",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                )

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(skillsList) { skill ->
                        val isSelected = selectedSkills.contains(skill.name)
                        SkillSelectionRow(
                            skill = skill,
                            isSelected = isSelected,
                            onToggle = {
                                selectedSkills = if (isSelected) selectedSkills - skill.name else selectedSkills + skill.name
                            }
                        )
                    }
                }

                Button(
                    onClick = {
                        if (userId.isEmpty()) return@Button
                        isSaving = true
                        val data = hashMapOf("skills" to selectedSkills.toList())
                        db.collection("users").document(userId).set(data, SetOptions.merge())
                            .addOnSuccessListener {
                                isSaving = false
                                Toast.makeText(context, "Skills Saved Successfully", Toast.LENGTH_SHORT).show()
                                navController.popBackStack()
                            }
                            .addOnFailureListener { e ->
                                isSaving = false
                                Toast.makeText(context, "Failed to save: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                    enabled = !isSaving
                ) {
                    if (isSaving) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    else Text("Save Skills", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun SkillSelectionRow(
    skill: SkillItem,
    isSelected: Boolean,
    onToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(skill.iconColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = skill.icon,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = skill.iconColor
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = skill.name,
                modifier = Modifier.weight(1f),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF1E293B)
            )
            Checkbox(
                checked = isSelected,
                onCheckedChange = null, // Disable direct click to avoid double toggle
                colors = CheckboxDefaults.colors(checkedColor = Color(0xFF6366F1))
            )
        }
    }
}
