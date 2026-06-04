package com.baust.ai_basedinternshipprojectrecommendationsystem.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.baust.ai_basedinternshipprojectrecommendationsystem.navigation.Screen
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun LoginScreen(navController: NavController) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isAdminMode by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()

    val primaryColor = Color(0xFF2563EB)
    val backgroundColor = Color(0xFF0F172A)

    val gso = remember {
        GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken("395026056023-6680e6ka33dtr4titla1ufsp5683boib.apps.googleusercontent.com")
            .requestEmail()
            .build()
    }
    val googleSignInClient = remember { GoogleSignIn.getClient(context, gso) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val task: Task<GoogleSignInAccount> = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)!!
            val idToken = account.idToken
            if (idToken != null) {
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                isLoading = true
                auth.signInWithCredential(credential).addOnCompleteListener { authTask ->
                    if (authTask.isSuccessful) {
                        val firebaseUser = auth.currentUser
                        firebaseUser?.let {
                            db.collection("users").document(it.uid).get()
                                .addOnSuccessListener { document ->
                                    if (!document.exists()) {
                                        val role = if (isAdminMode) "admin" else "student"
                                        val newUser = hashMapOf(
                                            "id" to it.uid,
                                            "name" to (it.displayName ?: "User"),
                                            "email" to (it.email ?: ""),
                                            "role" to role
                                        )
                                        db.collection("users").document(it.uid).set(newUser)
                                            .addOnSuccessListener {
                                                isLoading = false
                                                navController.navigate(if (role == "admin") Screen.AdminDashboard.route else Screen.StudentDashboard.route) {
                                                    popUpTo(Screen.Login.route) { inclusive = true }
                                                }
                                            }
                                    } else {
                                        val role = document.getString("role") ?: "student"
                                        isLoading = false
                                        navController.navigate(if (role == "admin") Screen.AdminDashboard.route else Screen.StudentDashboard.route) {
                                            popUpTo(Screen.Login.route) { inclusive = true }
                                        }
                                    }
                                }
                        }
                    } else {
                        isLoading = false
                        Toast.makeText(context, "Auth Failed", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        } catch (e: ApiException) {
            isLoading = false
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(backgroundColor)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(50.dp))

            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.BusinessCenter, null, tint = primaryColor, modifier = Modifier.size(40.dp))
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = if (isAdminMode) "Admin Portal" else "Welcome Back",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(40.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        placeholder = { Text("Email Address") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedBorderColor = primaryColor,
                            unfocusedBorderColor = Color.LightGray
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        placeholder = { Text("Password") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedBorderColor = primaryColor,
                            unfocusedBorderColor = Color.LightGray
                        ),
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility, null, tint = Color.Gray)
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            if (email.isNotEmpty() && password.isNotEmpty()) {
                                isLoading = true
                                
                                // Proper Auth for Admin
                                auth.signInWithEmailAndPassword(email.trim(), password.trim()).addOnCompleteListener { task ->
                                    if (task.isSuccessful) {
                                        db.collection("users").document(auth.currentUser!!.uid).get().addOnSuccessListener { doc ->
                                            if (doc.exists()) {
                                                val role = doc.getString("role") ?: "student"
                                                isLoading = false
                                                navController.navigate(if (role == "admin") Screen.AdminDashboard.route else Screen.StudentDashboard.route) {
                                                    popUpTo(Screen.Login.route) { inclusive = true }
                                                }
                                            } else {
                                                // Handle case where auth exists but firestore doc doesn't
                                                val role = if (email.contains("admin")) "admin" else "student"
                                                val newUser = hashMapOf("id" to auth.currentUser!!.uid, "email" to email, "role" to role, "name" to "User")
                                                db.collection("users").document(auth.currentUser!!.uid).set(newUser).addOnSuccessListener {
                                                    isLoading = false
                                                    navController.navigate(if (role == "admin") Screen.AdminDashboard.route else Screen.StudentDashboard.route)
                                                }
                                            }
                                        }
                                    } else {
                                        // Hardcoded fallback for first time setup
                                        if (email.trim() == "admin123@gmail.com" && password.trim() == "admin123") {
                                            auth.createUserWithEmailAndPassword(email.trim(), password.trim()).addOnCompleteListener { regTask ->
                                                if (regTask.isSuccessful) {
                                                    val admin = hashMapOf("id" to auth.currentUser!!.uid, "email" to email, "role" to "admin", "name" to "Admin")
                                                    db.collection("users").document(auth.currentUser!!.uid).set(admin).addOnSuccessListener {
                                                        isLoading = false
                                                        navController.navigate(Screen.AdminDashboard.route)
                                                    }
                                                } else {
                                                    isLoading = false
                                                    Toast.makeText(context, "Login Failed", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        } else {
                                            isLoading = false
                                            Toast.makeText(context, "Error: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                        enabled = !isLoading
                    ) {
                        if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        else Text(if (isAdminMode) "Admin Login" else "Log In", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    TextButton(
                        onClick = { isAdminMode = !isAdminMode },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(text = if (isAdminMode) "Back to Student Login" else "Login as Admin", color = primaryColor)
                    }

                    if (!isAdminMode) {
                        OutlinedButton(
                            onClick = { launcher.launch(googleSignInClient.signInIntent) },
                            modifier = Modifier.fillMaxWidth().height(56.dp).padding(top = 16.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Continue with Google")
                        }
                    }
                }
            }
        }
    }
}
