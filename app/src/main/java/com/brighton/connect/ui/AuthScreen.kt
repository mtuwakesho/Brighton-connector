package com.brighton.connect.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth

@Composable
fun AuthGate() {
    val auth = remember { FirebaseAuth.getInstance() }
    var signedIn by remember { mutableStateOf(auth.currentUser != null) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { signedIn = it.currentUser != null }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        if (signedIn) {
            Column {
                Box(Modifier.weight(1f)) { UsernameGate { DashboardScreen() } }
                TextButton(
                    onClick = { auth.signOut() },
                    modifier = Modifier.fillMaxWidth().navigationBarsPadding()
                ) { Text("Log out") }
            }
        } else {
            LoginForm(auth)
        }
    }
}

@Composable
private fun LoginForm(auth: FirebaseAuth) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var registering by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    fun submit() {
        if (email.isBlank() || password.length < 6) {
            message = "Enter your email and a password of at least 6 characters."
            return
        }
        busy = true
        message = ""
        val task = if (registering) {
            auth.createUserWithEmailAndPassword(email.trim(), password)
        } else {
            auth.signInWithEmailAndPassword(email.trim(), password)
        }
        task.addOnCompleteListener {
            busy = false
            if (!it.isSuccessful) message = it.exception?.localizedMessage ?: "Something went wrong."
        }
    }

    fun resetPassword() {
        if (email.isBlank()) {
            message = "Type your email first."
            return
        }
        auth.sendPasswordResetEmail(email.trim()).addOnCompleteListener {
            message = if (it.isSuccessful) "If that account exists, a reset email has been sent."
            else it.exception?.localizedMessage ?: "Could not send the email."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Brighton Connect", style = MaterialTheme.typography.headlineMedium)
        Text(if (registering) "Create your account" else "Log in")
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = { submit() }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
            Text(if (busy) "Please wait..." else if (registering) "Create account" else "Log in")
        }
        TextButton(onClick = { registering = !registering; message = "" }) {
            Text(if (registering) "I already have an account" else "Create a new account")
        }
        if (!registering) {
            TextButton(onClick = { resetPassword() }) { Text("Forgot password?") }
        }
        if (message.isNotEmpty()) Text(message)
    }
}
