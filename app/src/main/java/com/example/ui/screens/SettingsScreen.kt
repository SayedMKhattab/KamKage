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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.GameDifficulty
import com.example.data.PlayerProgress
import com.example.data.SkillTreeCatalog
import com.example.data.StageCatalog
import com.example.ui.GameStrings
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.ShinobiButton
import com.example.ui.components.VillageBackdrop
import com.example.ui.theme.KemColors

@Composable
fun SettingsScreen(
    progress: PlayerProgress,
    onUpdateSound: (Boolean) -> Unit,
    onUpdateHaptics: (Boolean) -> Unit,
    onUpdateDifficulty: (GameDifficulty) -> Unit,
    onUpdateLanguage: (AppLanguage) -> Unit = {},
    onRedeemCode: (String) -> Boolean = { false },
    onResetSave: () -> Unit,
    onBack: () -> Unit
) {
    var confirmReset by remember { mutableStateOf(false) }
    var secretCodeInput by remember { mutableStateOf("") }
    var redeemSuccess by remember { mutableStateOf<Boolean?>(null) }
    val lang = progress.language
    val strings = GameStrings.forLanguage(lang)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        VillageBackdrop(scrimAlpha = 0.62f) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                ScreenTopBar(title = strings.settingsScreenTitle, progress = progress, onBack = onBack)

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        shape = RoundedCornerShape(14.dp),
                        color = KemColors.CardSurface,
                        border = BorderStroke(1.dp, KemColors.CardBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = strings.gameplayFeedbackHeader,
                                color = KemColors.NeonViolet,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(strings.combatSoundTitle, color = KemColors.TextPrimary, fontWeight = FontWeight.Bold)
                                    Text(strings.combatSoundSub, color = KemColors.TextSecondary, fontSize = 11.sp)
                                }
                                Switch(
                                    checked = progress.soundEnabled,
                                    onCheckedChange = onUpdateSound,
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = KemColors.CrimsonRed)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(strings.hapticTitle, color = KemColors.TextPrimary, fontWeight = FontWeight.Bold)
                                    Text(strings.hapticSub, color = KemColors.TextSecondary, fontSize = 11.sp)
                                }
                                Switch(
                                    checked = progress.hapticsEnabled,
                                    onCheckedChange = onUpdateHaptics,
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = KemColors.ChakraPurple)
                                )
                            }

                            Text(
                                text = strings.languageHeader,
                                color = KemColors.ChakraCyan,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AppLanguage.entries.forEach { opt ->
                                    ShinobiButton(
                                        text = opt.displayName,
                                        onClick = { onUpdateLanguage(opt) },
                                        primaryColor = if (progress.language == opt) KemColors.ChakraCyan else Color(0xFF2D253B),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("lang_${opt.code}_button")
                                    )
                                }
                            }

                            Text(
                                text = strings.difficultyHeader,
                                color = KemColors.GoldCoin,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                GameDifficulty.entries.forEach { diff ->
                                    ShinobiButton(
                                        text = GameStrings.difficultyName(diff, lang),
                                        onClick = { onUpdateDifficulty(diff) },
                                        primaryColor = if (progress.difficulty == diff) KemColors.CrimsonRed else Color(0xFF2D253B),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .weight(0.9f)
                            .fillMaxHeight(),
                        shape = RoundedCornerShape(14.dp),
                        color = KemColors.CardSurface,
                        border = BorderStroke(1.dp, KemColors.CardBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column {
                                Text(
                                    text = strings.offlineProfileHeader,
                                    color = KemColors.ChakraCyan,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = strings.offlineProfileDesc,
                                    color = KemColors.TextSecondary,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp
                                )
                                Spacer(Modifier.height(8.dp))
                                if (progress.playerName.isNotBlank()) {
                                    Text(
                                        text = strings.shinobiProfileFmt(progress.playerName, progress.playerAge),
                                        color = KemColors.GoldCoin,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                                Text(
                                    text = strings.unlockedSkillsFmt(progress.unlockedSkillIds.size, SkillTreeCatalog.nodes.size),
                                    color = KemColors.TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = strings.stagesClearedFmt(progress.defeatedStageIds.size, StageCatalog.stages.size),
                                    color = KemColors.TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = strings.secretCodeHeader,
                                    color = KemColors.GoldCoin,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = secretCodeInput,
                                        onValueChange = { raw ->
                                            if (raw.length <= 24) {
                                                secretCodeInput = raw
                                                redeemSuccess = null
                                            }
                                        },
                                        placeholder = {
                                            Text(strings.secretCodePlaceholder, color = Color.Gray, fontSize = 11.sp)
                                        },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = KemColors.GoldCoin,
                                            unfocusedBorderColor = KemColors.CardBorder,
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White,
                                            cursorColor = KemColors.GoldCoin
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("secret_code_input")
                                    )
                                    ShinobiButton(
                                        text = strings.redeemCodeBtn,
                                        onClick = {
                                            val ok = onRedeemCode(secretCodeInput)
                                            redeemSuccess = ok
                                            if (ok) secretCodeInput = ""
                                        },
                                        primaryColor = KemColors.GoldCoin,
                                        modifier = Modifier
                                            .width(96.dp)
                                            .height(48.dp)
                                            .testTag("redeem_code_button")
                                    )
                                }
                                redeemSuccess?.let { ok ->
                                    Text(
                                        text = if (ok) strings.redeemSuccessMsg else strings.redeemInvalidMsg,
                                        color = if (ok) KemColors.EmeraldWin else KemColors.BloodRed,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        modifier = Modifier.testTag("redeem_code_status")
                                    )
                                }
                            }

                            Column {
                                if (!confirmReset) {
                                    ShinobiButton(
                                        text = strings.resetSaveBtn,
                                        onClick = { confirmReset = true },
                                        primaryColor = Color(0xFF5A182B),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                } else {
                                    Text(
                                        text = strings.confirmResetText,
                                        color = KemColors.BloodRed,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        ShinobiButton(
                                            text = strings.yesResetBtn,
                                            onClick = {
                                                confirmReset = false
                                                onResetSave()
                                            },
                                            primaryColor = KemColors.BloodRed,
                                            modifier = Modifier.weight(1f)
                                        )
                                        ShinobiButton(
                                            text = strings.cancelBtn,
                                            onClick = { confirmReset = false },
                                            primaryColor = Color(0xFF3E354E),
                                            modifier = Modifier.weight(1f)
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
