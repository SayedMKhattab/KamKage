package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CharacterCatalog
import com.example.data.EquipmentCatalog
import com.example.data.EquipmentItem
import com.example.data.EquipmentSlot
import com.example.data.PlayerProgress
import com.example.ui.GearScreenMode
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.ShinobiButton
import com.example.ui.components.VillageBackdrop
import com.example.ui.theme.KemColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterStatusScreen(
    progress: PlayerProgress,
    initialMode: GearScreenMode = GearScreenMode.UPGRADE,
    onBuyOrEquip: (EquipmentItem) -> Unit,
    onUpgrade: (EquipmentItem) -> Unit,
    onBack: () -> Unit
) {
    val stats = progress.computeStats()
    val hero = CharacterCatalog.getById(progress.selectedCharacterId)
    var mode by remember(initialMode) { mutableStateOf(initialMode) }
    var selectedSlot by remember { mutableStateOf(EquipmentSlot.WEAPON) }

    val slotItems = EquipmentCatalog.items.filter { it.slot == selectedSlot }.let { list ->
        if (mode == GearScreenMode.STORE) {
            list.sortedBy { it.id in progress.ownedEquipmentIds }
        } else {
            list.sortedByDescending { it.id in progress.ownedEquipmentIds }
        }
    }

    VillageBackdrop(scrimAlpha = 0.62f) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            ScreenTopBar(
                title = if (mode == GearScreenMode.STORE) "Shinobi Store" else "Gear Upgrade Forge",
                progress = progress,
                onBack = onBack
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(0.92f)
                        .fillMaxHeight(),
                    shape = RoundedCornerShape(14.dp),
                    color = KemColors.CardSurface.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, KemColors.CardBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = hero.name.uppercase(),
                                color = KemColors.TextPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "Combat Power: ${stats.powerRating}",
                                color = KemColors.GoldCoin,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Spacer(Modifier.height(8.dp))

                            StatRow("Max HP", "${stats.maxHp}", KemColors.CrimsonRed)
                            StatRow("Max Chakra", "${stats.maxChakra}", KemColors.ChakraPurple)
                            StatRow("Attack Power", "${stats.attack}", KemColors.GoldCoin)
                            StatRow("Defense", "${stats.defense}", KemColors.ChakraCyan)
                            StatRow("Speed", "${stats.speed}", KemColors.EmeraldWin)
                            StatRow("Crit Chance", "${(stats.critChance * 100).toInt()}%", KemColors.NeonViolet)
                            StatRow("Chakra Regen", "${"%.1f".format(stats.chakraRegenPerSec)}/s", KemColors.ChakraCyan)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ShinobiButton(
                                text = "Gear Forge",
                                onClick = { mode = GearScreenMode.UPGRADE },
                                primaryColor = if (mode == GearScreenMode.UPGRADE) KemColors.CrimsonRed else Color(0xFF2D253B),
                                modifier = Modifier.weight(1f).testTag("mode_upgrade_tab")
                            )
                            ShinobiButton(
                                text = "Store",
                                onClick = { mode = GearScreenMode.STORE },
                                primaryColor = if (mode == GearScreenMode.STORE) KemColors.GoldCoin else Color(0xFF2D253B),
                                modifier = Modifier.weight(1f).testTag("mode_store_tab")
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1.48f)
                        .fillMaxHeight()
                ) {
                    SecondaryTabRow(
                        selectedTabIndex = selectedSlot.ordinal,
                        containerColor = KemColors.CardSurface.copy(alpha = 0.92f),
                        contentColor = KemColors.CrimsonRed
                    ) {
                        EquipmentSlot.entries.forEach { slot ->
                            Tab(
                                selected = selectedSlot == slot,
                                onClick = { selectedSlot = slot },
                                text = {
                                    Text(
                                        text = slot.label.uppercase(),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(slotItems, key = { it.id }) { item ->
                            val owned = item.id in progress.ownedEquipmentIds
                            val equipped = item.id in setOf(
                                progress.equippedWeaponId,
                                progress.equippedArmorId,
                                progress.equippedTalismanId
                            )
                            val lv = progress.getEquipmentLevel(item.id)
                            val upgradeCost = item.upgradeCost(lv)
                            val isMax = lv >= EquipmentCatalog.maxLevel

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = KemColors.CardSurface.copy(alpha = 0.94f),
                                border = BorderStroke(
                                    1.dp,
                                    if (equipped) KemColors.CrimsonRed else KemColors.CardBorder
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = item.name,
                                                color = KemColors.TextPrimary,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 14.sp
                                            )
                                            if (owned) {
                                                Text(
                                                    text = "LV $lv/${EquipmentCatalog.maxLevel}",
                                                    color = KemColors.GoldCoin,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp
                                                )
                                            }
                                        }
                                        Text(
                                            text = item.description,
                                            color = KemColors.TextSecondary,
                                            fontSize = 11.sp
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = buildEquipmentBonusesText(item, lv),
                                            color = KemColors.NeonViolet,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (!owned) {
                                            ShinobiButton(
                                                text = "Buy ${item.purchasePrice}G",
                                                onClick = { onBuyOrEquip(item) },
                                                enabled = progress.gold >= item.purchasePrice,
                                                primaryColor = KemColors.GoldCoin,
                                                modifier = Modifier.testTag("buy_item_${item.id}")
                                            )
                                        } else {
                                            ShinobiButton(
                                                text = if (equipped) "Equipped" else "Equip",
                                                onClick = { onBuyOrEquip(item) },
                                                enabled = !equipped,
                                                primaryColor = KemColors.ChakraPurple
                                            )
                                            ShinobiButton(
                                                text = if (isMax) "MAX" else "Up ${upgradeCost}G",
                                                onClick = { onUpgrade(item) },
                                                enabled = !isMax && progress.gold >= upgradeCost,
                                                primaryColor = KemColors.CrimsonRed,
                                                modifier = Modifier.testTag("upgrade_item_${item.id}")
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
    }
}

@Composable
private fun StatRow(label: String, value: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = KemColors.TextSecondary, fontSize = 12.sp)
        Text(text = value, color = color, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
    }
}

private fun buildEquipmentBonusesText(item: EquipmentItem, lv: Int): String {
    val parts = mutableListOf<String>()
    val atk = item.atkAt(lv)
    val def = item.defAt(lv)
    val hp = item.hpAt(lv)
    val ck = item.chakraAt(lv)
    if (atk > 0) parts += "+$atk ATK"
    if (def > 0) parts += "+$def DEF"
    if (hp > 0) parts += "+$hp HP"
    if (ck > 0) parts += "+$ck CK"
    if (item.bonusCrit > 0f) parts += "+${(item.bonusCrit * 100).toInt()}% CRIT"
    if (item.bonusRegenPct > 0f) parts += "+${(item.bonusRegenPct * 100).toInt()}% REGEN"
    return parts.joinToString("  •  ")
}
