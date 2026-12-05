package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CharacterCatalog
import com.example.data.PlayerProgress
import com.example.ui.GameStrings
import com.example.ui.arena.portraitResIdFor
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.ShinobiButton
import com.example.ui.components.VillageBackdrop
import com.example.ui.theme.KemColors

@Composable
fun CharacterSelectionScreen(
    progress: PlayerProgress,
    onSelectCharacter: (String) -> Unit,
    onBack: () -> Unit
) {
    val lang = progress.language
    val strings = GameStrings.forLanguage(lang)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        VillageBackdrop(scrimAlpha = 0.60f) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                ScreenTopBar(title = strings.rosterTitle, progress = progress, onBack = onBack)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.rosterSummaryFmt(
                            CharacterCatalog.playableCharacters.count { it.isUnlockedFor(progress) },
                            CharacterCatalog.playableCharacters.size
                        ),
                        color = KemColors.GoldCoin,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }

                LazyRow(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(end = 12.dp)
                ) {
                    items(CharacterCatalog.characters, key = { it.id }) { hero ->
                        val isUnlocked = hero.isUnlockedFor(progress)
                        val isSelected = hero.id == progress.selectedCharacterId
                        val borderCol = when {
                            isSelected -> KemColors.CrimsonRed
                            isUnlocked -> hero.chakraColor.copy(alpha = 0.75f)
                            else -> Color(0xFF3A3148)
                        }

                        val heroName = GameStrings.heroName(hero, lang)
                        val heroTitle = GameStrings.heroTitle(hero, lang)
                        val unlockCond = GameStrings.heroUnlockCondition(hero, lang)

                        Surface(
                            modifier = Modifier
                                .width(268.dp)
                                .fillMaxHeight(),
                            shape = RoundedCornerShape(14.dp),
                            color = KemColors.CardSurface.copy(alpha = if (isUnlocked) 0.94f else 0.72f),
                            border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderCol)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(width = 84.dp, height = 96.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color(0xFF14101D))
                                                .border(
                                                    1.5.dp,
                                                    if (isUnlocked) hero.chakraColor else Color.Gray,
                                                    RoundedCornerShape(12.dp)
                                                )
                                        ) {
                                            Image(
                                                painter = painterResource(id = portraitResIdFor(hero.id)),
                                                contentDescription = heroName,
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(2.dp)
                                                    .alpha(if (isUnlocked) 1f else 0.45f)
                                            )
                                            if (!isUnlocked) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Lock,
                                                    contentDescription = strings.lockedPrefix,
                                                    tint = KemColors.GoldCoin,
                                                    modifier = Modifier.size(26.dp)
                                                )
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = heroName,
                                                color = KemColors.TextPrimary,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 15.sp,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = if (isUnlocked) heroTitle else unlockCond,
                                                color = if (isUnlocked) hero.chakraColor else KemColors.GoldCoin,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "${strings.specialLabel}: ${GameStrings.specialName(hero, lang)}",
                                        color = KemColors.TextPrimary,
                                        fontSize = 10.sp
                                    )
                                    Text(
                                        text = "${strings.techniqueLabel}: ${GameStrings.techName(hero, lang)}",
                                        color = KemColors.ChakraCyan,
                                        fontSize = 10.sp
                                    )
                                    Text(
                                        text = "${strings.ultimateLabel}: ${GameStrings.ultName(hero, lang)}",
                                        color = KemColors.NeonViolet,
                                        fontSize = 10.sp
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "HP ${hero.baseHp} • CK ${hero.baseChakra} • ATK ${hero.baseAttack} • SPD ${hero.baseSpeed}",
                                        color = KemColors.TextSecondary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                when {
                                    !isUnlocked -> ShinobiButton(
                                        text = unlockCond,
                                        onClick = {},
                                        enabled = false,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("select_char_${hero.id}")
                                    )
                                    isSelected -> ShinobiButton(
                                        text = strings.activeShinobiBtn,
                                        onClick = {},
                                        primaryColor = KemColors.ChakraPurple,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("select_char_${hero.id}")
                                    )
                                    else -> ShinobiButton(
                                        text = strings.selectShinobiBtn,
                                        onClick = { onSelectCharacter(hero.id) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("select_char_${hero.id}")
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
