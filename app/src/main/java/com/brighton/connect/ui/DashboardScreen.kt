package com.brighton.connect.ui

import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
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

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Brighton Connect", style = MaterialTheme.typography.headlineMedium)
            InfoCard("Your network", network)
            InfoCard("Engine", engine)
            InfoCard("Sharing", "Off. Sharing is not built yet.")
            InfoCard("Connected users", "None")
            Button(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) {
                Text("Start sharing (coming later)")
            }
        }
    }
}

@Composable
private fun InfoCard(title: String, value: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge)
            Text(value, style = MaterialTheme.typography.titleLarge)
        }
    }
}
