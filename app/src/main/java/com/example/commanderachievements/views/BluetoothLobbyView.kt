@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.commanderachievements.views

import android.Manifest
import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.commanderachievements.viewmodels.BluetoothLobbyViewModel

@Composable
fun BluetoothLobbyView(
    hosting: Boolean,
    onBackClick: () -> Unit,
    viewModel: BluetoothLobbyViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsState()
    var prompt by remember { mutableStateOf<String?>(null) }
    val permissions = remember(hosting) {
        if (hosting) arrayOf(Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_ADVERTISE)
        else arrayOf(Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_SCAN)
    }
    val permissionsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        prompt = if (permissions.all { results[it] == true ||
                    ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }) {
            "Permission granted. Tap the button again to continue."
        } else {
            "Nearby devices permission is required for the Bluetooth lobby."
        }
    }
    val enableLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        prompt = if (it.resultCode == Activity.RESULT_OK) {
            "Bluetooth is enabled. Tap the button again to continue."
        } else {
            "Bluetooth must be enabled to use the lobby."
        }
    }
    val discoverableLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode > 0) {
            prompt = "Your phone is discoverable for ${it.resultCode} seconds."
            if (!state.active) viewModel.startHost()
        } else {
            prompt = "Allow Bluetooth discoverability so other players can find your phone."
        }
    }

    fun prepare() {
        prompt = null
        when {
            !viewModel.bluetoothAvailable -> prompt = "This device does not support Bluetooth."
            permissions.any { ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED } ->
                permissionsLauncher.launch(permissions)
            !viewModel.bluetoothEnabled ->
                enableLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
            hosting -> discoverableLauncher.launch(
                Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE)
                    .putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, 300)
            )
            else -> viewModel.scan()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (hosting) "Host game" else "Join game") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(state.status)
            prompt?.let { Text(it) }
            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Text(
                if (hosting) "Players can join by selecting this phone in Join Game. Confirm pairing if prompted."
                else "Choose the host's phone. The host must be discoverable and hosting.",
                style = MaterialTheme.typography.bodyMedium
            )
            if (hosting || !state.active) {
                Button(onClick = ::prepare, enabled = !state.scanning && !state.closed) {
                    Text(if (hosting) {
                        if (state.active) "Make discoverable again" else "Start hosting"
                    } else {
                        if (state.scanning) "Scanning..." else "Scan for hosts"
                    })
                }
            }
            if (state.players.isNotEmpty()) {
                Text("Players", style = MaterialTheme.typography.titleLarge)
                state.players.forEach { name ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Text(name, modifier = Modifier.padding(12.dp))
                    }
                }
            }
            if (!hosting && !state.active && state.devices.isNotEmpty()) {
                Text("Nearby and paired devices", style = MaterialTheme.typography.titleLarge)
                state.devices.forEach { device ->
                    TextButton(onClick = { viewModel.join(device.address) }, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(device.name)
                            Text(device.address, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
