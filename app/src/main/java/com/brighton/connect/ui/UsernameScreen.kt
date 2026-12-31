package com.brighton.connect.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun UsernameGate(content: @Composable () -> Unit) {
    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
    val db = remember { FirebaseFirestore.getInstance() }
    var saved by remember { mutableStateOf("") }
    var typed by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(true) }
    var failed by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var attempt by remember { mutableIntStateOf(0) }
    var inviting by remember { mutableStateOf(false) }

    LaunchedEffect(uid, attempt) {
        loading = true
        failed = false
        db.collection("users").document(uid).get()
            .addOnSuccessListener {
                saved = it.getString("username") ?: ""
                loading = false
            }
            .addOnFailureListener {
                failed = true
                loading = false
                message = "Could not load your profile. Check your internet."
            }
    }

    fun claim() {
        val name = typed.trim().lowercase()
        if (!name.matches(Regex("[a-z0-9_]{3,20}"))) {
            message = "Use 3 to 20 letters, numbers or _ (no spaces)."
            return
        }
        loading = true
        message = ""
        val batch = db.batch()
        batch.set(db.collection("usernames").document(name), mapOf("uid" to uid))
        batch.set(db.collection("users").document(uid), mapOf("username" to name))
        batch.commit()
            .addOnSuccessListener {
                saved = name
                loading = false
            }
            .addOnFailureListener {
                loading = false
                message = "Could not save. That username may be taken."
            }
    }

    if (saved.isNotEmpty() && inviting) {
        InviteScreen(myName = saved, onBack = { inviting = false })
    } else if (saved.isNotEmpty()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.weight(1f)) { content() }
            Button(onClick = { inviting = true }) { Text("Invites") }
            Text("Your username: @$saved")
        }
    } else {
        Column(
            modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (loading) {
                CircularProgressIndicator()
            } else if (failed) {
                Text(message)
                Button(onClick = { attempt++ }) { Text("Try again") }
            } else {
                Text("Choose a username", style = MaterialTheme.typography.headlineSmall)
                OutlinedTextField(
                    value = typed,
                    onValueChange = { typed = it },
                    label = { Text("Username") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(onClick = { claim() }, modifier = Modifier.fillMaxWidth()) {
                    Text("Save username")
                }
                if (message.isNotEmpty()) Text(message)
            }
            TextButton(onClick = { FirebaseAuth.getInstance().signOut() }) { Text("Log out") }
        }
    }
}
