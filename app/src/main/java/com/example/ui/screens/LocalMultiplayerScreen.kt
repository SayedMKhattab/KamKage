package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.CharacterCatalog
import com.example.data.PlayerProgress
import com.example.multiplayer.ConnectionStatus
import com.example.multiplayer.MultiplayerMode
import com.example.multiplayer.MultiplayerRole
import com.example.multiplayer.WifiDirectManager
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.ShinobiButton
import com.example.ui.components.VillageBackdrop
import com.example.ui.theme.KemColors

@Composable
fun LocalMultiplayerScreen(
    progress: PlayerProgress,
    wifiDirectManager: WifiDirectManager,
    onStartMultiplayerBattle: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val role by wifiDirectManager.role.collectAsState()
    val status by wifiDirectManager.status.collectAsState()
    val statusDetail by wifiDirectManager.statusDetail.collectAsState()
    val deviceName by wifiDirectManager.thisDeviceName.collectAsState()
    val peers by wifiDirectManager.peers.collectAsState()
    val lobby by wifiDirectManager.lobbyState.collectAsState()

    var selectedMode by remember { mutableStateOf(lobby.mode) }
    var selectedCharId by remember { mutableStateOf(progress.selectedCharacterId) }

    val requiredPermission = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.NEARBY_WIFI_DEVICES
        } else {
            Manifest.permission.ACCESS_FINE_LOCATION
        }
    }

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, requiredPermission) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        if (granted) wifiDirectManager.initializeReceiver()
    }

    LaunchedEffect(hasPermission) {
        if (hasPermission) {
            wifiDirectManager.initializeReceiver()
        }
    }

    // Automatically enter arena when Host starts battle and Client receives startBattle=true
    LaunchedEffect(lobby.matchStarted, status) {
        if (lobby.matchStarted && status == ConnectionStatus.IN_BATTLE) {
            onStartMultiplayerBattle()
        }
    }

    VillageBackdrop(scrimAlpha = 0.62f) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            ScreenTopBar(
                title = "Local Wi-Fi Direct Multiplayer",
                progress = progress,
                onBack = {
                    wifiDirectManager.leaveRoom()
                    onBack()
                }
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Left column: Mode Selection + Host/Join Actions + Connection Status
                Column(
                    modifier = Modifier
                        .weight(1.05f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!hasPermission) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xCC2C0F1D),
                            border = BorderStroke(1.5.dp, KemColors.CrimsonRed)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Wi-Fi Direct Permission Needed",
                                    color = KemColors.GoldCoin,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "Android requires nearby Wi-Fi peer permission to host or discover nearby devices completely offline.",
                                    color = KemColors.TextSecondary,
                                    fontSize = 11.sp
                                )
                                ShinobiButton(
                                    text = "Grant Nearby Wi-Fi Permission",
                                    onClick = { permLauncher.launch(requiredPermission) },
                                    modifier = Modifier.fillMaxWidth().testTag("grant_wifi_permission_button")
                                )
                            }
                        }
                    }

                    // Mode Selector
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = KemColors.CardSurface.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, KemColors.CardBorder)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "GAME MODE (OFFLINE WI-FI DIRECT)",
                                color = KemColors.NeonViolet,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                letterSpacing = 1.sp
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MultiplayerMode.entries.forEach { mode ->
                                    val active = (if (role == MultiplayerRole.CLIENT && status == ConnectionStatus.CONNECTED_LOBBY) lobby.mode else selectedMode) == mode
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable(enabled = role != MultiplayerRole.CLIENT || status != ConnectionStatus.CONNECTED_LOBBY) {
                                                selectedMode = mode
                                                if (role == MultiplayerRole.HOST) {
                                                    wifiDirectManager.updateLocalLobbySelection(mode = mode)
                                                }
                                            },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (active) KemColors.CrimsonRed.copy(alpha = 0.25f) else Color(0xFF151022),
                                        border = BorderStroke(1.5.dp, if (active) KemColors.CrimsonRed else KemColors.CardBorder)
                                    ) {
                                        Column(modifier = Modifier.padding(9.dp)) {
                                            Text(
                                                text = mode.label,
                                                color = if (active) Color.White else KemColors.TextSecondary,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp
                                            )
                                            Text(
                                                text = mode.subtitle,
                                                color = KemColors.TextSecondary,
                                                fontSize = 10.sp,
                                                lineHeight = 13.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Host & Join Controls
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ShinobiButton(
                            text = "Host: Create Room",
                            onClick = {
                                if (!hasPermission) {
                                    permLauncher.launch(requiredPermission)
                                } else {
                                    wifiDirectManager.startHostRoom(selectedMode, selectedCharId)
                                }
                            },
                            primaryColor = KemColors.CrimsonRed,
                            modifier = Modifier.weight(1f).testTag("host_create_room_button")
                        )
                        ShinobiButton(
                            text = "Join: Find Rooms",
                            onClick = {
                                if (!hasPermission) {
                                    permLauncher.launch(requiredPermission)
                                } else {
                                    wifiDirectManager.startRoomSearch(selectedMode, selectedCharId)
                                }
                            },
                            primaryColor = KemColors.ChakraPurple,
                            modifier = Modifier.weight(1f).testTag("join_search_rooms_button")
                        )
                    }

                    // Status Box
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = KemColors.CardSurface.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, KemColors.ChakraCyan.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth().weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (role == MultiplayerRole.HOST) Icons.Rounded.WifiTethering else Icons.Rounded.Wifi,
                                        contentDescription = "Wi-Fi Direct Status",
                                        tint = KemColors.ChakraCyan
                                    )
                                    Text(
                                        text = "${status.label} • Device: $deviceName",
                                        color = KemColors.TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                                Text(
                                    text = statusDetail,
                                    color = KemColors.GoldCoin,
                                    fontSize = 11.sp
                                )
                            }

                            Text(
                                text = "Requires 2 physical Android phones nearby with Wi-Fi enabled. Zero internet or mobile data needed.",
                                color = KemColors.TextSecondary,
                                fontSize = 10.sp
                            )
                        }
                    }
                }

                // Right column: Discovered Rooms List OR Connected Character/Ready Lobby
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = KemColors.CardSurface.copy(alpha = 0.95f),
                    border = BorderStroke(1.5.dp, KemColors.ChakraPurple.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    if (status == ConnectionStatus.CONNECTED_LOBBY) {
                        ConnectedRoomLobbyPanel(
                            role = role,
                            lobbyHostCharId = lobby.hostCharId,
                            lobbyClientCharId = lobby.clientCharId,
                            hostReady = lobby.hostReady,
                            clientReady = lobby.clientReady,
                            mode = lobby.mode,
                            localCharId = selectedCharId,
                            onSelectChar = { cid ->
                                selectedCharId = cid
                                wifiDirectManager.updateLocalLobbySelection(characterId = cid)
                            },
                            onToggleReady = {
                                val nextReady = if (role == MultiplayerRole.HOST) !lobby.hostReady else !lobby.clientReady
                                wifiDirectManager.updateLocalLobbySelection(ready = nextReady)
                            },
                            onStartMatch = {
                                wifiDirectManager.updateLocalLobbySelection(startBattle = true)
                                onStartMultiplayerBattle()
                            },
                            onLeaveRoom = { wifiDirectManager.leaveRoom() }
                        )
                    } else {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (role == MultiplayerRole.HOST) "ROOM STATUS" else "NEARBY WI-FI DIRECT ROOMS",
                                    color = KemColors.TextPrimary,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp
                                )
                                if (role == MultiplayerRole.CLIENT) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFF201834),
                                        modifier = Modifier.clickable {
                                            if (hasPermission) wifiDirectManager.startRoomSearch(selectedMode, selectedCharId)
                                        }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", tint = KemColors.ChakraCyan, modifier = Modifier.size(14.dp))
                                            Text("Scan", color = KemColors.ChakraCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            if (peers.isEmpty()) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Rounded.Group, contentDescription = null, tint = KemColors.TextSecondary, modifier = Modifier.size(34.dp))
                                        Text(
                                            text = when (role) {
                                                MultiplayerRole.HOST -> "Room created!\nAsk Player 2 to open Local Multiplayer → Join: Find Rooms."
                                                MultiplayerRole.CLIENT -> "Searching for nearby hosts...\nEnsure Host tapped 'Host: Create Room'."
                                                else -> "Tap 'Host: Create Room' or 'Join: Find Rooms' to start."
                                            },
                                            color = KemColors.TextSecondary,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            } else {
                                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(peers, key = { it.deviceAddress }) { peer ->
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { wifiDirectManager.joinPeerRoom(peer) },
                                            shape = RoundedCornerShape(10.dp),
                                            color = Color(0xFF191329),
                                            border = BorderStroke(1.dp, KemColors.ChakraPurple)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text(peer.deviceName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                    Text("${peer.deviceAddress} • ${peer.statusLabel}", color = KemColors.TextSecondary, fontSize = 10.sp)
                                                }
                                                Text("JOIN", color = KemColors.GoldCoin, fontWeight = FontWeight.Black, fontSize = 12.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConnectedRoomLobbyPanel(
    role: MultiplayerRole,
    lobbyHostCharId: String,
    lobbyClientCharId: String,
    hostReady: Boolean,
    clientReady: Boolean,
    mode: MultiplayerMode,
    localCharId: String,
    onSelectChar: (String) -> Unit,
    onToggleReady: () -> Unit,
    onStartMatch: () -> Unit,
    onLeaveRoom: () -> Unit
) {
    val hostHero = CharacterCatalog.getById(lobbyHostCharId)
    val clientHero = CharacterCatalog.getById(lobbyClientCharId)

    Column(
        modifier = Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "CONNECTED • ${mode.label.uppercase()}",
                color = KemColors.GoldCoin,
                fontWeight = FontWeight.Black,
                fontSize = 13.sp
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                PlayerReadyCard(
                    title = "P1 (HOST)",
                    heroName = hostHero.name,
                    ready = hostReady,
                    accent = hostHero.primaryColor,
                    modifier = Modifier.weight(1f)
                )
                PlayerReadyCard(
                    title = "P2 (CHALLENGER)",
                    heroName = clientHero.name,
                    ready = clientReady,
                    accent = clientHero.primaryColor,
                    modifier = Modifier.weight(1f)
                )
            }

            Text("Select Your Fighter:", color = KemColors.TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(CharacterCatalog.playableCharacters, key = { it.id }) { hero ->
                    val chosen = hero.id == localCharId
                    Surface(
                        modifier = Modifier.clickable { onSelectChar(hero.id) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (chosen) hero.primaryColor.copy(alpha = 0.3f) else Color(0xFF171226),
                        border = BorderStroke(1.5.dp, if (chosen) hero.primaryColor else KemColors.CardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(hero.primaryColor)
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(hero.name.substringBefore(" "), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            val localReady = if (role == MultiplayerRole.HOST) hostReady else clientReady
            ShinobiButton(
                text = if (localReady) "Ready ✓" else "Ready Up",
                onClick = onToggleReady,
                primaryColor = if (localReady) Color(0xFF2B9348) else KemColors.ChakraPurple,
                modifier = Modifier.weight(1f)
            )
            if (role == MultiplayerRole.HOST) {
                ShinobiButton(
                    text = "Start Battle",
                    onClick = onStartMatch,
                    enabled = hostReady && clientReady,
                    modifier = Modifier.weight(1f)
                )
            }
            ShinobiButton(
                text = "Leave",
                onClick = onLeaveRoom,
                primaryColor = Color(0xFF433854),
                modifier = Modifier.width(86.dp)
            )
        }
    }
}

@Composable
private fun PlayerReadyCard(
    title: String,
    heroName: String,
    ready: Boolean,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFF171226),
        border = BorderStroke(1.dp, if (ready) Color(0xFF52B788) else accent.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(title, color = KemColors.TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text(heroName, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
            Text(
                text = if (ready) "READY" else "SELECTING...",
                color = if (ready) Color(0xFF52B788) else KemColors.GoldCoin,
                fontWeight = FontWeight.Black,
                fontSize = 10.sp
            )
        }
    }
}
