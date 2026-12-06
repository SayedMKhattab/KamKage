package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.BattleRewardSummary
import com.example.data.CharacterCatalog
import com.example.data.StageCatalog
import com.example.ui.GameStrings
import com.example.ui.components.ShinobiButton
import com.example.ui.components.VillageBackdrop
import com.example.ui.theme.KemColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RewardsScreen(
    summary: BattleRewardSummary,
    canAdvanceNextStage: Boolean,
    language: AppLanguage = AppLanguage.EN,
    onNextStage: () -> Unit,
    onReplayStage: () -> Unit,
    onReturnMainMenu: () -> Unit
) {
    val strings = GameStrings.forLanguage(language)
    val stageObj = StageCatalog.stages.getOrNull(summary.stageIndex)
    val localizedStageTitle = stageObj?.let { GameStrings.stageTitle(it, language) } ?: summary.stageTitle
    val localizedEnemyName = stageObj?.let { GameStrings.enemyName(it.enemy, language) } ?: summary.enemyName
    val nextStageObj = StageCatalog.stages.getOrNull(summary.stageIndex + 1)

    val glowAnim = rememberInfiniteTransition(label = "rewards_star_glow")
    val goldenPulse by glowAnim.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.22f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val haloOrbit by glowAnim.animateFloat(
        initialValue = 0f,
        targetValue = 2f * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit"
    )

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        VillageBackdrop(scrimAlpha = 0.58f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = KemColors.CardSurface.copy(alpha = 0.96f),
                    border = BorderStroke(
                        2.2.dp,
                        when {
                            summary.isGoldenPerfectStars -> Color(0xFFFFEA00)
                            summary.victory -> KemColors.GoldCoin
                            else -> KemColors.CrimsonRed
                        }
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (summary.victory) strings.victoryResultTitle else strings.defeatResultTitle,
                            color = if (summary.victory) KemColors.GoldCoin else KemColors.CrimsonRed,
                            fontWeight = FontWeight.Black,
                            fontSize = 19.sp,
                            letterSpacing = 1.2.sp,
                            modifier = Modifier.testTag("rewards_result_title")
                        )

                        Text(
                            text = strings.rewardsStageHpFmt(
                                summary.stageNumber,
                                localizedStageTitle,
                                localizedEnemyName,
                                summary.remainingHpPercent
                            ),
                            color = KemColors.TextSecondary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            modifier = Modifier.testTag("rewards_stage_hp_text")
                        )

                        Spacer(Modifier.height(6.dp))

                        // Three-Star Rating Bar (with Shining Golden Glow Animation on 100% HP!)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("rewards_stars_row")
                        ) {
                            if (summary.isGoldenPerfectStars) {
                                Canvas(modifier = Modifier.size(width = 240.dp, height = 50.dp)) {
                                    val cx = size.width / 2f
                                    val cy = size.height / 2f
                                    drawOval(
                                        brush = Brush.radialGradient(
                                            colors = listOf(
                                                Color(0x88FFEA00),
                                                Color(0x44FFB703),
                                                Color.Transparent
                                            ),
                                            center = Offset(cx, cy),
                                            radius = 120f * goldenPulse
                                        ),
                                        topLeft = Offset(cx - 120f, cy - 24f),
                                        size = androidx.compose.ui.geometry.Size(240f, 48f)
                                    )
                                    for (i in 0 until 8) {
                                        val angle = haloOrbit + i * (PI.toFloat() / 4f)
                                        val sx = cx + cos(angle) * 94f
                                        val sy = cy + sin(angle) * 18f
                                        drawCircle(
                                            color = Color(0xFFFFF8B8),
                                            radius = 3f,
                                            center = Offset(sx, sy)
                                        )
                                    }
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                for (i in 1..3) {
                                    val earned = i <= summary.earnedStars
                                    val starColor = when {
                                        earned && summary.isGoldenPerfectStars -> Color(0xFFFFEA00)
                                        earned -> KemColors.GoldCoin
                                        else -> Color(0xFF3E354E)
                                    }
                                    Icon(
                                        imageVector = if (earned) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                        contentDescription = if (earned) "Star $i Earned" else "Star $i Not Earned",
                                        tint = starColor,
                                        modifier = Modifier
                                            .size(if (summary.isGoldenPerfectStars && earned) 42.dp else 36.dp)
                                            .scale(if (summary.isGoldenPerfectStars && earned) goldenPulse else 1f)
                                    )
                                }
                            }
                        }

                        if (summary.isGoldenPerfectStars) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0x33FFEA00),
                                border = BorderStroke(1.dp, Color(0xFFFFEA00)),
                                modifier = Modifier.testTag("golden_perfect_badge")
                            ) {
                                Text(
                                    text = strings.goldenPerfectBadge,
                                    color = Color(0xFFFFF394),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.8.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RewardStatBox(strings.goldEarnedBox, "+${summary.goldEarned}", KemColors.GoldCoin, Modifier.weight(1f))
                            RewardStatBox(strings.xpGainedBox, "+${summary.xpEarned}", KemColors.ChakraPurple, Modifier.weight(1f))
                            RewardStatBox(strings.maxComboBox, "${summary.maxCombo} ${strings.hitsSuffix}", KemColors.CrimsonRed, Modifier.weight(1f))
                            RewardStatBox(strings.starsBox, "${summary.earnedStars} / 3 ★", if (summary.isGoldenPerfectStars) Color(0xFFFFEA00) else KemColors.GoldCoin, Modifier.weight(1f))
                        }

                        if (summary.newLevel > summary.oldLevel) {
                            Spacer(Modifier.height(6.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = KemColors.ChakraPurple.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, KemColors.ChakraPurple)
                            ) {
                                Text(
                                    text = strings.levelUpFmt(summary.oldLevel, summary.newLevel, summary.skillPointsGained),
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        if (summary.unlockedNextStageTitle != null) {
                            Spacer(Modifier.height(4.dp))
                            val nextText = if (nextStageObj != null) {
                                strings.unlockedNextFmt(nextStageObj.stageNumber, GameStrings.stageTitle(nextStageObj, language))
                            } else {
                                summary.unlockedNextStageTitle
                            }
                            Text(
                                text = nextText,
                                color = KemColors.EmeraldWin,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp
                            )
                        }

                        if (summary.newlyUnlockedCharacters.isNotEmpty()) {
                            Spacer(Modifier.height(2.dp))
                            val localizedChars = summary.newlyUnlockedCharacters.joinToString(", ") { rawName ->
                                CharacterCatalog.characters.find { it.name == rawName }
                                    ?.let { GameStrings.heroName(it, language) }
                                    ?: rawName
                            }
                            Text(
                                text = strings.newShinobiFmt(localizedChars),
                                color = KemColors.ChakraCyan,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp
                            )
                        }

                        if (summary.newlyUnlockedSquadSlots > 0) {
                            Spacer(Modifier.height(4.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = KemColors.ChakraCyan.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, KemColors.ChakraCyan),
                                modifier = Modifier.testTag("rewards_new_squad_badge")
                            ) {
                                Text(
                                    text = strings.newSquadSlotsFmt(summary.newlyUnlockedSquadSlots),
                                    color = KemColors.ChakraCyan,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ShinobiButton(
                                text = strings.nextStageBtn,
                                onClick = onNextStage,
                                enabled = canAdvanceNextStage,
                                primaryColor = KemColors.EmeraldWin,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("rewards_next_stage_button")
                            )
                            ShinobiButton(
                                text = strings.replayStageBtn,
                                onClick = onReplayStage,
                                primaryColor = KemColors.ChakraPurple,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("rewards_replay_button")
                            )
                            ShinobiButton(
                                text = strings.mainMenuBtn,
                                onClick = onReturnMainMenu,
                                primaryColor = Color(0xFF3E354E),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("rewards_main_menu_button")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RewardStatBox(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFF100C18),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, color = KemColors.TextSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(3.dp))
            Text(text = value, color = color, fontSize = 15.sp, fontWeight = FontWeight.Black)
        }
    }
}
