package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.audio.SoundManager
import com.example.data.AppLanguage
import com.example.data.BattleRewardSummary
import com.example.data.BijuuBeast
import com.example.data.CharacterCatalog
import com.example.data.CustomSpriteRepository
import com.example.data.EquipmentItem
import com.example.data.GameDifficulty
import com.example.data.PlayerProgress
import com.example.data.ProgressRepository
import com.example.data.ShinobiResourceItem
import com.example.data.SkillNode
import com.example.data.StageCatalog
import com.example.data.StageConfig
import com.example.engine.CombatEngine
import com.example.engine.SquadCompanionSpec
import com.example.multiplayer.MultiplayerBattleCoordinator
import com.example.multiplayer.WifiDirectManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class GearScreenMode {
    UPGRADE,
    STORE,
    RESOURCES
}

sealed class GameScreen {
    data object CharacterCreation : GameScreen()
    data object MainMenu : GameScreen()
    data object CharacterSelection : GameScreen()
    data class CharacterStatus(val mode: GearScreenMode = GearScreenMode.UPGRADE) : GameScreen()
    data object SkillTree : GameScreen()
    data object StageSelection : GameScreen()
    data class BattleArena(val stage: StageConfig) : GameScreen()
    data class Rewards(val summary: BattleRewardSummary) : GameScreen()
    data object Settings : GameScreen()
    data object SquadAndBijuu : GameScreen()
    data object LocalMultiplayer : GameScreen()
    data object MultiplayerBattle : GameScreen()
}

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ProgressRepository(application.applicationContext)
    val customSpriteRepository = CustomSpriteRepository(application.applicationContext)
    val wifiDirectManager = WifiDirectManager(application.applicationContext)
    val soundManager = SoundManager(application.applicationContext)

    val progress: StateFlow<PlayerProgress> = repository.progress
    val isProfileLoaded: StateFlow<Boolean> = repository.isLoaded

    private val _currentScreen = MutableStateFlow<GameScreen>(GameScreen.MainMenu)
    val currentScreen: StateFlow<GameScreen> = _currentScreen.asStateFlow()

    fun navigateTo(screen: GameScreen) {
        soundManager.playUiClick()
        syncAudioSettings(progress.value)
        _currentScreen.value = screen
    }

    fun createProfile(name: String, age: Int): Boolean {
        val ok = repository.createProfile(name, age)
        if (ok) {
            soundManager.playSpecial()
            _currentScreen.value = GameScreen.MainMenu
        } else {
            soundManager.playUiClick()
        }
        return ok
    }

    fun selectCharacter(characterId: String): Boolean {
        val ok = repository.selectCharacter(characterId)
        soundManager.playUiClick()
        return ok
    }

    fun unlockSkill(node: SkillNode): Boolean {
        val ok = repository.unlockSkill(node)
        if (ok) soundManager.playSpecial() else soundManager.playUiClick()
        return ok
    }

    fun buyOrEquipItem(item: EquipmentItem): Boolean {
        val ok = repository.buyOrEquipItem(item)
        if (ok) soundManager.playUiClick()
        return ok
    }

    fun upgradeEquipment(item: EquipmentItem): Boolean {
        val ok = repository.upgradeEquipment(item)
        if (ok) soundManager.playSpecial()
        return ok
    }

    fun upgradeResource(item: ShinobiResourceItem): Boolean {
        val ok = repository.upgradeResource(item)
        if (ok) soundManager.playSpecial() else soundManager.playUiClick()
        return ok
    }

    fun upgradeSquadCharacter(characterId: String): Boolean {
        val ok = repository.upgradeSquadCharacter(characterId)
        if (ok) soundManager.playSpecial() else soundManager.playUiClick()
        return ok
    }

    fun assignSquadMember(slotIndex: Int, characterId: String?): Boolean {
        val ok = repository.assignSquadMember(slotIndex, characterId)
        if (ok) soundManager.playUiClick()
        return ok
    }

    fun buyAndAssignBijuu(beast: BijuuBeast, characterId: String): Boolean {
        val ok = repository.buyAndAssignBijuu(beast, characterId)
        if (ok) soundManager.playSpecial() else soundManager.playUiClick()
        return ok
    }

    fun unequipBijuu(characterId: String): Boolean {
        val ok = repository.assignBijuuToCharacter(characterId, null)
        if (ok) soundManager.playUiClick()
        return ok
    }

    fun createCombatEngine(stage: StageConfig): CombatEngine {
        val cur = progress.value
        syncAudioSettings(cur)
        val specs = cur.activeSquadCharacterIds().map { allyId ->
            SquadCompanionSpec(
                character = CharacterCatalog.getById(allyId),
                stats = cur.computeStats(allyId),
                bijuu = cur.bijuuForCharacter(allyId),
                allyRank = cur.getSquadRank(allyId)
            )
        }
        return CombatEngine(
            stage = stage,
            playerCharacter = CharacterCatalog.getById(cur.selectedCharacterId),
            stats = cur.computeStats(cur.selectedCharacterId),
            difficulty = cur.difficulty,
            soundManager = soundManager,
            squadCompanions = specs,
            playerBijuu = cur.bijuuForCharacter(cur.selectedCharacterId)
        )
    }

    fun createMultiplayerCoordinator(): MultiplayerBattleCoordinator {
        syncAudioSettings(progress.value)
        return MultiplayerBattleCoordinator(
            wifiDirect = wifiDirectManager,
            role = wifiDirectManager.role.value,
            lobbyState = wifiDirectManager.lobbyState.value,
            soundManager = soundManager
        )
    }

    fun completeBattle(
        stage: StageConfig,
        victory: Boolean,
        maxCombo: Int,
        remainingHp: Float = if (victory) 100f else 0f,
        maxHp: Float = 100f
    ) {
        val summary = repository.recordBattleOutcome(
            stage = stage,
            victory = victory,
            maxCombo = maxCombo,
            remainingHp = remainingHp,
            maxHp = maxHp
        )
        _currentScreen.value = GameScreen.Rewards(summary)
    }

    fun startStageByIndex(index: Int) {
        val stage = StageCatalog.stages.getOrNull(index) ?: return
        if (stage.isPlayableInCurrentVersion && index <= progress.value.highestUnlockedStageIndex) {
            navigateTo(GameScreen.BattleArena(stage))
        }
    }

    fun updateSettings(
        sound: Boolean? = null,
        haptics: Boolean? = null,
        difficulty: GameDifficulty? = null,
        language: AppLanguage? = null
    ) {
        repository.updateSettings(sound, haptics, difficulty, language)
        sound?.let { soundManager.soundEnabled = it }
        haptics?.let { soundManager.hapticsEnabled = it }
        soundManager.playUiClick()
    }

    fun redeemSecretCode(code: String): Boolean {
        val ok = repository.redeemSecretCode(code)
        if (ok) soundManager.playSpecial() else soundManager.playUiClick()
        return ok
    }

    fun resetProgress() {
        soundManager.playUiClick()
        repository.resetProgress()
    }

    private fun syncAudioSettings(cur: PlayerProgress) {
        soundManager.soundEnabled = cur.soundEnabled
        soundManager.hapticsEnabled = cur.hapticsEnabled
    }

    override fun onCleared() {
        super.onCleared()
        wifiDirectManager.dispose()
    }
}
