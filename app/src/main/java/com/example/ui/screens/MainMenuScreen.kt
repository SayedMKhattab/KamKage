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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CharacterCatalog
import com.example.data.PlayerProgress
import com.example.ui.GameScreen
import com.example.ui.GearScreenMode
import com.example.ui.arena.portraitResIdFor
import com.example.ui.components.ShinobiButton
import com.example.ui.components.StatPill
import com.example.ui.components.VillageBackdrop
import com.example.ui.theme.KemColors

@Composable
fun MainMenuScreen(
    progress: PlayerProgress,
    onSelectCharacter: (String) -> Boolean,
    onNavigate: (GameScreen) -> Unit
) {
    val roster = CharacterCatalog.playableCharacters
    val initialIdx = remember(progress.selectedCharacterId) {
        roster.indexOfFirst { it.id == progress.selectedCharacterId }.coerceAtLeast(0)
    }
    var browsedIndex by remember { mutableIntStateOf(initialIdx) }
    LaunchedEffect(progress.selectedCharacterId) {
        val idx = roster.indexOfFirst { it.id == progress.selectedCharacterId }
        if (idx >= 0) browsedIndex = idx
    }

    val browsedHero = roster.getOrElse(browsedIndex) { roster.first() }
    val isUnlocked = browsedHero.isUnlockedFor(progress)
    val isSelected = browsedHero.id == progress.selectedCharacterId

    val idleAnim = rememberInfiniteTransition(label = "hero_idle")
    val breath by idleAnim.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath"
    )
    val glowPulse by idleAnim.animateFloat(
        initialValue = 0.72f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    VillageBackdrop(scrimAlpha = 0.14f) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top subtle status strip (no bulky cards)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "KEMKAGE",
                        style = TextStyle(
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 24.sp,
                            letterSpacing = 3.sp,
                            shadow = Shadow(Color(0xE6000000), Offset(2f, 3f), 8f)
                        )
                    )
                    if (progress.playerName.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0x99110D1B),
                            border = BorderStroke(1.dp, KemColors.GoldCoin.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = "${progress.playerName} • Age ${progress.playerAge}",
                                color = KemColors.GoldCoin,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatPill(label = "LV ${progress.level}", accent = KemColors.ChakraPurple)
                    StatPill(label = "${progress.gold} GOLD", accent = KemColors.GoldCoin, showStar = true)
                    StatPill(label = "${progress.skillPoints} SP", accent = KemColors.CrimsonRed, showBolt = true)
                    IconButton(
                        onClick = { onNavigate(GameScreen.CharacterSelection) },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0x88140F20))
                            .testTag("custom_sprites_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.UploadFile,
                            contentDescription = "Character Roster & Sprite Importer",
                            tint = KemColors.ChakraCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Center Split: Left = Character Display + Arrows; Right = ENTER BATTLE / LOCAL MULTIPLAYER / SETTINGS
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // LEFT: Player Character Showcase
                Column(
                    modifier = Modifier
                        .weight(1.05f)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = {
                                browsedIndex = if (browsedIndex - 1 < 0) roster.lastIndex else browsedIndex - 1
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0x99120E1D))
                                .testTag("prev_character_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "Previous Character",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .widthIn(max = 200.dp)
                                .fillMaxHeight()
                                .padding(horizontal = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            // Soft chakra ground aura
                            Canvas(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 6.dp)
                                    .size(width = 140.dp, height = 26.dp)
                            ) {
                                drawOval(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            (if (isUnlocked) browsedHero.chakraColor else Color.Gray).copy(alpha = 0.55f * glowPulse),
                                            Color.Transparent
                                        )
                                    )
                                )
                            }

                            val portraitModifier = Modifier
                                .fillMaxHeight(0.92f)
                                .graphicsLayer {
                                    scaleY = 1f + breath * 0.025f
                                    scaleX = 1f - breath * 0.008f
                                    translationY = (0.5f - breath) * 7f
                                }
                                .alpha(if (isUnlocked) 1f else 0.52f)

                            val dimFilter = if (!isUnlocked) {
                                ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.2f) })
                            } else null

                            Image(
                                painter = painterResource(id = portraitResIdFor(browsedHero.id)),
                                contentDescription = browsedHero.name,
                                contentScale = ContentScale.Fit,
                                colorFilter = dimFilter,
                                modifier = portraitModifier
                            )

                            // Blink / eye-shimmer accent near face height when unlocked
                            if (isUnlocked && breath > 0.92f) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .padding(top = 34.dp)
                                        .size(width = 24.dp, height = 4.dp)
                                        .background(browsedHero.chakraColor.copy(alpha = 0.35f), CircleShape)
                                )
                            }

                            if (!isUnlocked) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xCC120B1C),
                                    border = BorderStroke(1.5.dp, KemColors.CrimsonRed),
                                    modifier = Modifier.size(46.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = "Locked Character",
                                            tint = KemColors.GoldCoin,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            }
                        }

                        IconButton(
                            onClick = {
                                browsedIndex = (browsedIndex + 1) % roster.size
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0x99120E1D))
                                .testTag("next_character_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Next Character",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }

                    // Character Name, Level underneath Name, & Select / Unlock Reason
                    Text(
                        text = browsedHero.name.uppercase(),
                        style = TextStyle(
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 17.sp,
                            letterSpacing = 1.2.sp,
                            shadow = Shadow(Color(0xF0000000), Offset(2f, 2f), 6f)
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("displayed_character_name")
                    )

                    Text(
                        text = if (isUnlocked) {
                            "Level ${progress.level} • ${browsedHero.abilities.specialName}"
                        } else {
                            "Locked • ${browsedHero.unlockConditionText}"
                        },
                        style = TextStyle(
                            color = if (isUnlocked) KemColors.GoldCoin else Color(0xFFFF758F),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            shadow = Shadow(Color(0xF0000000), Offset(1f, 2f), 5f)
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("displayed_character_subtitle")
                    )

                    Spacer(Modifier.height(6.dp))

                    if (isUnlocked) {
                        ShinobiButton(
                            text = if (isSelected) "SELECTED" else "SELECT CHARACTER",
                            onClick = { onSelectCharacter(browsedHero.id) },
                            enabled = !isSelected,
                            primaryColor = if (isSelected) KemColors.ChakraPurple else Color(0xFFFF7A00),
                            modifier = Modifier
                                .width(205.dp)
                                .height(42.dp)
                                .testTag("select_character_button")
                        )
                    } else {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xCC1B1020),
                            border = BorderStroke(1.dp, KemColors.CrimsonRed.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .width(235.dp)
                                .height(42.dp)
                                .testTag("locked_character_badge")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Locked",
                                    tint = KemColors.GoldCoin,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = browsedHero.unlockConditionText.uppercase(),
                                    color = KemColors.GoldCoin,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // RIGHT: Primary Menu Navigation (ENTER BATTLE without any card/box, LOCAL MULTIPLAYER, SETTINGS)
                Column(
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight()
                        .padding(end = 10.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.Center
                ) {
                    // 1. ENTER BATTLE — Floating glowing anime typography directly over Konoha Village (NO rectangular card/solid background!)
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { onNavigate(GameScreen.StageSelection) }
                            .padding(horizontal = 8.dp, vertical = 10.dp)
                            .testTag("enter_battle_button"),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "ENTER BATTLE",
                                style = TextStyle(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xFFFFD166),
                                            Color(0xFFFF7A00),
                                            Color(0xFFFF2A5F)
                                        )
                                    ),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 33.sp,
                                    letterSpacing = 2.5.sp,
                                    shadow = Shadow(
                                        color = Color(0xF509060E),
                                        offset = Offset(3f, 4f),
                                        blurRadius = 10f
                                    )
                                ),
                                textAlign = TextAlign.End
                            )
                            Text(
                                text = "10-STAGE SHINOBI MISSION MAP",
                                style = TextStyle(
                                    color = Color.White.copy(alpha = glowPulse),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    letterSpacing = 2.sp,
                                    shadow = Shadow(
                                        color = Color(0xF0000000),
                                        offset = Offset(2f, 2f),
                                        blurRadius = 6f
                                    )
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // 2. LOCAL MULTIPLAYER (directly under ENTER BATTLE)
                    MenuOptionPill(
                        title = "LOCAL MULTIPLAYER",
                        subtitle = "Wi-Fi Direct Offline 1v1 & 2P Co-op",
                        icon = Icons.Rounded.Wifi,
                        accent = KemColors.ChakraCyan,
                        testTag = "local_multiplayer_button",
                        onClick = { onNavigate(GameScreen.LocalMultiplayer) }
                    )

                    Spacer(Modifier.height(10.dp))

                    // 3. SETTINGS (underneath LOCAL MULTIPLAYER)
                    MenuOptionPill(
                        title = "SETTINGS",
                        subtitle = "Sound, Haptics & Difficulty",
                        icon = Icons.Rounded.Settings,
                        accent = KemColors.GoldCoin,
                        testTag = "settings_menu_button",
                        onClick = { onNavigate(GameScreen.Settings) }
                    )
                }
            }

            // BOTTOM: Three Separate Menu Options (SKILL TREE | GEAR UPGRADE | STORE)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BottomMenuTab(
                    title = "SKILL TREE",
                    badge = "${progress.skillPoints} SP",
                    icon = Icons.Rounded.AutoAwesome,
                    accent = KemColors.ChakraPurple,
                    testTag = "skill_tree_menu_button",
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(GameScreen.SkillTree) }
                )
                BottomMenuTab(
                    title = "GEAR UPGRADE",
                    badge = "FORGE",
                    icon = Icons.Rounded.Build,
                    accent = KemColors.CrimsonRed,
                    testTag = "gear_upgrade_menu_button",
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(GameScreen.CharacterStatus(GearScreenMode.UPGRADE)) }
                )
                BottomMenuTab(
                    title = "STORE",
                    badge = "${progress.gold}G",
                    icon = Icons.Rounded.ShoppingBag,
                    accent = KemColors.GoldCoin,
                    testTag = "store_menu_button",
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(GameScreen.CharacterStatus(GearScreenMode.STORE)) }
                )
            }
        }
    }
}

@Composable
private fun MenuOptionPill(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(285.dp)
            .minimumInteractiveComponentSize()
            .testTag(testTag)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = Color(0xBB110D1B),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {
            Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    letterSpacing = 1.sp
                )
                Text(
                    text = subtitle,
                    color = accent,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp
                )
            }
            Spacer(Modifier.width(10.dp))
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun BottomMenuTab(
    title: String,
    badge: String,
    icon: ImageVector,
    accent: Color,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .testTag(testTag)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = Color(0xCC110D1B),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accent,
                modifier = Modifier.size(19.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = title,
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 13.sp,
                letterSpacing = 0.8.sp
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = badge,
                color = accent,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp
            )
        }
    }
}
