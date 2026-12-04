package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PlayerProgress
import com.example.data.StageCatalog
import com.example.data.StageConfig
import com.example.ui.arena.portraitResIdFor
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.ShinobiButton
import com.example.ui.components.VillageBackdrop
import com.example.ui.theme.KemColors

@Composable
fun StageSelectionScreen(
    progress: PlayerProgress,
    onStartBattle: (StageConfig) -> Unit,
    onBack: () -> Unit
) {
    val playerPower = progress.computeStats().powerRating
    val totalStars = StageCatalog.stages.sumOf { progress.bestStarsForStage(it.id) }
    val pulseAnim = rememberInfiniteTransition(label = "map_golden_stars")
    val goldenPulse by pulseAnim.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "golden_star_scale"
    )

    VillageBackdrop(scrimAlpha = 0.52f) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            ScreenTopBar(title = "10-Stage Ninja Mission Map", progress = progress, onBack = onBack)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "PROGRESSION TRAIL (STAGE 1 → STAGE 10) • CLEARED ${progress.defeatedStageIds.size}/10",
                        color = KemColors.ChakraCyan,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "★ $totalStars / 30 STARS",
                            color = KemColors.GoldCoin,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "Power: $playerPower • ${progress.difficulty.label}",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                LazyRow(
                    contentPadding = PaddingValues(end = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("stage_progression_map")
                ) {
                    itemsIndexed(StageCatalog.stages, key = { _, st -> st.id }) { idx, stage ->
                        val unlocked = stage.isPlayableInCurrentVersion && stage.index <= progress.highestUnlockedStageIndex
                        val defeated = stage.id in progress.defeatedStageIds
                        val stars = progress.bestStarsForStage(stage.id)
                        val isPerfectGolden = progress.isPerfectGoldenForStage(stage.id)
                        val tierColor = Color(stage.rankTier.accentHex)
                        val staggerTop = if (idx % 2 == 0) 0.dp else 14.dp
                        val staggerBottom = if (idx % 2 == 0) 14.dp else 0.dp

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            Surface(
                                modifier = Modifier
                                    .width(268.dp)
                                    .fillMaxHeight()
                                    .padding(top = staggerTop, bottom = staggerBottom)
                                    .testTag("stage_card_${stage.stageNumber}"),
                                shape = RoundedCornerShape(16.dp),
                                color = if (unlocked) KemColors.CardSurface.copy(alpha = 0.94f) else Color(0xD9110D19),
                                border = BorderStroke(
                                    if (isPerfectGolden) 2.2.dp else if (stage.enemy.isBoss && unlocked) 2.dp else 1.2.dp,
                                    when {
                                        isPerfectGolden -> KemColors.GoldCoin
                                        unlocked -> tierColor
                                        else -> Color(0xFF332B42)
                                    }
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    // Header: Stage number badge + Star Rating
                                    Column {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (unlocked) tierColor.copy(alpha = 0.24f) else Color(0xFF211C2D),
                                                border = BorderStroke(1.dp, if (unlocked) tierColor else Color(0xFF3E3550))
                                            ) {
                                                Text(
                                                    text = "STAGE ${stage.stageNumber}",
                                                    color = if (unlocked) Color.White else KemColors.TextSecondary,
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = 11.sp,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }

                                            // 0..3 Stars Display
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.testTag("stage_stars_${stage.stageNumber}")
                                            ) {
                                                for (s in 1..3) {
                                                    val filled = s <= stars
                                                    Icon(
                                                        imageVector = if (filled) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                                        contentDescription = if (filled) "Earned Star" else "Empty Star",
                                                        tint = when {
                                                            filled && isPerfectGolden -> Color(0xFFFFEA00)
                                                            filled -> KemColors.GoldCoin
                                                            else -> Color(0xFF4F4563)
                                                        },
                                                        modifier = Modifier
                                                            .size(19.dp)
                                                            .scale(if (filled && isPerfectGolden) goldenPulse else 1f)
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(Modifier.height(6.dp))

                                        Text(
                                            text = stage.title,
                                            color = if (unlocked) KemColors.TextPrimary else KemColors.TextSecondary,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 15.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        Spacer(Modifier.height(6.dp))

                                        // Enemy Preview Row
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Image(
                                                    painter = painterResource(id = portraitResIdFor(stage.enemy.id)),
                                                    contentDescription = stage.enemy.name,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .size(50.dp)
                                                        .clip(CircleShape)
                                                        .background(Color(0xFF130F1D))
                                                        .border(
                                                            1.5.dp,
                                                            if (stage.enemy.isBoss) KemColors.BloodRed else tierColor,
                                                            CircleShape
                                                        )
                                                        .alpha(if (unlocked) 1f else 0.4f)
                                                )
                                                if (!unlocked) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Lock,
                                                        contentDescription = "Stage Locked",
                                                        tint = KemColors.GoldCoin,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }

                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = stage.enemy.name,
                                                        color = if (stage.enemy.isBoss) KemColors.BloodRed else KemColors.ChakraCyan,
                                                        fontWeight = FontWeight.Black,
                                                        fontSize = 12.sp,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Text(
                                                    text = "Difficulty: ${stage.difficultyLabel} • HP ${stage.enemy.maxHp}",
                                                    color = KemColors.TextSecondary,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = when {
                                                        isPerfectGolden -> "100% HP PERFECT GOLDEN!"
                                                        defeated -> "CLEARED • Replayable"
                                                        unlocked -> "READY FOR BATTLE"
                                                        else -> "Clear Stage ${stage.stageNumber - 1} to Unlock"
                                                    },
                                                    color = when {
                                                        isPerfectGolden -> Color(0xFFFFEA00)
                                                        defeated -> KemColors.EmeraldWin
                                                        unlocked -> KemColors.GoldCoin
                                                        else -> Color(0xFFFF758F)
                                                    },
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = 10.sp
                                                )
                                            }
                                        }

                                        Spacer(Modifier.height(6.dp))

                                        Text(
                                            text = "Rewards: ${stage.rewardPreview}",
                                            color = KemColors.GoldCoin,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    val buttonText = when {
                                        !unlocked -> "Locked (Stage ${stage.stageNumber - 1})"
                                        defeated && stage.enemy.isBoss -> "Replay Boss"
                                        defeated -> "Replay Stage ${stage.stageNumber}"
                                        stage.enemy.isBoss -> "Challenge Boss ${stage.stageNumber}"
                                        else -> "Fight Stage ${stage.stageNumber}"
                                    }

                                    ShinobiButton(
                                        text = buttonText,
                                        onClick = { onStartBattle(stage) },
                                        enabled = unlocked,
                                        primaryColor = if (stage.enemy.isBoss) KemColors.BloodRed else tierColor,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(40.dp)
                                            .testTag("stage_button_${stage.id}")
                                    )
                                }
                            }

                            // Path connector between stage nodes
                            if (idx < StageCatalog.stages.lastIndex) {
                                val nextUnlocked = (idx + 1) <= progress.highestUnlockedStageIndex
                                Box(
                                    modifier = Modifier
                                        .width(26.dp)
                                        .height(26.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(3.dp)
                                            .background(
                                                Brush.horizontalGradient(
                                                    listOf(
                                                        if (unlocked) KemColors.GoldCoin else Color(0xFF39304A),
                                                        if (nextUnlocked) KemColors.GoldCoin else Color(0xFF39304A)
                                                    )
                                                )
                                            )
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        tint = if (nextUnlocked) KemColors.GoldCoin else Color(0xFF564B6C),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
