package com.brighton.connect.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth

@Composable
fun ProfileScreen(username: String, onBack: () -> Unit) {
    val auth = FirebaseAuth.getInstance()
    val email = auth.currentUser?.email ?: ""
    var message by remember { mutableStateOf("") }

    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TextButton(onClick = onBack) { Text("Back") }
        Text("Your profile", style = MaterialTheme.typography.headlineSmall)
        Text("Username: @$username")
        Text("Email: $email")
        Button(
            onClick = {
                auth.sendPasswordResetEmail(email).addOnCompleteListener {
                    message = if (it.isSuccessful) "Check your email." else "Could not send. Try again."
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Change password by email") }
        if (message.isNotEmpty()) Text(message)
    }
}
