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
import kotlinx.coroutines.channels.Channel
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
import java.util.concurrent.atomic.AtomicInteger

class WifiDirectManager(private val context: Context) {
    companion object {
        const val GAME_PORT = 8988
        private const val HEARTBEAT_INTERVAL_MS = 800L
        private const val SILENCE_TIMEOUT_MS = 14000L
        private const val DISCOVERY_REFRESH_MS = 10000L
        private const val CLIENT_RECONNECT_ATTEMPTS = 12
        private const val CLIENT_RECONNECT_DELAY_MS = 850L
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
    @Volatile
    private var clientSocket: Socket? = null
    @Volatile
    private var writer: BufferedWriter? = null

    private var serverAcceptJob: Job? = null
    private var connectionJob: Job? = null
    private var writerJob: Job? = null
    private var heartbeatJob: Job? = null
    private var discoveryRefreshJob: Job? = null

    private var outboundChannel: Channel<MpPacket>? = null
    private val queuedHighFreqCount = AtomicInteger(0)

    @Volatile
    private var lastPacketReceivedMs = 0L
    @Volatile
    private var lastGroupOwnerAddress: String? = null
    @Volatile
    private var intentionalClose = false
    @Volatile
    private var activeSessionToken = 0L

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
                    val p2pInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        intent.getParcelableExtra(WifiP2pManager.EXTRA_WIFI_P2P_INFO, WifiP2pInfo::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra<WifiP2pInfo>(WifiP2pManager.EXTRA_WIFI_P2P_INFO)
                    }
                    @Suppress("DEPRECATION")
                    val netInfo = intent.getParcelableExtra<NetworkInfo>(WifiP2pManager.EXTRA_NETWORK_INFO)

                    if (p2pInfo?.groupFormed == true || netInfo?.isConnected == true) {
                        if (p2pInfo != null && p2pInfo.groupFormed) {
                            handleGroupInfo(p2pInfo)
                        } else {
                            requestConnectionDetails()
                        }
                    } else {
                        // Do NOT kill an actively flowing TCP link on spurious OS sticky/transient disconnect events.
                        // Verify with requestConnectionInfo and only drop if no socket packets have arrived recently.
                        val sock = clientSocket
                        val socketStillHealthy = sock != null && !sock.isClosed && sock.isConnected &&
                            (System.currentTimeMillis() - lastPacketReceivedMs) < SILENCE_TIMEOUT_MS
                        if (!socketStillHealthy && (_status.value == ConnectionStatus.CONNECTED_LOBBY || _status.value == ConnectionStatus.IN_BATTLE)) {
                            verifyGroupOrReconnect()
                        }
                    }
                }
                WifiP2pManager.WIFI_P2P_THIS_DEVICE_CHANGED_ACTION -> {
                    val dev = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(WifiP2pManager.EXTRA_WIFI_P2P_DEVICE, WifiP2pDevice::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra<WifiP2pDevice>(WifiP2pManager.EXTRA_WIFI_P2P_DEVICE)
                    }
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
        intentionalClose = false
        closeAllSocketsAndJobs()
        _role.value = MultiplayerRole.HOST
        _lobbyState.value = LobbySyncState(mode = mode, hostCharId = hostCharId, clientCharId = "sasuke")
        _status.value = ConnectionStatus.HOSTING_WAITING
        _statusDetail.value = "Creating Wi-Fi Direct room (${_thisDeviceName.value})..."
        lastGroupOwnerAddress = null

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
                // Keep P2P discovery active so Realme / Infinix / Xiaomi phones surface the host promptly
                mgr.discoverPeers(ch, object : WifiP2pManager.ActionListener {
                    override fun onSuccess() {}
                    override fun onFailure(r: Int) {}
                })
                startDiscoveryRefreshLoop(mgr, ch)
                startHostServerSocket()
            }

