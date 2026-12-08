package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PlayerProgress
import com.example.data.SkillBranch
import com.example.data.SkillNode
import com.example.data.SkillTreeCatalog
import com.example.ui.GameStrings
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.ShinobiButton
import com.example.ui.components.VillageBackdrop
import com.example.ui.theme.KemColors

@Composable
fun SkillTreeScreen(
    progress: PlayerProgress,
    onUnlockSkill: (SkillNode) -> Unit,
    onBack: () -> Unit
) {
    val lang = progress.language
    val strings = GameStrings.forLanguage(lang)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        VillageBackdrop(scrimAlpha = 0.62f) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                ScreenTopBar(title = strings.skillTreeScreenTitle, progress = progress, onBack = onBack)

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SkillBranch.entries.forEach { branch ->
                        val branchNodes = SkillTreeCatalog.nodes.filter { it.branch == branch }.sortedBy { it.tier }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            shape = RoundedCornerShape(14.dp),
                            color = KemColors.CardSurface.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, branch.accent.copy(alpha = 0.45f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = GameStrings.branchTitle(branch, lang),
                                    color = branch.accent,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp,
                                    letterSpacing = 1.sp
                                )

                                LazyColumn(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    contentPadding = PaddingValues(bottom = 4.dp)
                                ) {
                                    items(branchNodes, key = { it.id }) { node ->
                                        val rank = progress.getSkillRank(node.id)
                                        val unlocked = rank >= 1
                                        val isMax = rank >= node.maxRank
                                        val prereqMet = node.prerequisiteId == null || progress.isSkillUnlocked(node.prerequisiteId)
                                        val cost = node.costForNextRank(rank)
                                        val canAfford = progress.skillPoints >= cost
                                        val canUpgrade = !isMax && prereqMet && canAfford

                                        Surface(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (unlocked) branch.accent.copy(alpha = 0.18f) else Color(0xFF100D18),
                                            border = BorderStroke(
                                                1.dp,
                                                if (unlocked) branch.accent else if (prereqMet) Color(0xFF473759) else Color(0xFF251F2E)
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Text(
                                                            text = "T${node.tier} • ${GameStrings.skillName(node, lang)}",
                                                            color = KemColors.TextPrimary,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            fontSize = 12.sp,
                                                            modifier = Modifier.weight(1f, fill = false)
                                                        )
                                                        Text(
                                                            text = strings.skillRankFmt(rank, node.maxRank),
                                                            color = if (isMax) KemColors.GoldCoin else branch.accent,
                                                            fontWeight = FontWeight.Black,
                                                            fontSize = 10.sp
                                                        )
                                                    }
                                                    Text(
                                                        text = GameStrings.skillEffect(node, lang),
                                                        color = branch.accent,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 10.sp
                                                    )
                                                    Spacer(Modifier.height(2.dp))
                                                    Text(
                                                        text = GameStrings.skillDesc(node, lang),
                                                        color = KemColors.TextSecondary,
                                                        fontSize = 10.sp,
                                                        lineHeight = 12.sp
                                                    )
                                                }

                                                ShinobiButton(
                                                    text = when {
                                                        isMax -> strings.maxBtn
                                                        !prereqMet -> strings.lockedBtn
                                                        else -> "$cost ${strings.spLabel}"
                                                    },
                                                    onClick = { onUnlockSkill(node) },
                                                    enabled = canUpgrade,
                                                    primaryColor = if (isMax) KemColors.GoldCoin else if (unlocked) branch.accent else KemColors.CrimsonRed,
                                                    modifier = Modifier.testTag("skill_btn_${node.id}")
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
}
