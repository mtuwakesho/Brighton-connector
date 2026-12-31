package com.brighton.connect.ui

import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.brighton.connect.R
import com.brighton.engine.Engine

@Composable
fun DashboardScreen() {
    val context = LocalContext.current
    var network by remember { mutableStateOf("No internet connection") }
    val engine = remember { Engine.version() }

    DisposableEffect(context) {
        val manager = context.getSystemService(ConnectivityManager::class.java)
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onCapabilitiesChanged(n: Network, c: NetworkCapabilities) {
                network = when {
                    c.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "Connected through a VPN"
                    c.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobile data"
                    c.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
                    else -> "Other network"
                }
            }
            override fun onLost(n: Network) {
                network = "No internet connection"
            }
        }
        manager.registerDefaultNetworkCallback(callback)
        onDispose { manager.unregisterNetworkCallback(callback) }
    }

    val online = network != "No internet connection"

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.ic_logo), "Logo", Modifier.size(72.dp))
                Text(
                    "Brighton Connect",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            InfoCard("Your network", network, if (online) Color(0xFF35D07F) else Color(0xFFFF5C6C))
            InfoCard("Engine", engine)
            InfoCard("Sharing", "Off. Not built yet.")
            InfoCard("Connected users", "None")
            Button(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                Text("Start sharing (coming later)")
            }
        }
    }
}

@Composable
private fun InfoCard(title: String, value: String, dot: Color? = null) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(18.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (dot != null) Box(Modifier.size(12.dp).background(dot, CircleShape))
                Text(value, style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}