            override fun onFailure(reason: Int) {
                _statusDetail.value = "Advertising via peer discovery (code $reason)..."
                mgr.discoverPeers(ch, object : WifiP2pManager.ActionListener {
                    override fun onSuccess() {}
                    override fun onFailure(r: Int) {}
                })
                startDiscoveryRefreshLoop(mgr, ch)
                startHostServerSocket()
            }
        })
    }

    @SuppressLint("MissingPermission")
    fun startRoomSearch(mode: MultiplayerMode, clientCharId: String) {
        initializeReceiver()
        intentionalClose = false
        closeAllSocketsAndJobs()
        _role.value = MultiplayerRole.CLIENT
        _lobbyState.value = LobbySyncState(mode = mode, clientCharId = clientCharId)
        _peers.value = emptyList()
        _status.value = ConnectionStatus.DISCOVERING
        _statusDetail.value = "Scanning nearby Wi-Fi Direct hosts..."
        lastGroupOwnerAddress = null

        val mgr = manager ?: return
        val ch = channel ?: return
        mgr.discoverPeers(ch, object : WifiP2pManager.ActionListener {
            override fun onSuccess() {
                _statusDetail.value = "Scanning nearby rooms... Tap a device to join"
                requestPeersList()
                startDiscoveryRefreshLoop(mgr, ch)
            }

            override fun onFailure(reason: Int) {
                _status.value = ConnectionStatus.ERROR
                _statusDetail.value = "Discovery failed (code $reason). Ensure Wi-Fi is ON."
            }
        })
    }

    @SuppressLint("MissingPermission")
    private fun startDiscoveryRefreshLoop(mgr: WifiP2pManager, ch: WifiP2pManager.Channel) {
        discoveryRefreshJob?.cancel()
        discoveryRefreshJob = scope.launch {
            while (isActive && (_status.value == ConnectionStatus.DISCOVERING || _status.value == ConnectionStatus.HOSTING_WAITING)) {
                delay(DISCOVERY_REFRESH_MS)
                if (_status.value == ConnectionStatus.DISCOVERING || _status.value == ConnectionStatus.HOSTING_WAITING) {
                    runCatching { mgr.discoverPeers(ch, null) }
                    if (_status.value == ConnectionStatus.DISCOVERING) {
                        runCatching { requestPeersList() }
                    }
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun joinPeerRoom(peer: WifiPeerInfo) {
        val mgr = manager ?: return
        val ch = channel ?: return
        intentionalClose = false
        _status.value = ConnectionStatus.CONNECTING
        _statusDetail.value = "Connecting to ${peer.deviceName}..."

        val doConnect = {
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

        // Clear stale "Invited" negotiation before initiating a fresh connect
        if (peer.statusLabel == "Invited" || peer.statusLabel == "Failed") {
            mgr.cancelConnect(ch, object : WifiP2pManager.ActionListener {
                override fun onSuccess() = doConnect()
                override fun onFailure(reason: Int) = doConnect()
            })
        } else {
            doConnect()
        }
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
            handleGroupInfo(info)
        }
    }

    private fun handleGroupInfo(info: WifiP2pInfo) {
        if (!info.groupFormed) return
        val ownerHost = info.groupOwnerAddress?.hostAddress ?: return
        lastGroupOwnerAddress = ownerHost

        if (info.isGroupOwner || _role.value == MultiplayerRole.HOST) {
            if (serverSocket == null || serverSocket?.isClosed == true) {
                startHostServerSocket()
            }
        } else {
            // Do NOT tear down an already healthy client socket when duplicate broadcasts arrive!
            val existing = clientSocket
            val alreadyConnected = existing != null && !existing.isClosed && existing.isConnected &&
                (_status.value == ConnectionStatus.CONNECTED_LOBBY || _status.value == ConnectionStatus.IN_BATTLE)
            if (!alreadyConnected && connectionJob?.isActive != true) {
                connectClientSocketWithRetry(ownerHost, attempts = 6, resumePreviousState = false)
            }
        }
    }

    private fun verifyGroupOrReconnect() {
        val mgr = manager ?: return
        val ch = channel ?: return
        mgr.requestConnectionInfo(ch) { info: WifiP2pInfo ->
            if (!info.groupFormed) {
                val cur = _status.value
                if (cur == ConnectionStatus.CONNECTED_LOBBY || cur == ConnectionStatus.IN_BATTLE) {
                    if (_role.value == MultiplayerRole.CLIENT && lastGroupOwnerAddress != null) {
                        attemptReconnectLoop(lastGroupOwnerAddress!!, cur)
                    } else {
                        handleConnectionLost("Wi-Fi Direct link dropped")
                    }
                }
            }
        }
    }

    private fun startHostServerSocket() {
        if (serverAcceptJob?.isActive == true && serverSocket?.isClosed == false) return
        serverAcceptJob?.cancel()
        serverAcceptJob = scope.launch {
            try {
                serverSocket?.close()
                val srv = ServerSocket().apply {
                    reuseAddress = true
                    bind(InetSocketAddress(GAME_PORT))
                }
                serverSocket = srv

                // Persistent accept loop allows seamless client reconnects without losing lobby/battle!
                while (isActive && !srv.isClosed && !intentionalClose) {
                    val accepted = srv.accept()
                    accepted.tcpNoDelay = true
                    accepted.keepAlive = true
                    accepted.soTimeout = 0

                    closeActiveClientSocketOnly()
                    val resumeState = if (_status.value == ConnectionStatus.IN_BATTLE || _lobbyState.value.matchStarted) {
                        ConnectionStatus.IN_BATTLE
                    } else {
                        ConnectionStatus.CONNECTED_LOBBY
                    }
                    connectionJob = scope.launch {
                        runSocketSession(accepted, resumeState)
                    }
                }
            } catch (e: Exception) {
                if (isActive && !intentionalClose && _status.value != ConnectionStatus.IDLE) {
                    _status.value = ConnectionStatus.ERROR
                    _statusDetail.value = "Host socket stopped: ${e.message ?: "closed"}"
                }
            }
        }
    }

    private fun connectClientSocketWithRetry(
        hostAddress: String,
        attempts: Int = 6,
        resumePreviousState: Boolean = false
    ) {
        connectionJob?.cancel()
        val previousState = if (resumePreviousState) {
            if (_lobbyState.value.matchStarted) ConnectionStatus.IN_BATTLE else ConnectionStatus.CONNECTED_LOBBY
        } else {
            ConnectionStatus.CONNECTED_LOBBY
        }
        connectionJob = scope.launch {
            var connected: Socket? = null
            for (attempt in 1..attempts) {
                if (!isActive || intentionalClose) return@launch
                try {
                    _status.value = if (attempt == 1 && !resumePreviousState) ConnectionStatus.CONNECTING else ConnectionStatus.RECONNECTING
                    _statusDetail.value = "Opening room link ($attempt/$attempts)..."
                    val sock = Socket()
                    sock.tcpNoDelay = true
                    sock.keepAlive = true
                    sock.soTimeout = 0
                    sock.connect(InetSocketAddress(hostAddress, GAME_PORT), 3500)
                    connected = sock
                    break
                } catch (_: Exception) {
                    delay(CLIENT_RECONNECT_DELAY_MS)
                }
            }
            if (connected != null && !intentionalClose) {
                runSocketSession(connected, previousState)
            } else if (!intentionalClose) {
                handleConnectionLost("Could not reach host game socket at $hostAddress")
            }
        }
    }

    private fun attemptReconnectLoop(hostAddress: String, priorState: ConnectionStatus) {
        if (intentionalClose) return
        val alreadyReconnecting = _status.value == ConnectionStatus.RECONNECTING && connectionJob?.isActive == true
        if (alreadyReconnecting) return
        closeActiveClientSocketOnly()
        connectClientSocketWithRetry(
            hostAddress = hostAddress,
            attempts = CLIENT_RECONNECT_ATTEMPTS,
            resumePreviousState = (priorState == ConnectionStatus.IN_BATTLE || _lobbyState.value.matchStarted)
        )
    }

    private suspend fun runSocketSession(socket: Socket, targetStatus: ConnectionStatus) {
        val myToken = ++activeSessionToken
        discoveryRefreshJob?.cancel()
        clientSocket = socket
        writer = BufferedWriter(OutputStreamWriter(socket.getOutputStream(), Charsets.UTF_8))
        val reader = BufferedReader(InputStreamReader(socket.getInputStream(), Charsets.UTF_8))
        lastPacketReceivedMs = System.currentTimeMillis()

        val channelOut = Channel<MpPacket>(capacity = 64)
        outboundChannel = channelOut
        queuedHighFreqCount.set(0)

        writerJob?.cancel()
        writerJob = scope.launch {
            val w = writer ?: return@launch
            try {
                for (pkt in channelOut) {
                    if (pkt is MpPacket.BattleSnapshot || pkt is MpPacket.ClientInput) {
                        queuedHighFreqCount.updateAndGet { (it - 1).coerceAtLeast(0) }
                    }
                    w.write(MpPacketCodec.encode(pkt))
                    w.newLine()
                    w.flush()
                }
            } catch (_: Exception) {
                runCatching { socket.close() }
            }
        }

        _status.value = targetStatus
        _statusDetail.value = if (_role.value == MultiplayerRole.HOST) {
            "Challenger joined! Choose shinobi & Ready"
        } else {
            "Joined room! Choose shinobi & Ready"
        }

        // Synchronize lobby state immediately on (re)connect
        val l = _lobbyState.value
        sendPacket(MpPacket.LobbySync(l.mode, l.hostCharId, l.clientCharId, l.hostReady, l.clientReady, l.matchStarted))

        heartbeatJob?.cancel()
        heartbeatJob = scope.launch {
            while (isActive && clientSocket === socket && !socket.isClosed) {
                sendPacket(MpPacket.Heartbeat(System.currentTimeMillis()))
                val elapsed = System.currentTimeMillis() - lastPacketReceivedMs
                if (elapsed > SILENCE_TIMEOUT_MS) {
                    runCatching { socket.close() }
                    break
                }
                delay(HEARTBEAT_INTERVAL_MS)
            }
        }

        var peerLeftExplicitly = false
        try {
            while (!socket.isClosed && !intentionalClose && activeSessionToken == myToken) {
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
                                matchStarted = cur.matchStarted || pkt.startBattle
                            )
                        }
                        _lobbyState.value = merged
                        if ((pkt.startBattle || merged.matchStarted) && _role.value == MultiplayerRole.CLIENT) {
                            _status.value = ConnectionStatus.IN_BATTLE
                        }
                    }
                    is MpPacket.Leave -> {
                        peerLeftExplicitly = true
                        handleConnectionLost(pkt.reason)
                        break
                    }
                    else -> _incomingPackets.tryEmit(pkt)
                }
            }
        } catch (_: Exception) {
            // Fall through to disconnect/reconnect handling
        }

        if (intentionalClose || peerLeftExplicitly || activeSessionToken != myToken) {
            return
        }

        val curStatus = _status.value
        if (curStatus == ConnectionStatus.CONNECTED_LOBBY || curStatus == ConnectionStatus.IN_BATTLE) {
            if (_role.value == MultiplayerRole.CLIENT && lastGroupOwnerAddress != null) {
                attemptReconnectLoop(lastGroupOwnerAddress!!, curStatus)
            } else if (_role.value == MultiplayerRole.HOST) {
                // Keep ServerSocket listening while waiting briefly for client to auto-reconnect
                _status.value = ConnectionStatus.RECONNECTING
                _statusDetail.value = "Signal weak — waiting for challenger to reconnect..."
                val waitStart = System.currentTimeMillis()
                while (!intentionalClose && activeSessionToken == myToken && _status.value == ConnectionStatus.RECONNECTING) {
                    delay(500L)
                    if (System.currentTimeMillis() - waitStart > SILENCE_TIMEOUT_MS) {
                        if (_status.value == ConnectionStatus.RECONNECTING && activeSessionToken == myToken) {
                            handleConnectionLost("Challenger connection timed out")
                        }
                        break
                    }
                }
            } else {
                handleConnectionLost("Peer disconnected")
            }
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
                matchStarted = startBattle || cur.matchStarted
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
                startBattle = next.matchStarted
            )
        )
    }

    fun sendPacket(packet: MpPacket) {
        val ch = outboundChannel ?: return
        val isHighFreq = packet is MpPacket.BattleSnapshot || packet is MpPacket.ClientInput
        if (isHighFreq) {
            // Avoid queuing stale snapshots/inputs behind a slow Wi-Fi buffer so Heartbeat & LobbySync never stall
            if (queuedHighFreqCount.get() >= 6) return
            if (ch.trySend(packet).isSuccess) {
                queuedHighFreqCount.incrementAndGet()
            }
        } else {
            ch.trySend(packet)
        }
    }

    private fun handleConnectionLost(reason: String) {
        closeAllSocketsAndJobs()
        _status.value = ConnectionStatus.DISCONNECTED
        _statusDetail.value = reason
    }

    private fun closeActiveClientSocketOnly() {
        heartbeatJob?.cancel()
        writerJob?.cancel()
        runCatching { outboundChannel?.close() }
        outboundChannel = null
        runCatching { clientSocket?.close() }
        clientSocket = null
        writer = null
    }

    private fun closeAllSocketsAndJobs() {
        activeSessionToken++
        discoveryRefreshJob?.cancel()
        connectionJob?.cancel()
        serverAcceptJob?.cancel()
        closeActiveClientSocketOnly()
        runCatching { serverSocket?.close() }
        serverSocket = null
    }

    @SuppressLint("MissingPermission")
    fun leaveRoom() {
        intentionalClose = true
        val w = writer
        if (w != null) {
            scope.launch {
                runCatching {
                    w.write(MpPacketCodec.encode(MpPacket.Leave("Opponent left the room")))
                    w.newLine()
                    w.flush()
                }
                closeAllSocketsAndJobs()
            }
        } else {
            closeAllSocketsAndJobs()
        }
        val mgr = manager
        val ch = channel
        if (mgr != null && ch != null) {
            runCatching { mgr.cancelConnect(ch, null) }
            runCatching { mgr.removeGroup(ch, null) }
            runCatching { mgr.stopPeerDiscovery(ch, null) }
        }
        lastGroupOwnerAddress = null
        _role.value = MultiplayerRole.NONE
        _status.value = ConnectionStatus.IDLE
        _statusDetail.value = "Select Host or Join to begin"
        _peers.value = emptyList()
        _lobbyState.value = LobbySyncState()
    }

    internal fun setStateForTesting(
        role: MultiplayerRole,
        status: ConnectionStatus,
        lobby: LobbySyncState,
        detail: String = _statusDetail.value
    ) {
        _role.value = role
        _status.value = status
        _lobbyState.value = lobby
        _statusDetail.value = detail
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
