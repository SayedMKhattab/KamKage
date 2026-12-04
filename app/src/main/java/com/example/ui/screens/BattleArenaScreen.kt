package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ComputedPlayerStats
import com.example.data.CustomSpriteRepository
import com.example.data.StageConfig
import com.example.engine.CombatEngine
import com.example.engine.CombatInputState
import com.example.ui.arena.BattleArenaCanvas
import com.example.ui.arena.CombatActionCluster
import com.example.ui.arena.VirtualJoystick
import com.example.ui.components.ShinobiButton
import com.example.ui.theme.KemColors

@Composable
fun BattleArenaScreen(
    stage: StageConfig,
    stats: ComputedPlayerStats,
    engine: CombatEngine,
    customSpriteRepository: CustomSpriteRepository,
    onBattleComplete: (victory: Boolean, maxCombo: Int, remainingHp: Float, maxHp: Float) -> Unit,
    onRetreat: () -> Unit
) {
    var frameTick by remember { mutableLongStateOf(0L) }
    var isPaused by remember { mutableStateOf(false) }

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
        isPaused = !isPaused
    }

    LaunchedEffect(engine, isPaused) {
        var lastNanos = 0L
        while (!engine.readyToExitToRewards) {
            withFrameNanos { nanos ->
                if (lastNanos == 0L) lastNanos = nanos
                val dt = (nanos - lastNanos) / 1_000_000_000f
                lastNanos = nanos

                if (!isPaused) {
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

                    engine.step(dt, input)
                    frameTick++
                }
            }
        }
        onBattleComplete(engine.playerWon, engine.maxComboAchieved, engine.player.hp, engine.player.maxHp)
    }

    val abilities = engine.playerCharacter.abilities

    Box(modifier = Modifier.fillMaxSize()) {
        BattleArenaCanvas(
            engine = engine,
            biome = stage.biome,
            frameTick = frameTick,
            customSpriteRepository = customSpriteRepository
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            BattleHud(
                engine = engine,
                stage = stage,
                frameTick = frameTick,
                onPause = { isPaused = true }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                VirtualJoystick(onMoveX = { moveX = it })

                @Suppress("UNUSED_VARIABLE")
                val tick = frameTick
                CombatActionCluster(
                    canSpecial = engine.player.chakra >= engine.specialChakraCost && engine.player.specialCooldown <= 0f,
                    canSecondary = engine.player.chakra >= engine.secondaryChakraCost && engine.player.secondaryCooldown <= 0f,
                    canUltimate = engine.player.chakra >= engine.ultimateChakraCost && engine.player.ultimateCooldown <= 0f,
                    canTransform = stats.hasTransformation || engine.playerCharacter.id != "kaelen",
                    isTransformed = engine.player.isTransformed,
                    specialLabel = abilities.specialShort,
                    techniqueLabel = abilities.techniqueShort,
                    specialCooldownSec = engine.player.specialCooldown,
                    secondaryCooldownSec = engine.player.secondaryCooldown,
                    ultimateCooldownSec = engine.player.ultimateCooldown,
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

        if (engine.battleFinished) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.35f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (engine.playerWon) "SHINOBI VICTORY!" else "DEFEATED...",
                    color = if (engine.playerWon) KemColors.GoldCoin else KemColors.BloodRed,
                    fontWeight = FontWeight.Black,
                    fontSize = 38.sp,
                    letterSpacing = 3.sp
                )
            }
        }

        if (isPaused) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.72f)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = KemColors.CardSurface,
                    border = BorderStroke(1.5.dp, KemColors.CrimsonRed)
                ) {
                    Column(
                        modifier = Modifier
                            .width(300.dp)
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "BATTLE PAUSED",
                            color = KemColors.TextPrimary,
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp
                        )
                        Text(
                            text = "${stage.title} • ${stage.enemy.name}",
                            color = KemColors.TextSecondary,
                            fontSize = 12.sp
                        )
                        ShinobiButton(
                            text = "Resume Fight",
                            onClick = { isPaused = false },
                            modifier = Modifier.fillMaxWidth()
                        )
                        ShinobiButton(
                            text = "Retreat to Stages",
                            onClick = onRetreat,
                            primaryColor = Color(0xFF4A3B5C),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BattleHud(
    engine: CombatEngine,
    stage: StageConfig,
    frameTick: Long,
    onPause: () -> Unit
) {
    @Suppress("UNUSED_VARIABLE")
    val tick = frameTick

    val pHpFrac = (engine.player.hp / engine.player.maxHp).coerceIn(0f, 1f)
    val pCkFrac = (engine.player.chakra / engine.player.maxChakra).coerceIn(0f, 1f)
    val eHpFrac = (engine.enemy.hp / engine.enemy.maxHp).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = engine.player.name.uppercase(),
                        color = KemColors.TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "${engine.player.hp.toInt()} / ${engine.player.maxHp.toInt()}",
                        color = KemColors.CrimsonRed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
                Spacer(Modifier.height(3.dp))
                LinearProgressIndicator(
                    progress = { pHpFrac },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(11.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = KemColors.CrimsonRed,
                    trackColor = Color(0xAA1F1324)
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LinearProgressIndicator(
                        progress = { pCkFrac },
                        modifier = Modifier
                            .weight(1f)
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = KemColors.ChakraPurple,
                        trackColor = Color(0xAA1B1429)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "CK ${engine.player.chakra.toInt()}",
                        color = KemColors.NeonViolet,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                }
                if (engine.currentCombo >= 2) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${engine.currentCombo} HIT COMBO!",
                        color = KemColors.GoldCoin,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 14.dp)
            ) {
                IconButton(
                    onClick = onPause,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("pause_button")
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xBB161124))
                        .border(1.dp, KemColors.CardBorder, RoundedCornerShape(10.dp))
                ) {
                    Icon(Icons.Rounded.Pause, contentDescription = "Pause", tint = Color.White)
                }
                Text(
                    text = "VS",
                    color = KemColors.CrimsonRed,
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp
                )
            }

            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${engine.enemy.hp.toInt()} / ${engine.enemy.maxHp.toInt()}",
                        color = if (stage.enemy.isBoss) KemColors.BloodRed else KemColors.NeonViolet,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                    Text(
                        text = if (stage.enemy.isBoss) "BOSS: ${stage.enemy.name.uppercase()}" else stage.enemy.name.uppercase(),
                        color = if (stage.enemy.isBoss) KemColors.GoldCoin else KemColors.TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp
                    )
                }
                Spacer(Modifier.height(3.dp))
                LinearProgressIndicator(
                    progress = { eHpFrac },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (stage.enemy.isBoss) 14.dp else 11.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = if (stage.enemy.isBoss) KemColors.BloodRed else KemColors.ChakraPurple,
                    trackColor = Color(0xAA1F1324)
                )
                if (engine.enemy.isBoss) {
                    Text(
                        text = if (engine.enemy.bossPhase == 2) "PHASE 2: PHANTOM SUSANOO ACTIVE" else "PHASE 1 • ${stage.enemy.title}",
                        color = KemColors.BloodRed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}
