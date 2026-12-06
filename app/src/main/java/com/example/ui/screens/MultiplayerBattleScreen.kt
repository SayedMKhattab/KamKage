package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.CustomSpriteRepository
import com.example.engine.CombatInputState
import com.example.multiplayer.ConnectionStatus
import com.example.multiplayer.MultiplayerBattleCoordinator
import com.example.multiplayer.MultiplayerMode
import com.example.multiplayer.WifiDirectManager
import com.example.ui.GameStrings
import com.example.ui.arena.BattleArenaCanvas
import com.example.ui.arena.CombatActionCluster
import com.example.ui.arena.VirtualJoystick
import com.example.ui.components.ShinobiButton
import com.example.ui.theme.KemColors

@Composable
fun MultiplayerBattleScreen(
    coordinator: MultiplayerBattleCoordinator,
    wifiDirectManager: WifiDirectManager,
    customSpriteRepository: CustomSpriteRepository,
    language: AppLanguage = AppLanguage.EN,
    onExitToLobby: () -> Unit,
    onExitToMenu: () -> Unit
) {
    var frameTick by remember { mutableLongStateOf(0L) }
    val status by wifiDirectManager.status.collectAsState()
    val statusDetail by wifiDirectManager.statusDetail.collectAsState()
    val outcomeTitle by coordinator.outcomeTitle.collectAsState()
    val outcomeSubtitle by coordinator.outcomeSubtitle.collectAsState()

    var moveX by remember { mutableFloatStateOf(0f) }
    var blockHeld by remember { mutableStateOf(false) }
    var jumpLatch by remember { mutableStateOf(false) }
    var normalLatch by remember { mutableStateOf(false) }
    var specialLatch by remember { mutableStateOf(false) }
    var secondaryLatch by remember { mutableStateOf(false) }
    var ultimateLatch by remember { mutableStateOf(false) }
    var dodgeLatch by remember { mutableStateOf(false) }
    var transformLatch by remember { mutableStateOf(false) }

    BackHandler {
        wifiDirectManager.leaveRoom()
        onExitToMenu()
    }

    DisposableEffect(coordinator) {
        coordinator.startListening()
        onDispose {
            coordinator.dispose()
        }
    }

    LaunchedEffect(coordinator, status) {
        var lastNanos = 0L
        while (status != ConnectionStatus.DISCONNECTED && status != ConnectionStatus.ERROR) {
            withFrameNanos { nanos ->
                if (lastNanos == 0L) lastNanos = nanos
                val dt = (nanos - lastNanos) / 1_000_000_000f
                lastNanos = nanos

                val input = CombatInputState(
                    moveX = moveX,
                    jumpPressed = jumpLatch,
                    normalPressed = normalLatch,
                    specialPressed = specialLatch,
                    secondaryPressed = secondaryLatch,
                    ultimatePressed = ultimateLatch,
                    blockHeld = blockHeld,
                    dodgePressed = dodgeLatch,
                    transformPressed = transformLatch
                )
                jumpLatch = false
                normalLatch = false
                specialLatch = false
                secondaryLatch = false
                ultimateLatch = false
                dodgeLatch = false
                transformLatch = false

                coordinator.stepFrame(dt, input)
                frameTick++
            }
        }
    }

    val engine = coordinator.engine
    val localFighter = coordinator.localFighter
    val abilities = coordinator.localCharacter.abilities

    val strings = GameStrings.forLanguage(language)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(modifier = Modifier.fillMaxSize()) {
            BattleArenaCanvas(
                engine = engine,
                biome = coordinator.stage.biome,
                frameTick = frameTick,
                customSpriteRepository = customSpriteRepository
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                // Multiplayer HUD
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    @Suppress("UNUSED_VARIABLE")
                    val tick = frameTick
                    FighterMiniHud(
                        label = "P1 • ${GameStrings.heroName(engine.player.characterId, engine.player.name, language)}",
                        hp = engine.player.hp,
                        maxHp = engine.player.maxHp,
                        ck = engine.player.chakra,
                        maxCk = engine.player.maxChakra,
                        hpColor = KemColors.CrimsonRed,
                        modifier = Modifier.weight(1f)
                    )

                    val ally = engine.ally
                    if (coordinator.lobbyState.mode == MultiplayerMode.COOP_2P_BOSS && ally != null) {
                        FighterMiniHud(
                            label = "P2 • ${GameStrings.heroName(ally.characterId, ally.name, language)}",
                            hp = ally.hp,
                            maxHp = ally.maxHp,
                            ck = ally.chakra,
                            maxCk = ally.maxChakra,
                            hpColor = KemColors.ChakraCyan,
                            modifier = Modifier.weight(1f)
                        )
                        FighterMiniHud(
                            label = "${strings.bossPrefix} • ${GameStrings.heroName(engine.enemy.characterId, engine.enemy.name, language)}",
                            hp = engine.enemy.hp,
                            maxHp = engine.enemy.maxHp,
                            ck = engine.enemy.chakra,
                            maxCk = engine.enemy.maxChakra,
                            hpColor = KemColors.BloodRed,
                            modifier = Modifier.weight(1.1f)
                        )
                    } else {
                        FighterMiniHud(
                            label = "P2 • ${GameStrings.heroName(engine.enemy.characterId, engine.enemy.name, language)}",
                            hp = engine.enemy.hp,
                            maxHp = engine.enemy.maxHp,
                            ck = engine.enemy.chakra,
                            maxCk = engine.enemy.maxChakra,
                            hpColor = KemColors.ChakraPurple,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (status == ConnectionStatus.RECONNECTING) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xCC1B1228),
                        border = BorderStroke(1.dp, KemColors.GoldCoin),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 64.dp)
                    ) {
                        Text(
                            text = strings.reconnectingBanner,
                            color = KemColors.GoldCoin,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }

                if (outcomeTitle == null && status != ConnectionStatus.DISCONNECTED && status != ConnectionStatus.ERROR) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        VirtualJoystick(onMoveX = { moveX = it })

                        CombatActionCluster(
                            canSpecial = localFighter.chakra >= abilities.specialChakraCost && localFighter.specialCooldown <= 0f,
                            canSecondary = localFighter.chakra >= abilities.techniqueChakraCost && localFighter.secondaryCooldown <= 0f,
                            canUltimate = localFighter.chakra >= abilities.ultimateChakraCost && localFighter.ultimateCooldown <= 0f,
                            canTransform = true,
                            isTransformed = localFighter.isTransformed,
                            specialLabel = GameStrings.specialShort(coordinator.localCharacter, language),
                            techniqueLabel = GameStrings.techniqueShort(coordinator.localCharacter, language),
                            specialCooldownSec = localFighter.specialCooldown,
                            secondaryCooldownSec = localFighter.secondaryCooldown,
                            ultimateCooldownSec = localFighter.ultimateCooldown,
                            language = language,
                            onAttack = { normalLatch = true },
                            onSpecial = { specialLatch = true },
                            onSecondary = { secondaryLatch = true },
                            onUltimate = { ultimateLatch = true },
                            onJump = { jumpLatch = true },
                            onDodge = { dodgeLatch = true },
                            onBlockChanged = { blockHeld = it },
                            onTransform = { transformLatch = true }
                        )
                    }
                }
            }

            // Outcome overlay or Disconnect overlay
            if (outcomeTitle != null || status == ConnectionStatus.DISCONNECTED || status == ConnectionStatus.ERROR) {
                val disconnected = outcomeTitle == null
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.72f)),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = KemColors.CardSurface,
                        border = BorderStroke(1.5.dp, if (disconnected) KemColors.CrimsonRed else KemColors.GoldCoin)
                    ) {
                        Column(
                            modifier = Modifier.width(340.dp).padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = outcomeTitle ?: strings.connectionLostTitle,
                                color = if (disconnected) KemColors.BloodRed else KemColors.GoldCoin,
                                fontWeight = FontWeight.Black,
                                fontSize = 22.sp
                            )
                            Text(
                                text = if (disconnected) statusDetail else outcomeSubtitle,
                                color = KemColors.TextSecondary,
                                fontSize = 12.sp
                            )
                            Spacer(Modifier.height(4.dp))
                            ShinobiButton(
                                text = strings.returnLobbyBtn,
                                onClick = {
                                    wifiDirectManager.leaveRoom()
                                    onExitToLobby()
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                            ShinobiButton(
                                text = strings.mainMenuBtn,
                                onClick = {
                                    wifiDirectManager.leaveRoom()
                                    onExitToMenu()
                                },
                                primaryColor = Color(0xFF4A3B5C),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FighterMiniHud(
    label: String,
    hp: Float,
    maxHp: Float,
    ck: Float,
    maxCk: Float,
    hpColor: Color,
    modifier: Modifier = Modifier
) {
    val hpFrac = (hp / maxHp.coerceAtLeast(1f)).coerceIn(0f, 1f)
    val ckFrac = (ck / maxCk.coerceAtLeast(1f)).coerceIn(0f, 1f)
    Column(modifier = modifier) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            Text("${hp.toInt()}", color = hpColor, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
        }
        LinearProgressIndicator(
            progress = { hpFrac },
            modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(4.dp)),
            color = hpColor,
            trackColor = Color(0xAA1F1324)
        )
        Spacer(Modifier.height(3.dp))
        LinearProgressIndicator(
            progress = { ckFrac },
            modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
            color = KemColors.ChakraPurple,
            trackColor = Color(0xAA1B1429)
        )
    }
}
