package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.PlayerProgress
import com.example.data.StageCatalog
import com.example.data.StageConfig
import com.example.ui.AppStrings
import com.example.ui.GameStrings
import com.example.ui.arena.portraitResIdFor
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.ShinobiButton
import com.example.ui.theme.KemColors
import kotlinx.coroutines.launch

private data class ChainNodeOffset(
    val xDp: Dp,
    val yDp: Dp
)

// Irregular winding chain coordinates across a 2460dp x 440dp interactive shinobi map
private val RANDOM_CHAIN_COORDS = listOf(
    ChainNodeOffset(28.dp, 68.dp),    // Stage 1
    ChainNodeOffset(265.dp, 18.dp),   // Stage 2
    ChainNodeOffset(505.dp, 198.dp),  // Stage 3
    ChainNodeOffset(745.dp, 64.dp),   // Stage 4
    ChainNodeOffset(990.dp, 162.dp),  // Stage 5 (BOSS)
    ChainNodeOffset(1250.dp, 20.dp),  // Stage 6
    ChainNodeOffset(1490.dp, 204.dp), // Stage 7
    ChainNodeOffset(1735.dp, 76.dp),  // Stage 8
    ChainNodeOffset(1975.dp, 194.dp), // Stage 9
    ChainNodeOffset(2215.dp, 38.dp)   // Stage 10 (FINAL BOSS)
)

