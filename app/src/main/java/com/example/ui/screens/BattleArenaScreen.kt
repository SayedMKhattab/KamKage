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
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.ComputedPlayerStats
import com.example.data.CustomSpriteRepository
import com.example.data.StageConfig
import com.example.engine.CombatEngine
import com.example.engine.CombatInputState
import com.example.ui.GameStrings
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
    language: AppLanguage = AppLanguage.EN,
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

    val strings = GameStrings.forLanguage(language)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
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
                    language = language,
                    frameTick = frameTick,
                    onPause = { isPaused = true }
                )

                // Movement Joystick ALWAYS LEFT, Combat Action Cluster ALWAYS RIGHT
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
                        specialLabel = GameStrings.specialShort(engine.playerCharacter, language),
                        techniqueLabel = GameStrings.techniqueShort(engine.playerCharacter, language),
                        specialCooldownSec = engine.player.specialCooldown,
                        secondaryCooldownSec = engine.player.secondaryCooldown,
                        ultimateCooldownSec = engine.player.ultimateCooldown,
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

            if (engine.battleFinished) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.35f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (engine.playerWon) strings.victoryBanner else strings.defeatBanner,
                        color = if (engine.playerWon) KemColors.GoldCoin else KemColors.BloodRed,
                        fontWeight = FontWeight.Black,
                        fontSize = 38.sp,
                        letterSpacing = if (language == AppLanguage.EN) 3.sp else 0.sp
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
                                text = strings.battlePausedTitle,
                                color = KemColors.TextPrimary,
                                fontWeight = FontWeight.Black,
                                fontSize = 20.sp
                            )
                            val pCount = 1 + engine.squadAllies.size
                            val eCount = engine.enemies.size
                            val vsSuffix = if (pCount > 1 || eCount > 1) " • ${pCount}v${eCount}" else ""
                            Text(
                                text = "${GameStrings.stageTitle(stage, language)} • ${GameStrings.enemyName(stage.enemy, language)}$vsSuffix",
                                color = KemColors.TextSecondary,
                                fontSize = 12.sp
                            )
                            ShinobiButton(
                                text = strings.resumeFightBtn,
                                onClick = { isPaused = false },
                                modifier = Modifier.fillMaxWidth()
                            )
                            ShinobiButton(
                                text = strings.retreatStagesBtn,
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
}

