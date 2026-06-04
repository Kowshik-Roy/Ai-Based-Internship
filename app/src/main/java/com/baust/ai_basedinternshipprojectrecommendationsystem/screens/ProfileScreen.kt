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
import com.baust.ai_basedinternshipprojectrecommendationsystem.navigation.Screen
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController) {
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()
    val user = auth.currentUser
    val userId = user?.uid ?: ""
    val context = LocalContext.current

    var fullName by remember { mutableStateOf(user?.displayName ?: "") }
    var email by remember { mutableStateOf(user?.email ?: "") }
    var department by remember { mutableStateOf("") }
    var cgpa by remember { mutableStateOf("") }
    var semester by remember { mutableStateOf("") }
    var careerGoal by remember { mutableStateOf("") }
    var preferredDomain by remember { mutableStateOf("") }
    var skills by remember { mutableStateOf(listOf<String>()) }
    
    var isEditing by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(userId) {
        if (userId.isNotEmpty()) {
            db.collection("users").document(userId).get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        fullName = document.getString("name") ?: user?.displayName ?: ""
                        email = document.getString("email") ?: user?.email ?: ""
                        department = document.getString("department") ?: ""
                        cgpa = document.getString("cgpa") ?: ""
                        semester = document.getString("semester") ?: ""
                        careerGoal = document.getString("careerGoal") ?: ""
                        preferredDomain = document.getString("preferredDomain") ?: ""
                        @Suppress("UNCHECKED_CAST")
                        skills = document.get("skills") as? List<String> ?: emptyList()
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
                title = { Text("My Profile", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        if (isEditing) {
                            val updatedData = hashMapOf(
                                "name" to fullName,
                                "email" to email,
                                "department" to department,
                                "cgpa" to cgpa,
                                "semester" to semester,
                                "careerGoal" to careerGoal,
                                "preferredDomain" to preferredDomain
                            )
                            db.collection("users").document(userId).set(updatedData, SetOptions.merge())
                                .addOnSuccessListener {
                                    isEditing = false
                                    Toast.makeText(context, "Profile Updated", Toast.LENGTH_SHORT).show()
                                }
                                .addOnFailureListener { e ->
                                    Toast.makeText(context, "Update Failed: ${e.message}", Toast.LENGTH_SHORT).show()
                                }
                        } else {
                            isEditing = true
                        }
                    }) {
                        Icon(
                            imageVector = if (isEditing) Icons.Default.Save else Icons.Default.Edit,
                            contentDescription = null,
                            tint = Color(0xFF6366F1)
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
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(32.dp))
                
                // 3D Style Profile Initial
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF6366F1)),
                    contentAlignment = Alignment.Center
                ) {
                    val initial = if (fullName.isNotEmpty()) fullName[0].toString().uppercase() else "U"
                    Text(text = initial, fontSize = 44.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
                
                Spacer(modifier = Modifier.height(32.dp))

                if (isEditing) {
                    ProfileEditField(Icons.Default.Person, "Full Name", fullName) { fullName = it }
                    ProfileEditField(Icons.Default.Email, "Email", email, enabled = false) { email = it }
                    ProfileEditField(Icons.Default.School, "Department", department) { department = it }
                    ProfileEditField(Icons.Default.BarChart, "CGPA", cgpa) { cgpa = it }
                    ProfileEditField(Icons.Default.CalendarToday, "Semester", semester) { semester = it }
                    ProfileEditField(Icons.Default.Flag, "Career Goal", careerGoal) { careerGoal = it }
                    ProfileEditField(Icons.Default.Category, "Preferred Domain", preferredDomain) { preferredDomain = it }
                } else {
                    ProfileInfoRow(Icons.Default.Person, "Full Name", fullName.ifEmpty { "Not Set" })
                    ProfileInfoRow(Icons.Default.Email, "Email", email.ifEmpty { "Not Set" })
                    ProfileInfoRow(Icons.Default.School, "Department", department.ifEmpty { "Not Set" })
                    ProfileInfoRow(Icons.Default.BarChart, "CGPA", cgpa.ifEmpty { "Not Set" })
                    ProfileInfoRow(Icons.Default.CalendarToday, "Semester", semester.ifEmpty { "Not Set" })
                    ProfileInfoRow(Icons.Default.Flag, "Career Goal", careerGoal.ifEmpty { "Not Set" })
                    ProfileInfoRow(Icons.Default.Category, "Preferred Domain", preferredDomain.ifEmpty { "Not Set" })
                    ProfileInfoRow(Icons.Default.Code, "My Skills", skills.joinToString(", ").ifEmpty { "No skills added" })
                }
                
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
fun ProfileInfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color(0xFF6366F1).copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp), tint = Color(0xFF6366F1))
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(text = label, fontSize = 12.sp, color = Color.Gray)
            Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
        }
    }
}

@Composable
fun ProfileEditField(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String, enabled: Boolean = true, onValueChange: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = Color(0xFF6366F1), modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.Black, unfocusedTextColor = Color.Black)
        )
    }
}