@Composable
fun StageSelectionScreen(
    progress: PlayerProgress,
    onStartBattle: (StageConfig) -> Unit,
    onBack: () -> Unit
) {
    val playerPower = progress.computeStats().powerRating
    val chapters = remember { StageCatalog.stages.chunked(10) }
    val currentChapter = (progress.highestUnlockedStageIndex / 10).coerceIn(0, chapters.lastIndex)
    var selectedChapter by remember(currentChapter) { mutableIntStateOf(currentChapter) }
    val activeStages = chapters.getOrElse(selectedChapter) { chapters.first() }
    val totalStars = remember(progress.stageBestStars) {
        StageCatalog.stages.sumOf { progress.bestStarsForStage(it.id) }
    }
    val maxStars = StageCatalog.stages.size * 3
    val hScroll = rememberScrollState()
    val vScroll = rememberScrollState()
    val chapterListState = rememberLazyListState(initialFirstVisibleItemIndex = currentChapter)
    val coroutineScope = rememberCoroutineScope()

    val pulseAnim = rememberInfiniteTransition(label = "map_medallion_pulse")
    val goldenPulse = pulseAnim.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "golden_star_scale"
    )
    val bossAuraPulse = pulseAnim.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "boss_aura_pulse"
    )

    val lang = progress.language
    val strings = GameStrings.forLanguage(lang)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(modifier = Modifier.fillMaxSize()) {
            // User's dedicated Stage Progression Map background artwork
            Image(
                painter = painterResource(id = R.drawable.bg_stage_map),
                contentDescription = "KemKage Ninja World Stage Map",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Subtle atmospheric gradient scrim for crisp foreground legibility without hiding artwork
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x990A0712),
                                Color(0x4D0D0916),
                                Color(0x9909060F)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                ScreenTopBar(title = strings.stageMapTitle, progress = progress, onBack = onBack)

                // Mission summary & drag hint bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0x880B0812))
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PanTool,
                            contentDescription = null,
                            tint = KemColors.ChakraCyan,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = strings.stageDragHint,
                            color = KemColors.ChakraCyan,
                            fontWeight = FontWeight.Black,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.clearedFmt(progress.defeatedStageIds.size, StageCatalog.stages.size),
                            color = KemColors.EmeraldWin,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp
                        )
                        Text(
                            text = "★ $totalStars / $maxStars",
                            color = KemColors.GoldCoin,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp
                        )
                        Text(
                            text = "${strings.pwrLabel} $playerPower",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }

                // 50-Chapter Bar (Stages 1–500 in 10-stage groups with 1v1..1v5 labels) + Jump-to-Current
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xAA100C1A))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = KemColors.ChakraPurple.copy(alpha = 0.25f),
                        border = BorderStroke(1.dp, KemColors.ChakraCyan),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable {
                                selectedChapter = currentChapter
                                coroutineScope.launch {
                                    chapterListState.animateScrollToItem(currentChapter)
                                    hScroll.animateScrollTo(0)
                                }
                            }
                            .testTag("stage_jump_current_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.MyLocation, contentDescription = null, tint = KemColors.ChakraCyan, modifier = Modifier.size(13.dp))
                            Text(
                                text = strings.jumpCurrentStageBtn,
                                color = KemColors.ChakraCyan,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp
                            )
                        }
                    }

                    LazyRow(
                        state = chapterListState,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stage_chapters_row"),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        itemsIndexed(chapters) { chIdx, chStages ->
                            val firstStage = chStages.first()
                            val lastStage = chStages.last()
                            val isSelected = chIdx == selectedChapter
                            val isUnlocked = firstStage.index <= progress.highestUnlockedStageIndex
                            val modeTag = lastStage.vsModeBadge
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = when {
                                    isSelected -> Color(0xFFFF7A00).copy(alpha = 0.28f)
                                    isUnlocked -> Color(0xFF1A1429)
                                    else -> Color(0xFF100C18)
                                },
                                border = BorderStroke(
                                    if (isSelected) 1.5.dp else 1.dp,
                                    when {
                                        isSelected -> KemColors.GoldCoin
                                        isUnlocked -> KemColors.ChakraPurple.copy(alpha = 0.7f)
                                        else -> Color(0xFF342B44)
                                    }
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable {
                                        selectedChapter = chIdx
                                        coroutineScope.launch { hScroll.scrollTo(0) }
                                    }
                                    .testTag("chapter_tab_$chIdx")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = strings.chapterLabelFmt(firstStage.stageNumber, lastStage.stageNumber),
                                        color = if (isSelected) KemColors.GoldCoin else if (isUnlocked) Color.White else KemColors.TextSecondary,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 10.sp
                                    )
                                    Text(
                                        text = modeTag,
                                        color = if (lastStage.enemyCount > 1) KemColors.CrimsonRed else KemColors.ChakraCyan,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 9.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // Pannable / Drag-scrollable Winding Chain Progression Map for Active 10-Stage Chapter
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(hScroll, vScroll) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                hScroll.dispatchRawDelta(-dragAmount.x)
                                vScroll.dispatchRawDelta(-dragAmount.y)
                            }
                        }
                        .verticalScroll(vScroll)
                ) {
                    val mapWidth = 2470.dp
                    val mapHeight = 440.dp
                    val nodeWidth = 198.dp
                    val density = LocalDensity.current

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(hScroll)
                            .testTag("stage_progression_map")
                    ) {
                        Box(
                            modifier = Modifier
                                .width(mapWidth)
                                .height(mapHeight)
                                .padding(vertical = 8.dp)
                        ) {
                            // Winding Chakra Chain Connectors between consecutive stages in this chapter
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val nodeWpx = with(density) { nodeWidth.toPx() }
                                val medCenterYOffset = with(density) { 62.dp.toPx() }

                                for (i in 0 until activeStages.lastIndex) {
                                    val startCoord = RANDOM_CHAIN_COORDS[i]
                                    val endCoord = RANDOM_CHAIN_COORDS[i + 1]

                                    val sx = with(density) { startCoord.xDp.toPx() } + nodeWpx / 2f
                                    val sy = with(density) { startCoord.yDp.toPx() } + medCenterYOffset
                                    val ex = with(density) { endCoord.xDp.toPx() } + nodeWpx / 2f
                                    val ey = with(density) { endCoord.yDp.toPx() } + medCenterYOffset

                                    val midX = (sx + ex) / 2f
                                    val curveLift = if (i % 2 == 0) -36f else 36f
                                    val ctrlY = (sy + ey) / 2f + curveLift

                                    val path = Path().apply {
                                        moveTo(sx, sy)
                                        quadraticTo(midX, ctrlY, ex, ey)
                                    }

                                    val linkUnlocked = activeStages[i + 1].index <= progress.highestUnlockedStageIndex
                                    val linkColor = if (linkUnlocked) Color(0xFFFFB703) else Color(0xFF5A4E6E)

                                    drawPath(
                                        path = path,
                                        color = if (linkUnlocked) Color(0x66FF7A00) else Color(0x55000000),
                                        style = Stroke(width = 14f, cap = StrokeCap.Round)
                                    )
                                    drawPath(
                                        path = path,
                                        color = linkColor,
                                        style = Stroke(
                                            width = 5f,
                                            cap = StrokeCap.Round,
                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f), 0f)
                                        )
                                    )
                                }
                            }

                            // Render the 10 Stage Medallion Nodes of the Selected Chapter
                            activeStages.forEachIndexed { localIdx, stage ->
                                val coord = RANDOM_CHAIN_COORDS.getOrElse(localIdx) {
                                    ChainNodeOffset((30 + localIdx * 240).dp, 120.dp)
                                }
                                val unlocked = stage.isPlayableInCurrentVersion &&
                                    stage.index <= progress.highestUnlockedStageIndex
                                val defeated = stage.id in progress.defeatedStageIds
                                val stars = progress.bestStarsForStage(stage.id)
                                val isPerfectGolden = progress.isPerfectGoldenForStage(stage.id)
                                val isBossStage = stage.stageNumber % 5 == 0 || stage.enemy.isBoss

                                StageChainMedallionNode(
                                    stage = stage,
                                    language = lang,
                                    strings = strings,
                                    isBossStage = isBossStage,
                                    unlocked = unlocked,
                                    defeated = defeated,
                                    stars = stars,
                                    isPerfectGolden = isPerfectGolden,
                                    goldenPulse = goldenPulse,
                                    bossAuraPulse = bossAuraPulse,
                                    onStartBattle = { onStartBattle(stage) },
                                    modifier = Modifier
                                        .offset(x = coord.xDp, y = coord.yDp)
                                        .width(nodeWidth)
                                        .testTag("stage_card_${stage.stageNumber}")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StageChainMedallionNode(
    stage: StageConfig,
    language: AppLanguage,
    strings: AppStrings,
    isBossStage: Boolean,
    unlocked: Boolean,
    defeated: Boolean,
    stars: Int,
    isPerfectGolden: Boolean,
    goldenPulse: State<Float>,
    bossAuraPulse: State<Float>,
    onStartBattle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val medWidth = if (isBossStage) 152.dp else 134.dp
    val medHeight = if (isBossStage) 122.dp else 106.dp

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Medallion Emblem (matches user's Stage 1 icon shape; every 5th stage uses Crimson Boss emblem)
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(width = medWidth, height = medHeight)
                .minimumInteractiveComponentSize()
                .clickable(enabled = unlocked, onClick = onStartBattle)
        ) {
            if (isBossStage && unlocked) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val pulse = bossAuraPulse.value
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xAAFF1744).copy(alpha = 0.65f * pulse),
                                Color(0x55FF7A00).copy(alpha = 0.45f * pulse),
                                Color.Transparent
                            )
                        ),
                        radius = size.minDimension * 0.68f
                    )
                }
            }

            val medallionRes = when {
                isBossStage -> R.drawable.frame_boss_medallion
                stage.stageNumber == 1 -> R.drawable.stage_medallion_one
                else -> R.drawable.frame_stage_medallion
            }

            Image(
                painter = painterResource(id = medallionRes),
                contentDescription = "Stage ${stage.stageNumber}",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(if (unlocked) 1f else 0.48f)
            )

            // Dynamic glowing Stage Number in center for stages != 1 (Stage 1 already has baked golden "1")
            if (stage.stageNumber != 1 || isBossStage) {
                Text(
                    text = stage.stageNumber.toString(),
                    style = TextStyle(
                        brush = Brush.verticalGradient(
                            colors = if (isBossStage) {
                                listOf(Color(0xFFFFF176), Color(0xFFFF7043), Color(0xFFFF1744))
                            } else {
                                listOf(Color(0xFFFFF59D), Color(0xFFFFB703), Color(0xFFE65100))
                            }
                        ),
                        fontWeight = FontWeight.Black,
                        fontSize = when {
                            stage.stageNumber >= 100 -> 22.sp
                            stage.stageNumber >= 10 -> 28.sp
                            else -> 38.sp
                        },
                        shadow = Shadow(
                            color = Color(0xFF09040C),
                            offset = Offset(2f, 3f),
                            blurRadius = 6f
                        )
                    ),
                    modifier = Modifier
                        .padding(bottom = 10.dp)
                        .alpha(if (unlocked) 1f else 0.55f)
                )
            }

            // Boss Badge or Multi-Enemy Mode Badge (1v2..1v5) atop Medallion
            if (isBossStage || stage.enemyCount > 1) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isBossStage) Color(0xE6B00020) else Color(0xE61C1430),
                    border = BorderStroke(1.dp, if (isBossStage) KemColors.GoldCoin else KemColors.ChakraCyan),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = (-6).dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        if (isBossStage) {
                            Icon(
                                imageVector = Icons.Rounded.Whatshot,
                                contentDescription = "Boss Stage",
                                tint = Color(0xFFFFEA00),
                                modifier = Modifier.size(11.dp)
                            )
                        }
                        val topText = when {
                            stage.stageNumber == 500 -> "500 • ${stage.vsModeBadge}"
                            stage.stageNumber == 10 -> strings.finalBossBadge
                            isBossStage && stage.enemyCount > 1 -> "${strings.bossStageBadge} • ${stage.vsModeBadge}"
                            isBossStage -> strings.bossStageBadge
                            else -> if (language == AppLanguage.AR) "1 ضد ${stage.enemyCount}" else "1 vs ${stage.enemyCount}"
                        }
                        Text(
                            text = topText,
                            color = if (isBossStage) Color(0xFFFFF59D) else KemColors.ChakraCyan,
                            fontWeight = FontWeight.Black,
                            fontSize = 9.sp,
                            letterSpacing = if (language == AppLanguage.EN) 0.6.sp else 0.sp
                        )
                    }
                }
            }

            // Lock overlay for locked future stages
            if (!unlocked) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xDD110B1A),
                    border = BorderStroke(1.5.dp, KemColors.CrimsonRed),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Stage Locked",
                            tint = KemColors.GoldCoin,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Compact Mission Details & Action Capsule under the Medallion
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (unlocked) Color(0xE0130E1F) else Color(0xCC0D0A14),
            border = BorderStroke(
                if (isPerfectGolden) 1.8.dp else 1.dp,
                when {
                    isPerfectGolden -> KemColors.GoldCoin
                    isBossStage && unlocked -> KemColors.BloodRed
                    unlocked -> Color(0xFFFF9F1C).copy(alpha = 0.7f)
                    else -> Color(0xFF39304A)
                }
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Stars row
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
                                .size(15.dp)
                                .graphicsLayer {
                                    val sFactor = if (filled && isPerfectGolden) goldenPulse.value else 1f
                                    scaleX = sFactor
                                    scaleY = sFactor
                                }
                        )
                    }
                }

                Text(
                    text = GameStrings.stageTitle(stage, language),
                    color = if (unlocked) Color.White else KemColors.TextSecondary,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.padding(vertical = 2.dp)
                ) {
                    val enemyDisplayName = GameStrings.enemyName(stage.enemy, language)
                    Image(
                        painter = painterResource(id = portraitResIdFor(stage.enemy.id)),
                        contentDescription = enemyDisplayName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .border(
                                1.dp,
                                if (isBossStage) KemColors.BloodRed else KemColors.GoldCoin,
                                CircleShape
                            )
                            .alpha(if (unlocked) 1f else 0.45f)
                    )
                    Text(
                        text = "$enemyDisplayName • ${GameStrings.stageDifficulty(stage, language)}",
                        color = if (isBossStage) Color(0xFFFF8A80) else KemColors.ChakraCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = strings.unlockRewardFmt(
                        stage.rewardGold,
                        stage.rewardXp,
                        GameStrings.stageUnlockShort(stage, language)
                    ),
                    color = KemColors.GoldCoin,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(4.dp))

                val btnText = when {
                    !unlocked -> strings.lockedStageFmt(stage.stageNumber - 1)
                    defeated && isBossStage -> strings.replayBossFmt
                    defeated -> strings.replayStageFmt(stage.stageNumber)
                    isBossStage -> strings.fightBossFmt(stage.stageNumber)
                    else -> strings.fightStageFmt(stage.stageNumber)
                }

                ShinobiButton(
                    text = btnText,
                    onClick = onStartBattle,
                    enabled = unlocked,
                    primaryColor = if (isBossStage) KemColors.BloodRed else Color(0xFFFF7A00),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .testTag("stage_button_${stage.id}")
                )
            }
        }
    }
}
