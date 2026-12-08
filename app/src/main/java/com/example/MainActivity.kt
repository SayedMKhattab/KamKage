package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppLanguage
import com.example.data.StageCatalog
import com.example.ui.GameScreen
import com.example.ui.GameViewModel
import com.example.ui.components.VillageBackdrop
import com.example.ui.screens.BattleArenaScreen
import com.example.ui.screens.CharacterCreationScreen
import com.example.ui.screens.CharacterSelectionScreen
import com.example.ui.screens.CharacterStatusScreen
import com.example.ui.screens.LocalMultiplayerScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.MultiplayerBattleScreen
import com.example.ui.screens.RewardsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SkillTreeScreen
import com.example.ui.screens.SquadAndBijuuScreen
import com.example.ui.screens.StageSelectionScreen
import com.example.ui.theme.KemKageTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        hideSystemBars()

        setContent {
            KemKageTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    val vm: GameViewModel = viewModel()
                    val progress by vm.progress.collectAsStateWithLifecycle()
                    val isProfileLoaded by vm.isProfileLoaded.collectAsStateWithLifecycle()
                    val screen by vm.currentScreen.collectAsStateWithLifecycle()

                    if (!isProfileLoaded) {
                        VillageBackdrop(scrimAlpha = 0.25f) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_kemkage_logo),
                                    contentDescription = "KemKage Logo",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.height(128.dp)
                                )
                            }
                        }
                        return@CompositionLocalProvider
                    }

                    if (!progress.profileCreated) {
                        CharacterCreationScreen(
                            language = progress.language,
                            onChangeLanguage = { lang -> vm.updateSettings(language = lang) },
                            onCreateProfile = vm::createProfile
                        )
                        return@CompositionLocalProvider
                    }

                    BackHandler(
                        enabled = screen !is GameScreen.MainMenu &&
                            screen !is GameScreen.CharacterCreation &&
                            screen !is GameScreen.BattleArena &&
                            screen !is GameScreen.MultiplayerBattle
                    ) {
                        if (screen is GameScreen.LocalMultiplayer) {
                            vm.wifiDirectManager.leaveRoom()
                        }
                        vm.navigateTo(GameScreen.MainMenu)
                    }

                    when (val current = screen) {
                        is GameScreen.CharacterCreation -> {
                            CharacterCreationScreen(
                                language = progress.language,
                                onChangeLanguage = { lang -> vm.updateSettings(language = lang) },
                                onCreateProfile = vm::createProfile
                            )
                        }
                        is GameScreen.MainMenu -> {
                            MainMenuScreen(
                                progress = progress,
                                onSelectCharacter = vm::selectCharacter,
                                onToggleLanguage = {
                                    val next = if (progress.language == AppLanguage.EN) AppLanguage.AR else AppLanguage.EN
                                    vm.updateSettings(language = next)
                                },
                                onNavigate = vm::navigateTo
                            )
                        }
                        is GameScreen.CharacterSelection -> {
                            CharacterSelectionScreen(
                                progress = progress,
                                onSelectCharacter = vm::selectCharacter,
                                onBack = { vm.navigateTo(GameScreen.MainMenu) }
                            )
                        }
                        is GameScreen.CharacterStatus -> {
                            CharacterStatusScreen(
                                progress = progress,
                                initialMode = current.mode,
                                onBuyOrEquip = vm::buyOrEquipItem,
                                onUpgrade = vm::upgradeEquipment,
                                onUpgradeResource = vm::upgradeResource,
                                onBack = { vm.navigateTo(GameScreen.MainMenu) }
                            )
                        }
                        is GameScreen.SkillTree -> {
                            SkillTreeScreen(
                                progress = progress,
                                onUnlockSkill = vm::unlockSkill,
                                onBack = { vm.navigateTo(GameScreen.MainMenu) }
                            )
                        }
                        is GameScreen.StageSelection -> {
                            StageSelectionScreen(
                                progress = progress,
                                onStartBattle = { stage -> vm.navigateTo(GameScreen.BattleArena(stage)) },
                                onBack = { vm.navigateTo(GameScreen.MainMenu) }
                            )
                        }
                        is GameScreen.BattleArena -> {
                            val engine = remember(
                                current.stage.id,
                                progress.selectedCharacterId,
                                progress.squadMemberIds,
                                progress.squadUpgradeLevels,
                                progress.resourceLevels,
                                progress.skillRanks
                            ) {
                                vm.createCombatEngine(current.stage)
                            }
                            val stats = remember(progress) {
                                progress.computeStats()
                            }
                            BattleArenaScreen(
                                stage = current.stage,
                                stats = stats,
                                engine = engine,
                                customSpriteRepository = vm.customSpriteRepository,
                                language = progress.language,
                                onBattleComplete = { won, maxCombo, remainingHp, maxHp ->
                                    vm.completeBattle(current.stage, won, maxCombo, remainingHp, maxHp)
                                },
                                onRetreat = { vm.navigateTo(GameScreen.StageSelection) }
                            )
                        }
                        is GameScreen.Rewards -> {
                            val nextIdx = current.summary.stageIndex + 1
                            val canAdvance = nextIdx < StageCatalog.stages.size &&
                                nextIdx <= progress.highestUnlockedStageIndex
                            RewardsScreen(
                                summary = current.summary,
                                canAdvanceNextStage = canAdvance,
                                language = progress.language,
                                onNextStage = { vm.startStageByIndex(nextIdx) },
                                onReplayStage = { vm.startStageByIndex(current.summary.stageIndex) },
                                onReturnMainMenu = { vm.navigateTo(GameScreen.MainMenu) }
                            )
                        }
                        is GameScreen.Settings -> {
                            SettingsScreen(
                                progress = progress,
                                onUpdateSound = { vm.updateSettings(sound = it) },
                                onUpdateHaptics = { vm.updateSettings(haptics = it) },
                                onUpdateDifficulty = { vm.updateSettings(difficulty = it) },
                                onUpdateLanguage = { vm.updateSettings(language = it) },
                                onRedeemCode = vm::redeemSecretCode,
                                onResetSave = vm::resetProgress,
                                onBack = { vm.navigateTo(GameScreen.MainMenu) }
                            )
                        }
                        is GameScreen.SquadAndBijuu -> {
                            SquadAndBijuuScreen(
                                progress = progress,
                                onAssignSquadMember = vm::assignSquadMember,
                                onUpgradeSquadCharacter = vm::upgradeSquadCharacter,
                                onBuyAndAssignBijuu = vm::buyAndAssignBijuu,
                                onUnequipBijuu = vm::unequipBijuu,
                                onBack = { vm.navigateTo(GameScreen.MainMenu) }
                            )
                        }
                        is GameScreen.LocalMultiplayer -> {
                            LocalMultiplayerScreen(
                                progress = progress,
                                wifiDirectManager = vm.wifiDirectManager,
                                onStartMultiplayerBattle = { vm.navigateTo(GameScreen.MultiplayerBattle) },
                                onBack = { vm.navigateTo(GameScreen.MainMenu) }
                            )
                        }
                        is GameScreen.MultiplayerBattle -> {
                            val coordinator = remember { vm.createMultiplayerCoordinator() }
                            MultiplayerBattleScreen(
                                coordinator = coordinator,
                                wifiDirectManager = vm.wifiDirectManager,
                                customSpriteRepository = vm.customSpriteRepository,
                                language = progress.language,
                                onExitToLobby = { vm.navigateTo(GameScreen.LocalMultiplayer) },
                                onExitToMenu = { vm.navigateTo(GameScreen.MainMenu) }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }
}
