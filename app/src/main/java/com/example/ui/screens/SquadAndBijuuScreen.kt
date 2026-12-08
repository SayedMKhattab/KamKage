package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import com.example.data.AppLanguage
import com.example.data.BijuuBeast
import com.example.data.BijuuCatalog
import com.example.data.CharacterCatalog
import com.example.data.PlayerProgress
import com.example.data.SquadRules
import com.example.ui.AppStrings
import com.example.ui.GameStrings
import com.example.ui.arena.bijuuSpriteResIdFor
import com.example.ui.arena.portraitResIdFor
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.ShinobiButton
import com.example.ui.components.VillageBackdrop
import com.example.ui.theme.KemColors
import kotlin.math.roundToInt

@Composable
fun SquadAndBijuuScreen(
    progress: PlayerProgress,
    onAssignSquadMember: (slotIndex: Int, characterId: String?) -> Boolean,
    onUpgradeSquadCharacter: (characterId: String) -> Boolean = { false },
    onBuyAndAssignBijuu: (beast: BijuuBeast, characterId: String) -> Boolean,
    onUnequipBijuu: (characterId: String) -> Boolean,
    onBack: () -> Unit
) {
    val lang = progress.language
    val strings = GameStrings.forLanguage(lang)
    val unlockedChars = remember(progress.unlockedCharacterIds, progress.level, progress.defeatedStageIds) {
        CharacterCatalog.playableCharacters.filter { it.isUnlockedFor(progress) }
    }

    var targetCharId by remember(progress.selectedCharacterId) {
        mutableStateOf(progress.selectedCharacterId)
    }
    var editingSlotIndex by remember { mutableStateOf<Int?>(null) }

    val unlockedSlotCount = progress.unlockedSquadSlotCount()

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        VillageBackdrop(scrimAlpha = 0.62f) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                ScreenTopBar(
                    title = strings.squadBijuuScreenTitle,
                    progress = progress,
                    onBack = onBack
                )

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // LEFT PANEL: Auto-Fighting Squad (Lead + 4 Slots)
                    Surface(
                        modifier = Modifier
                            .weight(0.95f)
                            .fillMaxHeight()
                            .testTag("auto_squad_panel"),
                        shape = RoundedCornerShape(14.dp),
                        color = KemColors.CardSurface.copy(alpha = 0.92f),
                        border = BorderStroke(1.2.dp, KemColors.CardBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp)
                        ) {
                            Text(
                                text = strings.autoSquadHeader,
                                color = KemColors.ChakraCyan,
                                fontWeight = FontWeight.Black,
                                fontSize = 12.sp
                            )
                            Text(
                                text = strings.autoSquadSubFmt(unlockedSlotCount),
                                color = KemColors.TextSecondary,
                                fontSize = 10.sp
                            )
                            Text(
                                text = strings.mirrorRuleHint,
                                color = KemColors.GoldCoin,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp
                            )
                            Spacer(Modifier.height(6.dp))

                            LazyColumn(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("squad_slots_list"),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Lead character row
                                item {
                                    val leadChar = CharacterCatalog.getById(progress.selectedCharacterId)
                                    val leadBijuu = progress.bijuuForCharacter(leadChar.id)
                                    val leadPower = progress.computeStats(leadChar.id).powerRating
                                    SquadMemberCard(
                                        slotTitle = if (lang == AppLanguage.AR) "القائد (تحكمك)" else "LEAD (YOU)",
                                        characterName = GameStrings.heroName(leadChar, lang),
                                        characterId = leadChar.id,
                                        bijuu = leadBijuu,
                                        power = leadPower,
                                        isSelectedTarget = targetCharId == leadChar.id,
                                        isUnlocked = true,
                                        requiredLevel = 1,
                                        lang = lang,
                                        strings = strings,
                                        accent = KemColors.GoldCoin,
                                        badgeText = "P1",
                                        onCardClick = { targetCharId = leadChar.id },
                                        onEditClick = null,
                                        modifier = Modifier.testTag("squad_lead_card")
                                    )
                                }

                                // 4 AI Squad Slots
                                items(4) { slotIdx ->
                                    val reqLevel = SquadRules.requiredLevelForSlot(slotIdx)
                                    val isUnlocked = SquadRules.isSlotUnlocked(slotIdx, progress.level)
                                    val assignedId = if (isUnlocked) progress.squadMemberIds.getOrNull(slotIdx) else null
                                    val assignedChar = assignedId?.let { CharacterCatalog.getById(it) }
                                    val bijuu = assignedChar?.let { progress.bijuuForCharacter(it.id) }
                                    val allyRank = assignedChar?.let { progress.getSquadRank(it.id) } ?: 1
                                    val allyPower = assignedChar?.let {
                                        val base = progress.computeStats(it.id).powerRating
                                        (base * SquadRules.allyAtkMultiplier(allyRank)).roundToInt()
                                    } ?: 0
                                    val upgCost = SquadRules.allyUpgradeCost(allyRank)
                                    val isAllyMax = allyRank >= SquadRules.MAX_ALLY_RANK

                                    SquadMemberCard(
                                        slotTitle = "${strings.slotPrefix} ${slotIdx + 1}",
                                        characterName = assignedChar?.let { GameStrings.heroName(it, lang) }
                                            ?: strings.emptySlotLabel,
                                        characterId = assignedChar?.id,
                                        bijuu = bijuu,
                                        power = allyPower,
                                        allyRank = if (assignedChar != null) allyRank else null,
                                        upgradeCost = if (assignedChar != null && !isAllyMax) upgCost else null,
                                        canAffordUpgrade = progress.gold >= upgCost,
                                        isAllyMax = isAllyMax,
                                        onUpgradeAlly = if (assignedChar != null && !isAllyMax) {
                                            { onUpgradeSquadCharacter(assignedChar.id) }
                                        } else null,
                                        isSelectedTarget = assignedChar != null && targetCharId == assignedChar.id,
                                        isUnlocked = isUnlocked,
                                        requiredLevel = reqLevel,
                                        lang = lang,
                                        strings = strings,
                                        accent = KemColors.ChakraCyan,
                                        badgeText = strings.autoFightTag,
                                        onCardClick = {
                                            if (isUnlocked) {
                                                if (assignedChar != null) {
                                                    targetCharId = assignedChar.id
                                                } else {
                                                    editingSlotIndex = slotIdx
                                                }
                                            }
                                        },
                                        onEditClick = if (isUnlocked) {
                                            { editingSlotIndex = slotIdx }
                                        } else null,
                                        modifier = Modifier.testTag("squad_slot_$slotIdx")
                                    )
                                }
                            }
                        }
                    }

                    // RIGHT PANEL: Bijuu Beasts Shop & Bonding per Character
                    Surface(
                        modifier = Modifier
                            .weight(1.05f)
                            .fillMaxHeight()
                            .testTag("bijuu_shrine_panel"),
                        shape = RoundedCornerShape(14.dp),
                        color = KemColors.CardSurface.copy(alpha = 0.92f),
                        border = BorderStroke(1.2.dp, KemColors.GoldCoin.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Pets,
                                        contentDescription = null,
                                        tint = KemColors.GoldCoin,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = strings.bijuuShrineHeader,
                                        color = KemColors.GoldCoin,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 12.sp
                                    )
                                }
                                Text(
                                    text = strings.targetCharacterLabel,
                                    color = KemColors.TextSecondary,
                                    fontSize = 10.sp
                                )
                            }

                            Spacer(Modifier.height(6.dp))

                            // Target shinobi selector strip (Lead + Squad + Unlocked roster)
                            val orderedRoster = remember(progress.selectedCharacterId, progress.squadMemberIds, unlockedChars) {
                                val priorityIds = buildList {
                                    add(progress.selectedCharacterId)
                                    addAll(progress.activeSquadCharacterIds())
                                }.distinct()
                                val rest = unlockedChars.filter { it.id !in priorityIds }
                                priorityIds.map { CharacterCatalog.getById(it) } + rest
                            }

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(orderedRoster, key = { it.id }) { hero ->
                                    val isSelected = targetCharId == hero.id
                                    val bonded = progress.bijuuForCharacter(hero.id)
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isSelected) Color(0xFF2B1D42) else Color(0xFF130F1D),
                                        border = BorderStroke(
                                            if (isSelected) 1.5.dp else 1.dp,
                                            if (isSelected) KemColors.GoldCoin else KemColors.CardBorder
                                        ),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clickable { targetCharId = hero.id }
                                            .testTag("bijuu_target_char_${hero.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Image(
                                                painter = painterResource(id = portraitResIdFor(hero.id)),
                                                contentDescription = hero.name,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(22.dp)
                                                    .clip(CircleShape)
                                            )
                                            Column {
                                                Text(
                                                    text = GameStrings.heroName(hero, lang),
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (bonded != null) {
                                                    Text(
                                                        text = "${bonded.tails}T • ${if (lang == AppLanguage.AR) bonded.nameAr else bonded.name}",
                                                        color = bonded.glowColor,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 8.sp,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(8.dp))

                            val activeTargetBijuuId = progress.assignedBijuuByCharacter[targetCharId]
                            LazyColumn(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("bijuu_shop_list"),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(bottom = 4.dp)
                            ) {
                                items(BijuuCatalog.beasts, key = { it.id }) { beast ->
                                    val isOwned = beast.id in progress.ownedBijuuIds
                                    val isBondedToTarget = activeTargetBijuuId == beast.id
                                    val canAfford = progress.gold >= beast.priceGold

                                    BijuuShopRow(
                                        beast = beast,
                                        isOwned = isOwned,
                                        isBondedToTarget = isBondedToTarget,
                                        canAfford = canAfford,
                                        lang = lang,
                                        strings = strings,
                                        onAction = {
                                            if (isBondedToTarget) {
                                                onUnequipBijuu(targetCharId)
                                            } else {
                                                onBuyAndAssignBijuu(beast, targetCharId)
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val activeSlot = editingSlotIndex
    if (activeSlot != null) {
        AlertDialog(
            onDismissRequest = { editingSlotIndex = null },
            containerColor = KemColors.CardSurface,
            titleContentColor = Color.White,
            title = {
                Text(
                    text = "${strings.tapToAssignLabel} #${activeSlot + 1}",
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp
                )
            },
            text = {
                LazyColumn(
                    modifier = Modifier.height(210.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(unlockedChars, key = { it.id }) { hero ->
                        val bijuu = progress.bijuuForCharacter(hero.id)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF191326),
                            border = BorderStroke(1.dp, hero.chakraColor.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clickable {
                                    onAssignSquadMember(activeSlot, hero.id)
                                    targetCharId = hero.id
                                    editingSlotIndex = null
                                }
                                .testTag("pick_squad_char_${hero.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = portraitResIdFor(hero.id)),
                                    contentDescription = hero.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = GameStrings.heroName(hero, lang),
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp
                                    )
                                    val statsSummary = "${strings.pwrLabel} ${progress.computeStats(hero.id).powerRating}" +
                                        if (bijuu != null) " • ${if (lang == AppLanguage.AR) bijuu.nameAr else bijuu.name}" else ""
                                    Text(
                                        text = statsSummary,
                                        color = KemColors.GoldCoin,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onAssignSquadMember(activeSlot, null)
                        editingSlotIndex = null
                    }
                ) {
                    Text(strings.clearSlotBtn, color = KemColors.CrimsonRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingSlotIndex = null }) {
                    Text(strings.cancelBtn, color = KemColors.TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun SquadMemberCard(
    slotTitle: String,
    characterName: String,
    characterId: String?,
    bijuu: BijuuBeast?,
    power: Int,
    allyRank: Int? = null,
    upgradeCost: Int? = null,
    canAffordUpgrade: Boolean = false,
    isAllyMax: Boolean = false,
    onUpgradeAlly: (() -> Unit)? = null,
    isSelectedTarget: Boolean,
    isUnlocked: Boolean,
    requiredLevel: Int,
    lang: AppLanguage,
    strings: AppStrings,
    accent: Color,
    badgeText: String,
    onCardClick: () -> Unit,
    onEditClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(enabled = isUnlocked, onClick = onCardClick),
        shape = RoundedCornerShape(12.dp),
        color = when {
            !isUnlocked -> Color(0xFF0E0B15)
            isSelectedTarget -> Color(0xFF231838)
            else -> Color(0xFF151021)
        },
        border = BorderStroke(
            if (isSelectedTarget) 1.6.dp else 1.dp,
            when {
                !isUnlocked -> Color(0xFF332B42)
                isSelectedTarget -> KemColors.GoldCoin
                else -> accent.copy(alpha = 0.55f)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 10.dp, vertical = 8.dp)
                .alpha(if (isUnlocked) 1f else 0.62f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (!isUnlocked) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1E172B))
                        .border(1.dp, KemColors.CrimsonRed.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = KemColors.GoldCoin, modifier = Modifier.size(18.dp))
                }
            } else if (characterId != null) {
                Image(
                    painter = painterResource(id = portraitResIdFor(characterId)),
                    contentDescription = characterName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, accent, CircleShape)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1D162B))
                        .border(1.dp, accent.copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = slotTitle,
                        color = accent,
                        fontWeight = FontWeight.Black,
                        fontSize = 9.sp
                    )
                    if (isUnlocked) {
                        Surface(
                            shape = RoundedCornerShape(5.dp),
                            color = accent.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = badgeText,
                                color = accent,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 8.sp,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                    if (allyRank != null) {
                        Text(
                            text = strings.allyRankFmt(allyRank, SquadRules.MAX_ALLY_RANK),
                            color = KemColors.GoldCoin,
                            fontWeight = FontWeight.Black,
                            fontSize = 8.sp
                        )
                    }
                }

                Text(
                    text = if (isUnlocked) characterName else strings.unlockAtLevelFmt(requiredLevel),
                    color = if (isUnlocked) Color.White else KemColors.GoldCoin,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (isUnlocked && characterId != null) {
                    val sub = buildString {
                        append("${strings.pwrLabel} $power")
                        if (bijuu != null) {
                            val bName = if (lang == AppLanguage.AR) bijuu.nameAr else bijuu.name
                            append(" • $bName (${strings.tailsFmt(bijuu.tails)})")
                        }
                    }
                    Text(
                        text = sub,
                        color = bijuu?.glowColor ?: KemColors.TextSecondary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (characterId != null && allyRank != null) {
                ShinobiButton(
                    text = if (isAllyMax) strings.maxBtn else strings.trainAllyBtnFmt(upgradeCost ?: 0),
                    onClick = { onUpgradeAlly?.invoke() },
                    enabled = !isAllyMax && canAffordUpgrade && onUpgradeAlly != null,
                    primaryColor = if (isAllyMax) KemColors.GoldCoin else KemColors.EmeraldWin,
                    modifier = Modifier
                        .height(36.dp)
                        .testTag("upgrade_squad_$characterId")
                )
            }

            if (onEditClick != null) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF261D38),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onEditClick)
                        .testTag("edit_$slotTitle".lowercase().replace(" ", "_"))
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = strings.tapToAssignLabel,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BijuuShopRow(
    beast: BijuuBeast,
    isOwned: Boolean,
    isBondedToTarget: Boolean,
    canAfford: Boolean,
    lang: AppLanguage,
    strings: AppStrings,
    onAction: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bijuu_card_${beast.id}"),
        shape = RoundedCornerShape(12.dp),
        color = if (isBondedToTarget) Color(0xFF231630) else Color(0xFF130F1D),
        border = BorderStroke(
            if (isBondedToTarget) 1.6.dp else 1.dp,
            if (isBondedToTarget) beast.glowColor else beast.primaryColor.copy(alpha = 0.55f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Bijuu beast sprite preview + tail pill
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(beast.glowColor.copy(alpha = 0.25f), Color(0xFF120B1C))
                        )
                    )
                    .border(1.2.dp, beast.glowColor.copy(alpha = 0.7f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = bijuuSpriteResIdFor(beast.id)),
                    contentDescription = if (lang == AppLanguage.AR) beast.nameAr else beast.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(3.dp)
                )
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = Color(0xCC0D0914),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(2.dp)
                ) {
                    Text(
                        text = "${beast.tails}T",
                        color = beast.glowColor,
                        fontWeight = FontWeight.Black,
                        fontSize = 8.sp,
                        modifier = Modifier.padding(horizontal = 3.dp, vertical = 0.5.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (lang == AppLanguage.AR) "${beast.nameAr} • ${beast.titleAr}" else "${beast.name} • ${beast.title}",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "+${(beast.hpBonusPct * 100).roundToInt()}% HP • +${(beast.atkBonusPct * 100).roundToInt()}% ATK • +${(beast.defBonusPct * 100).roundToInt()}% DEF • +${beast.chakraRegenBonus} CK/s",
                    color = beast.glowColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (lang == AppLanguage.AR) beast.signatureSkillNameAr else beast.signatureSkillName,
                    color = KemColors.TextSecondary,
                    fontSize = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            val btnText = when {
                isBondedToTarget -> strings.unequipBijuuBtn
                isOwned -> strings.equipBijuuBtn
                else -> strings.buyBijuuForCharFmt(beast.priceGold)
            }
            val btnColor = when {
                isBondedToTarget -> Color(0xFF4A3B5C)
                isOwned -> KemColors.EmeraldWin
                else -> beast.primaryColor
            }
            ShinobiButton(
                text = btnText,
                onClick = onAction,
                enabled = isBondedToTarget || isOwned || canAfford,
                primaryColor = btnColor,
                modifier = Modifier
                    .width(102.dp)
                    .height(40.dp)
                    .testTag("bijuu_action_${beast.id}")
            )
        }
    }
}
