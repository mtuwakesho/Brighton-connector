package com.brighton.connect.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun InviteScreen(myName: String, onBack: () -> Unit) {
    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
    val db = remember { FirebaseFirestore.getInstance() }
    var friend by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var sent by remember { mutableStateOf(listOf<DocumentSnapshot>()) }
    var received by remember { mutableStateOf(listOf<DocumentSnapshot>()) }

    BackHandler(onBack = onBack)

    DisposableEffect(uid) {
        val invites = db.collection("invites")
        val a = invites.whereEqualTo("hostUid", uid).addSnapshotListener { result, error ->
            if (error != null) message = "Could not load invites."
            sent = result?.documents ?: emptyList()
        }
        val b = invites.whereEqualTo("guestUid", uid).addSnapshotListener { result, error ->
            if (error != null) message = "Could not load invites."
            received = result?.documents ?: emptyList()
        }
        onDispose {
            a.remove()
            b.remove()
        }
    }

    fun send() {
        val name = friend.trim().removePrefix("@").lowercase()
        if (name.isEmpty() || name.contains("/") || name == myName) {
            message = "Enter your friend's username."
            return
        }
        message = "Sending..."
        db.collection("usernames").document(name).get()
            .addOnSuccessListener { found ->
                val guest = found.getString("uid")
                if (guest == null) {
                    message = "No user with that username."
                } else {
                    val invite = mapOf(
                        "hostUid" to uid, "guestUid" to guest,
                        "hostName" to myName, "guestName" to name,
                        "status" to "pending"
                    )
                    db.collection("invites").document("${uid}_$guest").set(invite)
                        .addOnSuccessListener { message = "Invite sent." }
                        .addOnFailureListener { message = "Not sent. Already invited? Cancel it first." }
                }
            }
            .addOnFailureListener { message = "Check your internet and try again." }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) { Text("Back") }
        Text("Invite a friend", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(
            value = friend,
            onValueChange = { friend = it },
            label = { Text("Friend's username") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = { send() }, modifier = Modifier.fillMaxWidth()) { Text("Send invite") }
        if (message.isNotEmpty()) Text(message)

        Text("Invites for you", style = MaterialTheme.typography.titleMedium)
        received.forEach { doc ->
            val status = doc.getString("status") ?: ""
            Text("@${doc.getString("hostName")}: $status")
            Row {
                if (status == "pending") {
                    TextButton(onClick = { doc.reference.update("status", "accepted") }) { Text("Accept") }
                    TextButton(onClick = { doc.reference.update("status", "rejected") }) { Text("Reject") }
                }
                TextButton(onClick = { doc.reference.delete() }) { Text("Remove") }
            }
        }

        Text("People you invited", style = MaterialTheme.typography.titleMedium)
        sent.forEach { doc ->
            Text("@${doc.getString("guestName")}: ${doc.getString("status")}")
            TextButton(onClick = { doc.reference.delete() }) { Text("Cancel invite") }
        }
    }
}
