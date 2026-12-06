package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.AppLanguage
import com.example.data.CharacterCatalog
import com.example.data.PlayerProgress
import com.example.multiplayer.ConnectionStatus
import com.example.multiplayer.MultiplayerMode
import com.example.multiplayer.MultiplayerRole
import com.example.multiplayer.WifiDirectManager
import com.example.ui.GameStrings
import com.example.ui.arena.portraitResIdFor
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
    val lang = progress.language
    val strings = GameStrings.forLanguage(lang)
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

    val inConnectedLobby = (status == ConnectionStatus.CONNECTED_LOBBY || status == ConnectionStatus.RECONNECTING) &&
        role != MultiplayerRole.NONE

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        VillageBackdrop(scrimAlpha = 0.62f) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                ScreenTopBar(
                    title = strings.mpScreenTitle,
                    progress = progress,
                    onBack = {
                        wifiDirectManager.leaveRoom()
                        onBack()
                    }
                )

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Left column: Mode Selection + Host/Join Actions + Connection Status (scrollable on compact phones)
                    Column(
                        modifier = Modifier
                            .weight(1.0f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!hasPermission) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xCC2C0F1D),
                                border = BorderStroke(1.5.dp, KemColors.CrimsonRed)
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = strings.wifiPermNeededTitle,
                                        color = KemColors.GoldCoin,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        text = strings.wifiPermNeededDesc,
                                        color = KemColors.TextSecondary,
                                        fontSize = 10.sp
                                    )
                                    ShinobiButton(
                                        text = strings.grantWifiPermBtn,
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
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = strings.gameModeHeader,
                                    color = KemColors.NeonViolet,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    letterSpacing = 0.8.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    MultiplayerMode.entries.forEach { mode ->
                                        val active = (if (role == MultiplayerRole.CLIENT && inConnectedLobby) lobby.mode else selectedMode) == mode
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable(enabled = role != MultiplayerRole.CLIENT || !inConnectedLobby) {
                                                    selectedMode = mode
                                                    if (role == MultiplayerRole.HOST) {
                                                        wifiDirectManager.updateLocalLobbySelection(mode = mode)
                                                    }
                                                },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (active) KemColors.CrimsonRed.copy(alpha = 0.25f) else Color(0xFF151022),
                                            border = BorderStroke(1.5.dp, if (active) KemColors.CrimsonRed else KemColors.CardBorder)
                                        ) {
                                            Column(modifier = Modifier.padding(8.dp)) {
                                                Text(
                                                    text = GameStrings.mpModeLabel(mode, lang),
                                                    color = if (active) Color.White else KemColors.TextSecondary,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = GameStrings.mpModeSubtitle(mode, lang),
                                                    color = KemColors.TextSecondary,
                                                    fontSize = 10.sp,
                                                    lineHeight = 13.sp,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Host & Join Controls
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ShinobiButton(
                                text = strings.hostCreateBtn,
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
                                text = strings.joinFindBtn,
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
                            border = BorderStroke(
                                1.dp,
                                if (status == ConnectionStatus.RECONNECTING) KemColors.GoldCoin.copy(alpha = 0.7f)
                                else KemColors.ChakraCyan.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 84.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (role == MultiplayerRole.HOST) Icons.Rounded.WifiTethering else Icons.Rounded.Wifi,
                                        contentDescription = "Wi-Fi Direct Status",
                                        tint = if (status == ConnectionStatus.RECONNECTING) KemColors.GoldCoin else KemColors.ChakraCyan
                                    )
                                    Text(
                                        text = "${GameStrings.connectionStatusLabel(status, lang)} • ${strings.devicePrefix}: $deviceName",
                                        color = KemColors.TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = statusDetail,
                                    color = KemColors.GoldCoin,
                                    fontSize = 11.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = strings.wifiOfflineNote,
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
                            .weight(1.05f)
                            .fillMaxHeight()
                    ) {
                        if (inConnectedLobby) {
                            ConnectedRoomLobbyPanel(
                                language = lang,
                                role = role,
                                isReconnecting = status == ConnectionStatus.RECONNECTING,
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
                                modifier = Modifier.fillMaxSize().padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (role == MultiplayerRole.HOST) strings.roomStatusHeader else strings.nearbyRoomsHeader,
                                        color = KemColors.TextPrimary,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 14.sp
                                    )
                                    if (role == MultiplayerRole.CLIENT) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color(0xFF201834),
                                            modifier = Modifier
                                                .testTag("scan_rooms_button")
                                                .clickable {
                                                    if (hasPermission) wifiDirectManager.startRoomSearch(selectedMode, selectedCharId)
                                                }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(Icons.Rounded.Refresh, contentDescription = strings.scanBtn, tint = KemColors.ChakraCyan, modifier = Modifier.size(14.dp))
                                                Text(strings.scanBtn, color = KemColors.ChakraCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
                                                    MultiplayerRole.HOST -> strings.hostWaitingText
                                                    MultiplayerRole.CLIENT -> strings.clientSearchingText
                                                    else -> strings.idleGuideText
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
                                                    Text(strings.joinBtn, color = KemColors.GoldCoin, fontWeight = FontWeight.Black, fontSize = 12.sp)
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
}

@Composable
internal fun ConnectedRoomLobbyPanel(
    language: AppLanguage,
    role: MultiplayerRole,
    isReconnecting: Boolean = false,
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
    val strings = GameStrings.forLanguage(language)
    val hostHero = CharacterCatalog.getById(lobbyHostCharId)
    val clientHero = CharacterCatalog.getById(lobbyClientCharId)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Scrollable body so compact phones never push bottom Ready/Start buttons off-screen
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${strings.connectedPrefix} • ${GameStrings.mpModeLabel(mode, language).uppercase()}",
                    color = KemColors.GoldCoin,
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (isReconnecting) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xCC5C3A08),
                        border = BorderStroke(1.dp, KemColors.GoldCoin)
                    ) {
                        Text(
                            text = strings.reconnectingBanner,
                            color = KemColors.GoldCoin,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                PlayerReadyCard(
                    title = strings.p1HostLabel,
                    heroName = GameStrings.heroName(hostHero, language),
                    ready = hostReady,
                    readyText = if (hostReady) strings.readyBadge else strings.selectingBadge,
                    accent = hostHero.primaryColor,
                    modifier = Modifier.weight(1f)
                )
                PlayerReadyCard(
                    title = strings.p2ChallengerLabel,
                    heroName = GameStrings.heroName(clientHero, language),
                    ready = clientReady,
                    readyText = if (clientReady) strings.readyBadge else strings.selectingBadge,
                    accent = clientHero.primaryColor,
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = strings.selectFighterLabel,
                color = KemColors.TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(CharacterCatalog.playableCharacters, key = { it.id }) { hero ->
                    val chosen = hero.id == localCharId
                    val fullName = GameStrings.heroName(hero, language)
                    Surface(
                        modifier = Modifier
                            .width(64.dp)
                            .testTag("lobby_char_${hero.id}")
                            .clickable { onSelectChar(hero.id) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (chosen) hero.primaryColor.copy(alpha = 0.28f) else Color(0xFF171226),
                        border = BorderStroke(1.5.dp, if (chosen) hero.primaryColor else KemColors.CardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(id = portraitResIdFor(hero.id)),
                                contentDescription = fullName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, hero.primaryColor, CircleShape)
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = fullName.substringBefore(" "),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Pinned action bar: always visible and >= 48dp touch targets on every landscape screen
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            val localReady = if (role == MultiplayerRole.HOST) hostReady else clientReady
            ShinobiButton(
                text = if (localReady) strings.readyCheckBtn else strings.readyUpBtn,
                onClick = onToggleReady,
                primaryColor = if (localReady) Color(0xFF2B9348) else KemColors.ChakraPurple,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("lobby_ready_button")
            )
            if (role == MultiplayerRole.HOST) {
                ShinobiButton(
                    text = strings.startBattleBtn,
                    onClick = onStartMatch,
                    enabled = hostReady && clientReady && !isReconnecting,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("lobby_start_battle_button")
                )
            }
            ShinobiButton(
                text = strings.leaveBtn,
                onClick = onLeaveRoom,
                primaryColor = Color(0xFF433854),
                modifier = Modifier
                    .width(86.dp)
                    .heightIn(min = 48.dp)
                    .testTag("lobby_leave_button")
            )
        }
    }
}

@Composable
private fun PlayerReadyCard(
    title: String,
    heroName: String,
    ready: Boolean,
    readyText: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFF171226),
        border = BorderStroke(1.dp, if (ready) Color(0xFF52B788) else accent.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                color = KemColors.TextSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = heroName,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = readyText,
                color = if (ready) Color(0xFF52B788) else KemColors.GoldCoin,
                fontWeight = FontWeight.Black,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
