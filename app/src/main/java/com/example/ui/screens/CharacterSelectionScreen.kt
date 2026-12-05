package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.CharacterCatalog
import com.example.data.CustomSpriteRepository
import com.example.data.PlayerProgress
import com.example.data.SpriteAnimSlot
import com.example.ui.arena.portraitResIdFor
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.ShinobiButton
import com.example.ui.components.VillageBackdrop
import com.example.ui.theme.KemColors

private data class ImporterTarget(
    val id: String,
    val name: String,
    val hasBundledSprites: Boolean
)

@Composable
fun CharacterSelectionScreen(
    progress: PlayerProgress,
    customSpriteRepository: CustomSpriteRepository,
    onSelectCharacter: (String) -> Unit,
    onBack: () -> Unit
) {
    var importTarget by remember { mutableStateOf<ImporterTarget?>(null) }
    var showMissingAssetsDialog by remember { mutableStateOf(false) }
    val spriteVersion by customSpriteRepository.version.collectAsState()

    VillageBackdrop(scrimAlpha = 0.60f) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            ScreenTopBar(title = "Shinobi Roster & Sprites", progress = progress, onBack = onBack)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Unlocked ${CharacterCatalog.playableCharacters.count { it.isUnlockedFor(progress) }} / ${CharacterCatalog.playableCharacters.size} Shinobi • Clear stages or level up to unlock more!",
                    color = KemColors.GoldCoin,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
                OutlinedButton(
                    onClick = { showMissingAssetsDialog = true },
                    border = BorderStroke(1.dp, KemColors.ChakraCyan.copy(alpha = 0.7f)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier
                        .height(34.dp)
                        .testTag("missing_assets_button")
                ) {
                    Text(
                        text = "Missing Assets & Custom Import",
                        color = KemColors.ChakraCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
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

                    @Suppress("UNUSED_VARIABLE")
                    val ver = spriteVersion
                    val importedCount = SpriteAnimSlot.entries.count {
                        customSpriteRepository.hasCustomSprite(hero.id, it)
                    }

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
                                            contentDescription = hero.name,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(2.dp)
                                                .alpha(if (isUnlocked) 1f else 0.45f)
                                        )
                                        if (!isUnlocked) {
                                            Icon(
                                                imageVector = Icons.Rounded.Lock,
                                                contentDescription = "Locked",
                                                tint = KemColors.GoldCoin,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = hero.name,
                                            color = KemColors.TextPrimary,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 15.sp,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (isUnlocked) hero.title else hero.unlockConditionText,
                                            color = if (isUnlocked) hero.chakraColor else KemColors.GoldCoin,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            text = hero.clanStyle,
                                            color = KemColors.GoldCoin,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Spacer(Modifier.height(5.dp))
                                Text(
                                    text = "Special: ${hero.abilities.specialName}",
                                    color = KemColors.TextPrimary,
                                    fontSize = 10.sp
                                )
                                Text(
                                    text = "Tech: ${hero.abilities.techniqueName}",
                                    color = KemColors.ChakraCyan,
                                    fontSize = 10.sp
                                )
                                Text(
                                    text = "Ult: ${hero.abilities.ultimateName}",
                                    color = KemColors.NeonViolet,
                                    fontSize = 10.sp
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = "HP ${hero.baseHp} • CK ${hero.baseChakra} • ATK ${hero.baseAttack} • SPD ${hero.baseSpeed}",
                                    color = KemColors.TextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        importTarget = ImporterTarget(
                                            id = hero.id,
                                            name = hero.name,
                                            hasBundledSprites = customSpriteRepository.hasBundledSprites(hero.id)
                                        )
                                    },
                                    border = BorderStroke(1.dp, KemColors.ChakraPurple.copy(alpha = 0.6f)),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(34.dp)
                                        .testTag("import_sprites_${hero.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.UploadFile,
                                        contentDescription = "Import Custom Sprites",
                                        tint = KemColors.NeonViolet,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Sprites ($importedCount/7 Custom)",
                                        color = KemColors.TextPrimary,
                                        fontSize = 11.sp
                                    )
                                }

                                when {
                                    !isUnlocked -> ShinobiButton(
                                        text = hero.unlockConditionText,
                                        onClick = {},
                                        enabled = false,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("select_char_${hero.id}")
                                    )
                                    isSelected -> ShinobiButton(
                                        text = "Active Shinobi",
                                        onClick = {},
                                        primaryColor = KemColors.ChakraPurple,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("select_char_${hero.id}")
                                    )
                                    else -> ShinobiButton(
                                        text = "Select Shinobi",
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

    importTarget?.let { target ->
        SpriteAssetImportDialog(
            target = target,
            repository = customSpriteRepository,
            onDismiss = { importTarget = null }
        )
    }

    if (showMissingAssetsDialog) {
        MissingOfficialAssetsDialog(
            repository = customSpriteRepository,
            onOpenImporter = { id, name ->
                showMissingAssetsDialog = false
                importTarget = ImporterTarget(id, name, hasBundledSprites = false)
            },
            onDismiss = { showMissingAssetsDialog = false }
        )
    }
}

@Composable
private fun MissingOfficialAssetsDialog(
    repository: CustomSpriteRepository,
    onOpenImporter: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val missingList = remember { repository.getMissingOfficialAssetsSummary() }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = KemColors.CardSurface,
            border = BorderStroke(1.5.dp, KemColors.ChakraCyan),
            modifier = Modifier.width(540.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "MISSING OFFICIAL / EXPANSION ASSETS",
                            color = KemColors.ChakraCyan,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "15 playable & boss shinobi + Konoha village assets are bundled locally. The expansion entities below have no bundled sprite sheets and can be imported locally via Photo Picker:",
                            color = KemColors.TextSecondary,
                            fontSize = 11.sp,
                            lineHeight = 14.sp
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                    }
                }
                Spacer(Modifier.height(8.dp))
                LazyColumn(
                    modifier = Modifier.height(210.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(missingList, key = { it.characterId }) { info ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF1A1426))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(
                                    text = info.characterName,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = "Missing (${info.expectedFilenames.size}/7): ${info.expectedFilenames.joinToString(", ")}",
                                    color = KemColors.GoldCoin,
                                    fontSize = 10.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Button(
                                onClick = { onOpenImporter(info.characterId, info.characterName) },
                                colors = ButtonDefaults.buttonColors(containerColor = KemColors.ChakraPurple),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("Import PNG", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpriteAssetImportDialog(
    target: ImporterTarget,
    repository: CustomSpriteRepository,
    onDismiss: () -> Unit
) {
    var pendingSlot by remember { mutableStateOf<SpriteAnimSlot?>(null) }
    var statusMsg by remember {
        mutableStateOf(
            if (target.hasBundledSprites) {
                "Bundled 2D anime sprites active. Pick PNGs below to override any animation pose locally."
            } else {
                "Official sprite sheet unavailable locally. Pick transparent PNG files via Photo Picker."
            }
        )
    }
    val version by repository.version.collectAsState()

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val slot = pendingSlot
        if (uri != null && slot != null) {
            val ok = repository.importSpriteFromUri(target.id, slot, uri)
            statusMsg = if (ok) {
                "Imported ${target.id}_${slot.key}.png locally!"
            } else {
                "Failed to decode selected image for ${slot.label}."
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = KemColors.CardSurface,
            border = BorderStroke(1.5.dp, KemColors.ChakraPurple),
            modifier = Modifier.width(520.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${target.name} • Sprite Asset Importer",
                            color = KemColors.TextPrimary,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp
                        )
                        Text(
                            text = statusMsg,
                            color = KemColors.TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                Spacer(Modifier.height(8.dp))

                @Suppress("UNUSED_VARIABLE")
                val v = version

                LazyColumn(
                    modifier = Modifier.height(210.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(SpriteAnimSlot.entries) { slot ->
                        val hasCustom = repository.hasCustomSprite(target.id, slot)
                        val expectedName = "${target.id}_${slot.key}.png"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF1A1426))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "${slot.label} ($expectedName)",
                                    color = KemColors.TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = when {
                                        hasCustom -> "Imported Custom PNG (Active)"
                                        target.hasBundledSprites -> "Bundled HD Anime Sprite Active"
                                        else -> "Missing Local Asset • Import via Photo Picker"
                                    },
                                    color = when {
                                        hasCustom -> KemColors.ChakraCyan
                                        target.hasBundledSprites -> KemColors.EmeraldWin
                                        else -> KemColors.GoldCoin
                                    },
                                    fontSize = 10.sp
                                )
                            }
                            Button(
                                onClick = {
                                    pendingSlot = slot
                                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = KemColors.ChakraPurple),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("Pick PNG", fontSize = 11.sp)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(onClick = {
                        repository.clearCustomSprites(target.id)
                        statusMsg = "Cleared custom sprites for ${target.name}."
                    }) {
                        Text("Reset to Built-in", color = KemColors.CrimsonRed, fontSize = 12.sp)
                    }
                    ShinobiButton(text = "Done", onClick = onDismiss)
                }
            }
        }
    }
}