@Composable
private fun BattleHud(
    engine: CombatEngine,
    stage: StageConfig,
    language: AppLanguage,
    frameTick: Long,
    onPause: () -> Unit
) {
    @Suppress("UNUSED_VARIABLE")
    val tick = frameTick
    val strings = GameStrings.forLanguage(language)

    val activeEnemy = engine.enemies.firstOrNull { it.hp > 0f } ?: engine.enemy
    val aliveEnemiesCount = engine.enemies.count { it.hp > 0f }

    val pHpFrac = (engine.player.hp / engine.player.maxHp).coerceIn(0f, 1f)
    val pCkFrac = (engine.player.chakra / engine.player.maxChakra).coerceIn(0f, 1f)
    val eHpFrac = (activeEnemy.hp / activeEnemy.maxHp).coerceIn(0f, 1f)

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
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val pName = GameStrings.heroName(engine.playerCharacter, language)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Text(
                            text = if (language == AppLanguage.EN) pName.uppercase() else pName,
                            color = KemColors.TextPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (engine.player.bijuuTails > 0) {
                            val playerBijuuTint = engine.player.bijuuColor ?: KemColors.GoldCoin
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = playerBijuuTint.copy(alpha = 0.28f),
                                border = BorderStroke(1.dp, playerBijuuTint),
                                modifier = Modifier.testTag("player_bijuu_badge")
                            ) {
                                Text(
                                    text = "${engine.player.bijuuTails}T",
                                    color = Color.White,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 8.sp,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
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
                        text = "${strings.ckShort} ${engine.player.chakra.toInt()}",
                        color = KemColors.NeonViolet,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                }
                if (engine.squadAllies.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("squad_ally_hud_row"),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        engine.squadAllies.forEach { allyFighter ->
                            val aFrac = (allyFighter.hp / allyFighter.maxHp.coerceAtLeast(1f)).coerceIn(0f, 1f)
                            val localizedAlly = GameStrings.heroName(allyFighter.characterId, allyFighter.name, language)
                            val shortAlly = localizedAlly.substringBefore(" ")
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(Color(0x99120E1D))
                                    .border(
                                        0.8.dp,
                                        if (allyFighter.hp > 0f) KemColors.ChakraCyan.copy(alpha = 0.65f) else Color(0xFF423A4F),
                                        RoundedCornerShape(5.dp)
                                    )
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = shortAlly,
                                        color = if (allyFighter.hp > 0f) Color.White else Color(0xFF7D748B),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 8.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (allyFighter.bijuuTails > 0) {
                                        Text(
                                            text = "${allyFighter.bijuuTails}T",
                                            color = allyFighter.bijuuColor ?: KemColors.GoldCoin,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 7.sp
                                        )
                                    }
                                }
                                Spacer(Modifier.height(1.dp))
                                LinearProgressIndicator(
                                    progress = { aFrac },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(2.dp)),
                                    color = KemColors.ChakraCyan,
                                    trackColor = Color(0xAA1F1324)
                                )
                            }
                        }
                    }
                }
                if (engine.currentCombo >= 2) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = strings.comboFmt(engine.currentCombo),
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
                    Icon(Icons.Rounded.Pause, contentDescription = strings.battlePausedTitle, tint = Color.White)
                }
                val playerSideCount = 1 + engine.squadAllies.size
                val enemySideCount = engine.enemies.size
                Text(
                    text = if (playerSideCount > 1 || enemySideCount > 1) "${playerSideCount}v${enemySideCount}" else strings.vsLabel,
                    color = KemColors.CrimsonRed,
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp
                )
            }

            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${activeEnemy.hp.toInt()} / ${activeEnemy.maxHp.toInt()}",
                        color = if (activeEnemy.isBoss) KemColors.BloodRed else KemColors.NeonViolet,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                    val eName = GameStrings.heroName(activeEnemy.characterId, activeEnemy.name, language)
                    Text(
                        text = if (activeEnemy.isBoss) {
                            "${strings.bossPrefix}: ${if (language == AppLanguage.EN) eName.uppercase() else eName}"
                        } else if (language == AppLanguage.EN) {
                            eName.uppercase()
                        } else {
                            eName
                        },
                        color = if (activeEnemy.isBoss) KemColors.GoldCoin else KemColors.TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(3.dp))
                LinearProgressIndicator(
                    progress = { eHpFrac },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (activeEnemy.isBoss) 14.dp else 11.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = if (activeEnemy.isBoss) KemColors.BloodRed else KemColors.ChakraPurple,
                    trackColor = Color(0xAA1F1324)
                )
                if (engine.enemies.size > 1) {
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("enemies_alive_badge"),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.enemiesAliveFmt(aliveEnemiesCount, engine.enemies.size),
                            color = KemColors.GoldCoin,
                            fontWeight = FontWeight.Black,
                            fontSize = 9.sp
                        )
                        engine.enemies.forEach { foe ->
                            val frac = (foe.hp / foe.maxHp.coerceAtLeast(1f)).coerceIn(0f, 1f)
                            LinearProgressIndicator(
                                progress = { frac },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp)),
                                color = if (foe.isBoss) KemColors.GoldCoin else KemColors.BloodRed,
                                trackColor = Color(0xAA1B1429)
                            )
                        }
                    }
                }
                if (activeEnemy.isBoss) {
                    Text(
                        text = if (activeEnemy.bossPhase == 2) strings.phase2Text else "${strings.phase1Prefix} • ${GameStrings.enemyTitle(stage.enemy, language)}",
                        color = KemColors.BloodRed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}
