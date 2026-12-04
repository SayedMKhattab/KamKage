package com.example.multiplayer

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.NetworkInfo
import android.net.wifi.WpsInfo
import android.net.wifi.p2p.WifiP2pConfig
import android.net.wifi.p2p.WifiP2pDevice
import android.net.wifi.p2p.WifiP2pDeviceList
import android.net.wifi.p2p.WifiP2pInfo
import android.net.wifi.p2p.WifiP2pManager
import android.os.Build
import android.os.Looper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket

class WifiDirectManager(private val context: Context) {
    companion object {
        const val GAME_PORT = 8988
        private const val HEARTBEAT_INTERVAL_MS = 1000L
        private const val SILENCE_TIMEOUT_MS = 6500L
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val manager: WifiP2pManager? =
        context.getSystemService(Context.WIFI_P2P_SERVICE) as? WifiP2pManager
    private var channel: WifiP2pManager.Channel? = null
    private var receiverRegistered = false

    private val _role = MutableStateFlow(MultiplayerRole.NONE)
    val role: StateFlow<MultiplayerRole> = _role.asStateFlow()

    private val _status = MutableStateFlow(ConnectionStatus.IDLE)
    val status: StateFlow<ConnectionStatus> = _status.asStateFlow()

    private val _statusDetail = MutableStateFlow("Select Host or Join to begin")
    val statusDetail: StateFlow<String> = _statusDetail.asStateFlow()

    private val _wifiP2pEnabled = MutableStateFlow(false)
    val wifiP2pEnabled: StateFlow<Boolean> = _wifiP2pEnabled.asStateFlow()

    private val _thisDeviceName = MutableStateFlow(Build.MODEL ?: "Shinobi Phone")
    val thisDeviceName: StateFlow<String> = _thisDeviceName.asStateFlow()

    private val _peers = MutableStateFlow<List<WifiPeerInfo>>(emptyList())
    val peers: StateFlow<List<WifiPeerInfo>> = _peers.asStateFlow()

    private val _lobbyState = MutableStateFlow(LobbySyncState())
    val lobbyState: StateFlow<LobbySyncState> = _lobbyState.asStateFlow()

    private val _incomingPackets = MutableSharedFlow<MpPacket>(extraBufferCapacity = 64)
    val incomingPackets: SharedFlow<MpPacket> = _incomingPackets.asSharedFlow()

    private var serverSocket: ServerSocket? = null
    private var clientSocket: Socket? = null
    private var writer: BufferedWriter? = null
    private var socketJob: Job? = null
    private var heartbeatJob: Job? = null
    @Volatile
    private var lastPacketReceivedMs = 0L

    private val p2pReceiver = object : BroadcastReceiver() {
        @SuppressLint("MissingPermission")
        override fun onReceive(ctx: Context?, intent: Intent?) {
            when (intent?.action) {
                WifiP2pManager.WIFI_P2P_STATE_CHANGED_ACTION -> {
                    val state = intent.getIntExtra(WifiP2pManager.EXTRA_WIFI_STATE, -1)
                    _wifiP2pEnabled.value = (state == WifiP2pManager.WIFI_P2P_STATE_ENABLED)
                    if (!_wifiP2pEnabled.value) {
                        _statusDetail.value = "Turn on Wi-Fi in Android Settings for Wi-Fi Direct"
                    }
                }
                WifiP2pManager.WIFI_P2P_PEERS_CHANGED_ACTION -> {
                    requestPeersList()
                }
                WifiP2pManager.WIFI_P2P_CONNECTION_CHANGED_ACTION -> {
                    @Suppress("DEPRECATION")
                    val netInfo = intent.getParcelableExtra<NetworkInfo>(WifiP2pManager.EXTRA_NETWORK_INFO)
                    if (netInfo?.isConnected == true) {
                        requestConnectionDetails()
                    } else if (_status.value == ConnectionStatus.CONNECTED_LOBBY || _status.value == ConnectionStatus.IN_BATTLE) {
                        handleConnectionLost("Wi-Fi Direct link dropped")
                    }
                }
                WifiP2pManager.WIFI_P2P_THIS_DEVICE_CHANGED_ACTION -> {
                    @Suppress("DEPRECATION")
                    val dev = intent.getParcelableExtra<WifiP2pDevice>(WifiP2pManager.EXTRA_WIFI_P2P_DEVICE)
                    if (dev != null && dev.deviceName.isNotBlank()) {
                        _thisDeviceName.value = dev.deviceName
                    }
                }
            }
        }
    }

    fun initializeReceiver() {
        if (manager == null) {
            _status.value = ConnectionStatus.ERROR
            _statusDetail.value = "Wi-Fi Direct hardware is not supported on this device"
            return
        }
        if (channel == null) {
            channel = manager.initialize(context.applicationContext, Looper.getMainLooper(), null)
        }
        if (!receiverRegistered) {
            val filter = IntentFilter().apply {
                addAction(WifiP2pManager.WIFI_P2P_STATE_CHANGED_ACTION)
                addAction(WifiP2pManager.WIFI_P2P_PEERS_CHANGED_ACTION)
                addAction(WifiP2pManager.WIFI_P2P_CONNECTION_CHANGED_ACTION)
                addAction(WifiP2pManager.WIFI_P2P_THIS_DEVICE_CHANGED_ACTION)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.registerReceiver(p2pReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                @Suppress("UnspecifiedRegisterReceiverFlag")
                context.registerReceiver(p2pReceiver, filter)
            }
            receiverRegistered = true
        }
    }

    @SuppressLint("MissingPermission")
    fun startHostRoom(mode: MultiplayerMode, hostCharId: String) {
        initializeReceiver()
        closeSocketsOnly()
        _role.value = MultiplayerRole.HOST
        _lobbyState.value = LobbySyncState(mode = mode, hostCharId = hostCharId, clientCharId = "sasuke")
        _status.value = ConnectionStatus.HOSTING_WAITING
        _statusDetail.value = "Creating Wi-Fi Direct room (${_thisDeviceName.value})..."

        val mgr = manager ?: return
        val ch = channel ?: return

        mgr.removeGroup(ch, object : WifiP2pManager.ActionListener {
            override fun onSuccess() = createGroupAndListen(mgr, ch)
            override fun onFailure(reason: Int) = createGroupAndListen(mgr, ch)
        })
    }

    @SuppressLint("MissingPermission")
    private fun createGroupAndListen(mgr: WifiP2pManager, ch: WifiP2pManager.Channel) {
        mgr.createGroup(ch, object : WifiP2pManager.ActionListener {
            override fun onSuccess() {
                _statusDetail.value = "Room active on ${_thisDeviceName.value} • Waiting for player..."
                startHostServerSocket()
            }

            override fun onFailure(reason: Int) {
                _statusDetail.value = "Advertising via peer discovery (code $reason)..."
                mgr.discoverPeers(ch, object : WifiP2pManager.ActionListener {
                    override fun onSuccess() {}
                    override fun onFailure(r: Int) {}
                })
                startHostServerSocket()
            }
        })
    }

    @SuppressLint("MissingPermission")
    fun startRoomSearch(mode: MultiplayerMode, clientCharId: String) {
        initializeReceiver()
        closeSocketsOnly()
        _role.value = MultiplayerRole.CLIENT
        _lobbyState.value = LobbySyncState(mode = mode, clientCharId = clientCharId)
        _peers.value = emptyList()
        _status.value = ConnectionStatus.DISCOVERING
        _statusDetail.value = "Scanning nearby Wi-Fi Direct hosts..."

        val mgr = manager ?: return
        val ch = channel ?: return
        mgr.discoverPeers(ch, object : WifiP2pManager.ActionListener {
            override fun onSuccess() {
                _statusDetail.value = "Scanning nearby rooms... Tap a device to join"
            }

            override fun onFailure(reason: Int) {
                _status.value = ConnectionStatus.ERROR
                _statusDetail.value = "Discovery failed (code $reason). Ensure Wi-Fi is ON."
            }
        })
    }

    @SuppressLint("MissingPermission")
    fun joinPeerRoom(peer: WifiPeerInfo) {
        val mgr = manager ?: return
        val ch = channel ?: return
        _status.value = ConnectionStatus.CONNECTING
        _statusDetail.value = "Connecting to ${peer.deviceName}..."

        val config = WifiP2pConfig().apply {
            deviceAddress = peer.deviceAddress
            wps.setup = WpsInfo.PBC
            groupOwnerIntent = 0 // Prefer Host as Group Owner
        }
        mgr.connect(ch, config, object : WifiP2pManager.ActionListener {
            override fun onSuccess() {
                _statusDetail.value = "Wi-Fi Direct handshake initiated with ${peer.deviceName}"
            }

            override fun onFailure(reason: Int) {
                _status.value = ConnectionStatus.ERROR
                _statusDetail.value = "Failed to connect to ${peer.deviceName} (code $reason)"
            }
        })
    }

    @SuppressLint("MissingPermission")
    private fun requestPeersList() {
        val mgr = manager ?: return
        val ch = channel ?: return
        mgr.requestPeers(ch) { peerList: WifiP2pDeviceList ->
            _peers.value = peerList.deviceList.map { d ->
                WifiPeerInfo(
                    deviceName = d.deviceName.ifBlank { d.deviceAddress },
                    deviceAddress = d.deviceAddress,
                    statusLabel = when (d.status) {
                        WifiP2pDevice.AVAILABLE -> "Available"
                        WifiP2pDevice.INVITED -> "Invited"
                        WifiP2pDevice.CONNECTED -> "Connected"
                        WifiP2pDevice.FAILED -> "Failed"
                        else -> "Unavailable"
                    }
                )
            }
        }
    }

    private fun requestConnectionDetails() {
        val mgr = manager ?: return
        val ch = channel ?: return
        mgr.requestConnectionInfo(ch) { info: WifiP2pInfo ->
            if (!info.groupFormed) return@requestConnectionInfo
            val ownerHost = info.groupOwnerAddress?.hostAddress ?: return@requestConnectionInfo
            if (info.isGroupOwner) {
                if (serverSocket == null) startHostServerSocket()
            } else {
                connectClientSocketWithRetry(ownerHost)
            }
        }
    }

    private fun startHostServerSocket() {
        socketJob?.cancel()
        socketJob = scope.launch {
            try {
                serverSocket?.close()
                val srv = ServerSocket().apply {
                    reuseAddress = true
                    bind(InetSocketAddress(GAME_PORT))
                }
                serverSocket = srv
                val accepted = srv.accept()
                accepted.tcpNoDelay = true
                attachConnectedSocket(accepted)
            } catch (e: Exception) {
                if (isActive && _status.value != ConnectionStatus.IDLE) {
                    _status.value = ConnectionStatus.ERROR
                    _statusDetail.value = "Host socket stopped: ${e.message ?: "closed"}"
                }
            }
        }
    }

    private fun connectClientSocketWithRetry(hostAddress: String) {
        socketJob?.cancel()
        socketJob = scope.launch {
            var connected: Socket? = null
            for (attempt in 1..4) {
                try {
                    _status.value = if (attempt == 1) ConnectionStatus.CONNECTING else ConnectionStatus.RECONNECTING
                    _statusDetail.value = "Opening room link ($attempt/4)..."
                    val sock = Socket()
                    sock.tcpNoDelay = true
                    sock.connect(InetSocketAddress(hostAddress, GAME_PORT), 4500)
                    connected = sock
                    break
                } catch (_: Exception) {
                    delay(850L)
                }
            }
            if (connected != null) {
                attachConnectedSocket(connected)
            } else {
                handleConnectionLost("Could not reach host game socket at $hostAddress")
            }
        }
    }

    private suspend fun attachConnectedSocket(socket: Socket) {
        clientSocket = socket
        writer = BufferedWriter(OutputStreamWriter(socket.getOutputStream(), Charsets.UTF_8))
        val reader = BufferedReader(InputStreamReader(socket.getInputStream(), Charsets.UTF_8))
        lastPacketReceivedMs = System.currentTimeMillis()
        _status.value = ConnectionStatus.CONNECTED_LOBBY
        _statusDetail.value = if (_role.value == MultiplayerRole.HOST) {
            "Challenger joined! Choose shinobi & Ready"
        } else {
            "Joined room! Choose shinobi & Ready"
        }

        if (_role.value == MultiplayerRole.HOST) {
            val l = _lobbyState.value
            sendPacket(MpPacket.LobbySync(l.mode, l.hostCharId, l.clientCharId, l.hostReady, l.clientReady, false))
        } else {
            val l = _lobbyState.value
            sendPacket(MpPacket.LobbySync(l.mode, l.hostCharId, l.clientCharId, l.hostReady, l.clientReady, false))
        }

        heartbeatJob?.cancel()
        heartbeatJob = scope.launch {
            while (isActive && clientSocket?.isClosed == false) {
                sendPacket(MpPacket.Heartbeat(System.currentTimeMillis()))
                val elapsed = System.currentTimeMillis() - lastPacketReceivedMs
                if (elapsed > SILENCE_TIMEOUT_MS) {
                    handleConnectionLost("Peer connection timed out")
                    break
                }
                delay(HEARTBEAT_INTERVAL_MS)
            }
        }

        try {
            while (!socket.isClosed) {
                val line = reader.readLine() ?: break
                lastPacketReceivedMs = System.currentTimeMillis()
                val pkt = MpPacketCodec.decode(line) ?: continue
                when (pkt) {
                    is MpPacket.LobbySync -> {
                        val cur = _lobbyState.value
                        val merged = if (_role.value == MultiplayerRole.HOST) {
                            cur.copy(clientCharId = pkt.clientCharId, clientReady = pkt.clientReady)
                        } else {
                            cur.copy(
                                mode = pkt.mode,
                                hostCharId = pkt.hostCharId,
                                hostReady = pkt.hostReady,
                                matchStarted = pkt.startBattle
                            )
                        }
                        _lobbyState.value = merged
                        if (pkt.startBattle && _role.value == MultiplayerRole.CLIENT) {
                            _status.value = ConnectionStatus.IN_BATTLE
                        }
                    }
                    is MpPacket.Leave -> {
                        handleConnectionLost(pkt.reason)
                        break
                    }
                    else -> _incomingPackets.tryEmit(pkt)
                }
            }
        } catch (_: Exception) {
            // Fall through to disconnect handler
        }
        if (_status.value == ConnectionStatus.CONNECTED_LOBBY || _status.value == ConnectionStatus.IN_BATTLE) {
            handleConnectionLost("Peer disconnected")
        }
    }

    fun updateLocalLobbySelection(
        mode: MultiplayerMode? = null,
        characterId: String? = null,
        ready: Boolean? = null,
        startBattle: Boolean = false
    ) {
        val cur = _lobbyState.value
        val next = if (_role.value == MultiplayerRole.HOST) {
            cur.copy(
                mode = mode ?: cur.mode,
                hostCharId = characterId ?: cur.hostCharId,
                hostReady = ready ?: cur.hostReady,
                matchStarted = startBattle
            )
        } else {
            cur.copy(
                clientCharId = characterId ?: cur.clientCharId,
                clientReady = ready ?: cur.clientReady
            )
        }
        _lobbyState.value = next
        if (startBattle) _status.value = ConnectionStatus.IN_BATTLE
        sendPacket(
            MpPacket.LobbySync(
                mode = next.mode,
                hostCharId = next.hostCharId,
                clientCharId = next.clientCharId,
                hostReady = next.hostReady,
                clientReady = next.clientReady,
                startBattle = startBattle
            )
        )
    }

    fun sendPacket(packet: MpPacket) {
        val w = writer ?: return
        scope.launch {
            try {
                synchronized(w) {
                    w.write(MpPacketCodec.encode(packet))
                    w.newLine()
                    w.flush()
                }
            } catch (_: Exception) {
                // Socket failure handled by reader/heartbeat
            }
        }
    }

    private fun handleConnectionLost(reason: String) {
        closeSocketsOnly()
        _status.value = ConnectionStatus.DISCONNECTED
        _statusDetail.value = reason
    }

    private fun closeSocketsOnly() {
        heartbeatJob?.cancel()
        socketJob?.cancel()
        runCatching { clientSocket?.close() }
        runCatching { serverSocket?.close() }
        clientSocket = null
        serverSocket = null
        writer = null
    }

    @SuppressLint("MissingPermission")
    fun leaveRoom() {
        sendPacket(MpPacket.Leave("Opponent left the room"))
        closeSocketsOnly()
        val mgr = manager
        val ch = channel
        if (mgr != null && ch != null) {
            runCatching { mgr.cancelConnect(ch, null) }
            runCatching { mgr.removeGroup(ch, null) }
            runCatching { mgr.stopPeerDiscovery(ch, null) }
        }
        _role.value = MultiplayerRole.NONE
        _status.value = ConnectionStatus.IDLE
        _statusDetail.value = "Select Host or Join to begin"
        _peers.value = emptyList()
        _lobbyState.value = LobbySyncState()
    }

    fun dispose() {
        leaveRoom()
        if (receiverRegistered) {
            runCatching { context.unregisterReceiver(p2pReceiver) }
            receiverRegistered = false
        }
        scope.cancel()
    }
}
