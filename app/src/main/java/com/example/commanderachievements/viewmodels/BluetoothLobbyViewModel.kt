package com.example.commanderachievements.viewmodels

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothServerSocket
import android.bluetooth.BluetoothSocket
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.commanderachievements.preferences.PreferenceManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException

data class LobbyDevice(val address: String, val name: String)

data class BluetoothLobbyState(
    val status: String = "Bluetooth lobby not started.",
    val error: String? = null,
    val players: List<String> = emptyList(),
    val devices: List<LobbyDevice> = emptyList(),
    val active: Boolean = false,
    val scanning: Boolean = false,
    val closed: Boolean = false
)

private val lobbyUuid = UUID.fromString("6b88b559-1907-48aa-a286-45484ac7e382")

@HiltViewModel
class BluetoothLobbyViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val preferences: PreferenceManager
) : ViewModel() {
    private val adapter = context.getSystemService(BluetoothManager::class.java)?.adapter
    private val _state = MutableStateFlow(BluetoothLobbyState())
    val state: StateFlow<BluetoothLobbyState> = _state
    private val lock = Any()
    private var stopped = false
    private var receiverRegistered = false
    private var server: BluetoothServerSocket? = null
    private var client: BluetoothSocket? = null
    private val peers = mutableMapOf<BluetoothSocket, String>()
    private var hostName = ""
    private val rosterUpdates = Channel<Unit>(Channel.CONFLATED)

    init {
        viewModelScope.launch(Dispatchers.IO) {
            for (update in rosterUpdates) sendRoster()
        }
    }

    val bluetoothAvailable: Boolean get() = adapter != null

    val bluetoothEnabled: Boolean
        @SuppressLint("MissingPermission")
        get() = adapter?.isEnabled == true

    private val receiver = object : BroadcastReceiver() {
        @SuppressLint("MissingPermission")
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                BluetoothDevice.ACTION_FOUND -> {
                    val device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                        ?: return
                    try {
                        addDevice(device)
                    } catch (_: SecurityException) {
                        fail("Bluetooth permission was revoked.")
                    }
                }
                BluetoothAdapter.ACTION_DISCOVERY_FINISHED -> _state.update {
                    if (it.scanning && !it.active) {
                        it.copy(scanning = false, status = "Scan complete. Choose the host's phone.")
                    } else it
                }
                BluetoothAdapter.ACTION_STATE_CHANGED -> {
                    if (intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR) == BluetoothAdapter.STATE_OFF) {
                        closeConnections()
                        fail("Bluetooth was turned off. Return and start the lobby again.")
                    }
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun startHost() {
        if (_state.value.active || isStopped()) return
        _state.update { it.copy(active = true, status = "Starting host...", error = null) }
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val name = playerName() ?: return@launch
                val bluetooth = adapter ?: return@launch fail("This device does not support Bluetooth.")
                registerReceiver()
                val listening = bluetooth.listenUsingRfcommWithServiceRecord("Commander Achievements", lobbyUuid)
                synchronized(lock) {
                    if (stopped) {
                        listening.close()
                        return@launch
                    }
                    server = listening
                    hostName = name
                }
                _state.update { it.copy(active = true, status = "Hosting. Other players can join while this phone is discoverable.", error = null, players = listOf(name)) }
                while (true) {
                    val socket = listening.accept()
                    val accepted = synchronized(lock) {
                        if (stopped) {
                            socket.close()
                            return@launch
                        }
                        if (peers.size >= LobbyProtocol.maxPlayers - 1) {
                            false
                        } else {
                            peers[socket] = ""
                            true
                        }
                    }
                    if (!accepted) {
                        closeSocket(socket)
                        _state.update { it.copy(error = "The lobby is full; a connection was declined.") }
                        continue
                    }
                    viewModelScope.launch(Dispatchers.IO) { handlePeer(socket) }
                    viewModelScope.launch(Dispatchers.IO) {
                        delay(15_000)
                        synchronized(lock) {
                            if (peers[socket] == "") closeSocket(socket)
                        }
                    }
                }
            } catch (e: IOException) {
                if (!isStopped()) {
                    closeConnections()
                    fail("Hosting stopped: ${e.message ?: "Bluetooth connection failed."} Return and try again.")
                }
            } catch (_: SecurityException) {
                if (!isStopped()) {
                    closeConnections()
                    fail("Bluetooth permission was denied or revoked. Return and try again.")
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun scan() {
        try {
            val bluetooth = adapter ?: return fail("This device does not support Bluetooth.")
            registerReceiver()
            bluetooth.cancelDiscovery()
            _state.update { it.copy(devices = emptyList(), scanning = true, error = null, status = "Scanning for nearby phones. Choose the host's phone.") }
            bluetooth.bondedDevices.forEach(::addDevice)
            if (!bluetooth.startDiscovery()) {
                _state.update { it.copy(scanning = false, error = "Bluetooth scan could not start. Try again.") }
            }
        } catch (_: SecurityException) {
            fail("Bluetooth permission was denied or revoked.")
        }
    }

    @SuppressLint("MissingPermission")
    fun join(address: String) {
        if (_state.value.active || isStopped()) return
        _state.update { it.copy(active = true, error = null, status = "Connecting. Confirm Bluetooth pairing if prompted.") }
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val name = playerName() ?: return@launch
                val bluetooth = adapter ?: return@launch fail("This device does not support Bluetooth.")
                bluetooth.cancelDiscovery()
                _state.update { it.copy(scanning = false, active = true, error = null, status = "Connecting. Confirm Bluetooth pairing if prompted.") }
                val socket = bluetooth.getRemoteDevice(address).createRfcommSocketToServiceRecord(lobbyUuid)
                synchronized(lock) {
                    if (stopped) {
                        socket.close()
                        return@launch
                    }
                    client = socket
                }
                socket.connect()
                DataOutputStream(socket.outputStream).apply {
                    writeUTF(name)
                    flush()
                }
                val input = DataInputStream(socket.inputStream)
                while (true) {
                    val players = LobbyProtocol.decodeRoster(input.readUTF())
                    _state.update { it.copy(players = players, status = "Connected to the host.", error = null) }
                }
            } catch (e: IOException) {
                if (!isStopped()) {
                    closeClient()
                    fail("Connection ended: ${e.message ?: "Could not connect to the host."}")
                }
            } catch (_: SecurityException) {
                closeClient()
                fail("Bluetooth permission was denied or revoked.")
            } catch (_: IllegalArgumentException) {
                closeClient()
                fail("The selected Bluetooth device is invalid.")
            }
        }
    }

    private suspend fun playerName(): String? {
        val name = try {
            preferences.playerFlow.first()?.playerName?.trim()
        } catch (e: IOException) {
            fail("Could not load your player profile: ${e.message ?: "storage error"}")
            return null
        } catch (_: SerializationException) {
            fail("Could not read your player profile. Sign in again to restore it.")
            return null
        } catch (_: IllegalArgumentException) {
            fail("Could not read your player profile. Sign in again to restore it.")
            return null
        }
        if (name == null || !LobbyProtocol.validName(name)) {
            fail("Your player profile needs a name of 1–40 characters before joining a lobby.")
            return null
        }
        return name
    }

    private fun handlePeer(socket: BluetoothSocket) {
        try {
            val input = DataInputStream(socket.inputStream)
            val name = input.readUTF().trim()
            if (!LobbyProtocol.validName(name)) throw IOException("Invalid player name.")
            synchronized(lock) {
                if (stopped) throw IOException("Lobby is closed.")
                peers[socket] = name
                publishRoster()
            }
            while (input.read() != -1) { }
        } catch (_: IOException) {
            // A peer may disconnect at any time.
        } finally {
            synchronized(lock) {
                peers.remove(socket)
                closeSocket(socket)
                if (!stopped) publishRoster()
            }
        }
    }

    private fun publishRoster() {
        val players = listOf(hostName) + peers.values.filter { it.isNotEmpty() }
        _state.update { it.copy(players = players) }
        rosterUpdates.trySend(Unit)
    }

    private fun sendRoster() {
        val (players, sockets) = synchronized(lock) {
            (listOf(hostName) + peers.values.filter { it.isNotEmpty() }) to
                peers.filterValues { it.isNotEmpty() }.keys.toList()
        }
        val message = LobbyProtocol.encodeRoster(players)
        sockets.forEach { socket ->
            try {
                DataOutputStream(socket.outputStream).apply {
                    writeUTF(message)
                    flush()
                }
            } catch (_: IOException) {
                closeSocket(socket)
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun addDevice(device: BluetoothDevice) {
        val item = LobbyDevice(device.address, device.name ?: "Unnamed device")
        _state.update { state ->
            state.copy(devices = (state.devices.filterNot { it.address == item.address } + item).sortedBy { it.name })
        }
    }

    private fun registerReceiver() {
        synchronized(lock) {
            if (!receiverRegistered && !stopped) {
                val filter = IntentFilter().apply {
                    addAction(BluetoothDevice.ACTION_FOUND)
                    addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
                    addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
                }
                ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_EXPORTED)
                receiverRegistered = true
            }
        }
    }

    private fun fail(message: String) {
        _state.update { it.copy(active = false, scanning = false, players = emptyList(), status = "Not connected.", error = message) }
    }

    private fun isStopped() = synchronized(lock) { stopped }

    private fun closeSocket(socket: BluetoothSocket) {
        try {
            socket.close()
        } catch (_: IOException) {
        }
    }

    private fun closeClient() {
        synchronized(lock) {
            client?.let(::closeSocket)
            client = null
        }
    }

    @SuppressLint("MissingPermission")
    private fun closeConnections() {
        synchronized(lock) {
            stopped = true
            _state.update { it.copy(closed = true, active = false, scanning = false) }
            try {
                adapter?.cancelDiscovery()
            } catch (_: SecurityException) {
            }
            try {
                server?.close()
            } catch (_: IOException) {
            }
            server = null
            client?.let(::closeSocket)
            client = null
            peers.keys.toList().forEach(::closeSocket)
            peers.clear()
            if (receiverRegistered) {
                context.unregisterReceiver(receiver)
                receiverRegistered = false
            }
        }
    }

    override fun onCleared() {
        closeConnections()
    }
}
