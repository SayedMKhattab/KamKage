package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.ProgressRepository
import com.example.ui.GameStrings
import com.example.ui.components.ShinobiButton
import com.example.ui.components.VillageBackdrop
import com.example.ui.theme.KemColors

@Composable
fun CharacterCreationScreen(
    language: AppLanguage = AppLanguage.EN,
    onChangeLanguage: (AppLanguage) -> Unit = {},
    onCreateProfile: (name: String, age: Int) -> Boolean
) {
    var name by remember { mutableStateOf("") }
    var ageText by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val strings = GameStrings.forLanguage(language)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        VillageBackdrop(scrimAlpha = 0.36f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xD9120E1D),
                    border = BorderStroke(1.5.dp, KemColors.GoldCoin.copy(alpha = 0.75f))
                ) {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 24.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                AppLanguage.entries.forEach { opt ->
                                    val active = opt == language
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (active) KemColors.ChakraCyan.copy(alpha = 0.25f) else Color(0xFF1A1426),
                                        border = BorderStroke(1.dp, if (active) KemColors.ChakraCyan else KemColors.CardBorder),
                                        modifier = Modifier
                                            .clickable { onChangeLanguage(opt) }
                                            .testTag("creation_lang_${opt.code}")
                                    ) {
                                        Text(
                                            text = opt.displayName,
                                            color = if (active) Color.White else KemColors.TextSecondary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Image(
                            painter = painterResource(id = R.drawable.img_kemkage_logo),
                            contentDescription = "KemKage Logo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .height(60.dp)
                                .testTag("kemkage_logo_image")
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = strings.creationBadge,
                            color = KemColors.GoldCoin,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp,
                            letterSpacing = if (language == AppLanguage.EN) 2.sp else 0.sp
                        )
                        Text(
                            text = strings.creationTitle,
                            color = KemColors.TextPrimary,
                            fontWeight = FontWeight.Black,
                            fontSize = 21.sp,
                            letterSpacing = if (language == AppLanguage.EN) 1.8.sp else 0.sp
                        )
                        Text(
                            text = strings.creationSubtitle,
                            color = KemColors.TextSecondary,
                            fontSize = 11.sp
                        )

                        Spacer(Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = name,
                                onValueChange = {
                                    if (it.length <= 20) name = it
                                    errorMsg = null
                                },
                                label = { Text(strings.enterNameLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                placeholder = { Text(strings.enterNamePlaceholder, color = Color.Gray) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = KemColors.GoldCoin,
                                    unfocusedBorderColor = KemColors.CardBorder,
                                    focusedLabelColor = KemColors.GoldCoin,
                                    unfocusedLabelColor = KemColors.TextSecondary,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    cursorColor = KemColors.GoldCoin
                                ),
                                modifier = Modifier
                                    .weight(1.6f)
                                    .testTag("player_name_input")
                            )

                            OutlinedTextField(
                                value = ageText,
                                onValueChange = { raw ->
                                    if (raw.length <= 8 && raw.all { it.isDigit() }) {
                                        ageText = raw
                                    }
                                    errorMsg = null
                                },
                                label = { Text(strings.enterAgeLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                placeholder = { Text(strings.enterAgePlaceholder, color = Color.Gray) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = KemColors.ChakraCyan,
                                    unfocusedBorderColor = KemColors.CardBorder,
                                    focusedLabelColor = KemColors.ChakraCyan,
                                    unfocusedLabelColor = KemColors.TextSecondary,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    cursorColor = KemColors.ChakraCyan
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("player_age_input")
                            )
                        }

                        if (errorMsg != null) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = errorMsg!!,
                                color = KemColors.BloodRed,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.testTag("creation_error_text")
                            )
                        }

                        Spacer(Modifier.height(12.dp))

                        ShinobiButton(
                            text = strings.createCharacterBtn,
                            onClick = {
                                val trimmed = name.trim()
                                val age = ageText.toIntOrNull()
                                when {
                                    trimmed.length < 2 -> errorMsg = strings.errInvalidName
                                    age == null || (age !in 5..99 && !ProgressRepository.isSecretAgeCode(age)) -> errorMsg = strings.errInvalidAge
                                    else -> {
                                        val saved = onCreateProfile(trimmed, age)
                                        if (!saved) errorMsg = strings.errInvalidProfile
                                    }
                                }
                            },
                            primaryColor = Color(0xFFFF7A00),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("create_character_button")
                        )
                    }
                }
            }
        }
    }
}
