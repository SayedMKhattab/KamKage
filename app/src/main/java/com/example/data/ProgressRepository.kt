package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

private val Context.kemKageDataStore: DataStore<Preferences> by preferencesDataStore(name = "kemkage_save_v1")

class ProgressRepository(private val context: Context) {

    private val saveKey = stringPreferencesKey("player_progress_json")
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val persistMutex = Mutex()
    private val stateLock = Any()

    @Volatile
    private var hasLocalMutation = false

    @Volatile
    private var latestSnapshotToSave: String? = null

    private val _progress = MutableStateFlow(PlayerProgress())
    val progress: StateFlow<PlayerProgress> = _progress.asStateFlow()

    private val _isLoaded = MutableStateFlow(false)
    val isLoaded: StateFlow<Boolean> = _isLoaded.asStateFlow()

    init {
        scope.launch {
            loadBlocking()
        }
    }

    suspend fun loadBlocking() {
        if (hasLocalMutation) {
            _isLoaded.value = true
            return
        }
        val prefs = context.kemKageDataStore.data.first()
        val raw = prefs[saveKey]
        synchronized(stateLock) {
            if (!hasLocalMutation && !raw.isNullOrBlank()) {
                _progress.value = deserialize(raw)
            }
            _isLoaded.value = true
        }
    }

    private fun commitAndSave(updated: PlayerProgress) {
        val snapshot = synchronized(stateLock) {
            hasLocalMutation = true
            _progress.value = updated
            serialize(updated).also { latestSnapshotToSave = it }
        }
        scope.launch {
            persistMutex.withLock {
                val toWrite = synchronized(stateLock) { latestSnapshotToSave } ?: snapshot
                context.kemKageDataStore.edit { prefs ->
                    prefs[saveKey] = toWrite
                }
            }
        }
    }

    suspend fun persistNow(updated: PlayerProgress) {
        val snapshot = synchronized(stateLock) {
            hasLocalMutation = true
            _progress.value = updated
            serialize(updated).also { latestSnapshotToSave = it }
        }
        persistMutex.withLock {
            val toWrite = synchronized(stateLock) { latestSnapshotToSave } ?: snapshot
            context.kemKageDataStore.edit { prefs ->
                prefs[saveKey] = toWrite
            }
        }
    }

    companion object {
        private const val SECRET_UNLOCK_NUMBER = 1622005

        fun isSecretAgeCode(age: Int): Boolean = age == SECRET_UNLOCK_NUMBER
    }

    fun createProfile(name: String, age: Int): Boolean {
        val trimmed = name.trim()
        val isSecret = isSecretAgeCode(age)
        if (trimmed.length !in 2..20 || (!isSecret && age !in 5..99)) return false
        val cur = _progress.value
        val base = cur.copy(
            profileCreated = true,
            playerName = trimmed,
            playerAge = if (isSecret) 20 else age,
            unlockedCharacterIds = cur.unlockedCharacterIds + "naruto",
            selectedCharacterId = if (cur.selectedCharacterId.isBlank()) "naruto" else cur.selectedCharacterId
        )
        val updated = if (isSecret) applyDeveloperUnlock(base) else base
        commitAndSave(updated)
        return true
    }

    fun redeemSecretCode(rawCode: String): Boolean {
        val parsed = rawCode.trim().toIntOrNull() ?: return false
        if (parsed != SECRET_UNLOCK_NUMBER) return false
        val updated = applyDeveloperUnlock(_progress.value)
        commitAndSave(updated)
        return true
    }

    private fun applyDeveloperUnlock(base: PlayerProgress): PlayerProgress {
        val allHeroIds = CharacterCatalog.playableCharacters.map { it.id }.toSet()
        val defaultSquad = if (base.squadMemberIds.isNotEmpty()) {
            base.squadMemberIds.take(4)
        } else {
            CharacterCatalog.playableCharacters
                .map { it.id }
                .filter { it != base.selectedCharacterId }
                .take(4)
        }
        return base.copy(
            level = maxOf(base.level, 100),
            gold = maxOf(base.gold, 9_999_999),
            skillPoints = maxOf(base.skillPoints, 250),
            unlockedCharacterIds = base.unlockedCharacterIds + allHeroIds,
            highestUnlockedStageIndex = StageCatalog.stages.lastIndex,
            squadMemberIds = defaultSquad
        )
    }

    fun selectCharacter(characterId: String): Boolean {
        val cur = _progress.value
        val hero = CharacterCatalog.getById(characterId)
        if (!hero.isUnlockedFor(cur)) return false
        val updated = cur.copy(selectedCharacterId = hero.id)
        commitAndSave(updated)
        return true
    }

    fun unlockSkill(node: SkillNode): Boolean {
        val cur = _progress.value
        val currentRank = cur.getSkillRank(node.id)
        if (currentRank >= node.maxRank) return false
        val cost = node.costForNextRank(currentRank)
        if (cur.skillPoints < cost) return false
        if (node.prerequisiteId != null && !cur.isSkillUnlocked(node.prerequisiteId)) return false

        val newRanks = cur.skillRanks.toMutableMap().apply { put(node.id, currentRank + 1) }
        val updated = cur.copy(
            skillPoints = cur.skillPoints - cost,
            unlockedSkillIds = cur.unlockedSkillIds + node.id,
            skillRanks = newRanks
        )
        commitAndSave(updated)
        return true
    }

    fun upgradeResource(item: ShinobiResourceItem): Boolean {
        val cur = _progress.value
        val lv = cur.getResourceLevel(item.id)
        if (lv >= item.maxLevel) return false
        val cost = item.costForNext(lv)
        if (cur.gold < cost) return false

        val newResources = cur.resourceLevels.toMutableMap().apply { put(item.id, lv + 1) }
        val updated = cur.copy(
            gold = cur.gold - cost,
            resourceLevels = newResources
        )
        commitAndSave(updated)
        return true
    }

    fun upgradeSquadCharacter(characterId: String): Boolean {
        val cur = _progress.value
        val hero = CharacterCatalog.getById(characterId)
        if (!hero.isUnlockedFor(cur)) return false
        val currentRank = cur.getSquadRank(hero.id)
        if (currentRank >= SquadRules.MAX_ALLY_RANK) return false
        val cost = SquadRules.allyUpgradeCost(currentRank)
        if (cur.gold < cost) return false

        val newSquadRanks = cur.squadUpgradeLevels.toMutableMap().apply { put(hero.id, currentRank + 1) }
        val updated = cur.copy(
            gold = cur.gold - cost,
            squadUpgradeLevels = newSquadRanks
        )
        commitAndSave(updated)
        return true
    }

    fun buyOrEquipItem(item: EquipmentItem): Boolean {
        val cur = _progress.value
        if (item.id in cur.ownedEquipmentIds) {
            val updated = when (item.slot) {
                EquipmentSlot.WEAPON -> cur.copy(equippedWeaponId = item.id)
                EquipmentSlot.ARMOR -> cur.copy(equippedArmorId = item.id)
                EquipmentSlot.TALISMAN -> cur.copy(equippedTalismanId = item.id)
            }
            commitAndSave(updated)
            return true
        } else {
            if (cur.gold < item.purchasePrice) return false
            val newLevels = cur.equipmentLevels.toMutableMap().apply { put(item.id, 1) }
            val updated = cur.copy(
                gold = cur.gold - item.purchasePrice,
                ownedEquipmentIds = cur.ownedEquipmentIds + item.id,
                equipmentLevels = newLevels,
                equippedWeaponId = if (item.slot == EquipmentSlot.WEAPON) item.id else cur.equippedWeaponId,
                equippedArmorId = if (item.slot == EquipmentSlot.ARMOR) item.id else cur.equippedArmorId,
                equippedTalismanId = if (item.slot == EquipmentSlot.TALISMAN) item.id else cur.equippedTalismanId
            )
            commitAndSave(updated)
            return true
        }
    }

    fun upgradeEquipment(item: EquipmentItem): Boolean {
        val cur = _progress.value
        if (item.id !in cur.ownedEquipmentIds) return false
        val lv = cur.getEquipmentLevel(item.id)
        if (lv >= EquipmentCatalog.maxLevel) return false
        val cost = item.upgradeCost(lv)
        if (cur.gold < cost) return false

        val newLevels = cur.equipmentLevels.toMutableMap().apply { put(item.id, lv + 1) }
        val updated = cur.copy(
            gold = cur.gold - cost,
            equipmentLevels = newLevels
        )
        commitAndSave(updated)
        return true
    }

    fun assignSquadMember(slotIndex: Int, characterId: String?): Boolean {
        val cur = _progress.value
        if (!SquadRules.isSlotUnlocked(slotIndex, cur.level)) return false
        val maxSlots = SquadRules.unlockedSlotsForLevel(cur.level)
        val list = cur.squadMemberIds.toMutableList()
        while (list.size < maxSlots) {
            list.add("")
        }
        if (characterId == null) {
            list[slotIndex] = ""
            commitAndSave(cur.copy(squadMemberIds = list.filter { it.isNotBlank() }))
            return true
        }
        val hero = CharacterCatalog.getById(characterId)
        if (!hero.isUnlockedFor(cur)) return false
        val existingIdx = list.indexOf(hero.id)
        if (existingIdx >= 0 && existingIdx != slotIndex) {
            list[existingIdx] = list[slotIndex]
        }
        list[slotIndex] = hero.id
        commitAndSave(cur.copy(squadMemberIds = list.filter { it.isNotBlank() }.take(4)))
        return true
    }

    fun buyAndAssignBijuu(beast: BijuuBeast, characterId: String): Boolean {
        val cur = _progress.value
        val hero = CharacterCatalog.getById(characterId)
        val alreadyOwned = beast.id in cur.ownedBijuuIds
        if (!alreadyOwned && cur.gold < beast.priceGold) return false
        val newGold = if (alreadyOwned) cur.gold else cur.gold - beast.priceGold
        val newOwned = cur.ownedBijuuIds + beast.id
        val newAssigned = cur.assignedBijuuByCharacter.toMutableMap().apply {
            put(hero.id, beast.id)
        }
        commitAndSave(
            cur.copy(
                gold = newGold,
                ownedBijuuIds = newOwned,
                assignedBijuuByCharacter = newAssigned
            )
        )
        return true
    }

    fun assignBijuuToCharacter(characterId: String, bijuuId: String?): Boolean {
        val cur = _progress.value
        val hero = CharacterCatalog.getById(characterId)
        val newAssigned = cur.assignedBijuuByCharacter.toMutableMap()
        if (bijuuId == null) {
            newAssigned.remove(hero.id)
        } else {
            if (bijuuId !in cur.ownedBijuuIds) return false
            newAssigned[hero.id] = bijuuId
        }
        commitAndSave(cur.copy(assignedBijuuByCharacter = newAssigned))
        return true
    }

    fun recordBattleOutcome(
        stage: StageConfig,
        victory: Boolean,
        maxCombo: Int,
        remainingHp: Float = if (victory) 100f else 0f,
        maxHp: Float = 100f
    ): BattleRewardSummary {
        val cur = _progress.value
        val diffMult = cur.difficulty.rewardMultiplier
        val goldEarned = if (victory) {
            (stage.rewardGold * diffMult).toInt() + (maxCombo * 2)
        } else {
            (stage.rewardGold * 0.22f).toInt().coerceAtLeast(20)
        }
        val xpEarned = if (victory) {
            (stage.rewardXp * diffMult).toInt()
        } else {
            (stage.rewardXp * 0.25f).toInt().coerceAtLeast(18)
        }

        val oldLevel = cur.level
        var newLevel = cur.level
        var newXp = cur.xp + xpEarned
        var spGained = 0

        while (newXp >= 100 + (newLevel - 1) * 75) {
            newXp -= (100 + (newLevel - 1) * 75)
            newLevel++
            spGained++
        }

        var nextUnlockedTitle: String? = null
        var newHighest = cur.highestUnlockedStageIndex
        if (victory && stage.index >= cur.highestUnlockedStageIndex) {
            val candidate = stage.index + 1
            val nextStage = StageCatalog.stages.getOrNull(candidate)
            if (nextStage != null && nextStage.isPlayableInCurrentVersion && candidate > newHighest) {
                newHighest = candidate
                nextUnlockedTitle = "Stage ${nextStage.stageNumber}: ${nextStage.title}"
            }
        }

        val (earnedStars, isGoldenPerfect) = calculateBattleStarRating(victory, remainingHp, maxHp)
        val remainingPct = if (!victory || maxHp <= 0f) {
            0
        } else {
            ((remainingHp.coerceIn(0f, maxHp) / maxHp) * 100f).roundToInt().coerceIn(0, 100)
        }

        val updatedStars = cur.stageBestStars.toMutableMap()
        val prevBest = updatedStars[stage.id] ?: 0
        updatedStars[stage.id] = maxOf(prevBest, earnedStars)

        val updatedPerfect = if (isGoldenPerfect) {
            cur.stagePerfectStars + stage.id
        } else {
            cur.stagePerfectStars
        }

        val updatedDefeated = if (victory) cur.defeatedStageIds + stage.id else cur.defeatedStageIds

        val tempProgressForUnlock = cur.copy(
            level = newLevel,
            defeatedStageIds = updatedDefeated
        )
        val newlyUnlockedNames = mutableListOf<String>()
        val updatedChars = cur.unlockedCharacterIds.toMutableSet().apply { add("naruto") }
        CharacterCatalog.playableCharacters.forEach { hero ->
            if (hero.id !in updatedChars && hero.isUnlockedFor(tempProgressForUnlock)) {
                updatedChars.add(hero.id)
                newlyUnlockedNames.add(hero.name)
            }
        }

        val oldSlots = SquadRules.unlockedSlotsForLevel(oldLevel)
        val newSlots = SquadRules.unlockedSlotsForLevel(newLevel)
        val newlyUnlockedSquadSlots = (newSlots - oldSlots).coerceAtLeast(0)
        val updatedSquad = cur.squadMemberIds.toMutableList()
        if (updatedSquad.size < newSlots) {
            val candidates = CharacterCatalog.playableCharacters
                .filter { it.id in updatedChars || it.isUnlockedFor(tempProgressForUnlock) }
                .map { it.id }
                .filter { it != cur.selectedCharacterId && it !in updatedSquad }
            for (candId in candidates) {
                if (updatedSquad.size >= newSlots) break
                updatedSquad.add(candId)
            }
            // Fallback if player unlocked fewer unique characters than unlocked slots
            val fallbackPool = CharacterCatalog.playableCharacters
                .filter { it.id in updatedChars || it.isUnlockedFor(tempProgressForUnlock) }
                .map { it.id }
            var fbIdx = 0
            while (updatedSquad.size < newSlots && fallbackPool.isNotEmpty()) {
                val pick = fallbackPool[fbIdx % fallbackPool.size]
                updatedSquad.add(pick)
                fbIdx++
            }
        }

        val updated = cur.copy(
            level = newLevel,
            xp = newXp,
            gold = cur.gold + goldEarned,
            skillPoints = cur.skillPoints + spGained,
            unlockedCharacterIds = updatedChars,
            highestUnlockedStageIndex = newHighest,
            defeatedStageIds = updatedDefeated,
            stageBestStars = updatedStars,
            stagePerfectStars = updatedPerfect,
            totalWins = if (victory) cur.totalWins + 1 else cur.totalWins,
            squadMemberIds = updatedSquad.take(4)
        )
        commitAndSave(updated)

        return BattleRewardSummary(
            stageNumber = stage.stageNumber,
            stageTitle = stage.title,
            enemyName = stage.enemy.name,
            victory = victory,
            remainingHpPercent = remainingPct,
            earnedStars = earnedStars,
            isGoldenPerfectStars = isGoldenPerfect,
            goldEarned = goldEarned,
            xpEarned = xpEarned,
            oldLevel = oldLevel,
            newLevel = newLevel,
            skillPointsGained = spGained,
            unlockedNextStageTitle = nextUnlockedTitle,
            newlyUnlockedCharacters = newlyUnlockedNames,
            newlyUnlockedSquadSlots = newlyUnlockedSquadSlots,
            maxCombo = maxCombo,
            stageIndex = stage.index
        )
    }

    fun updateSettings(
        sound: Boolean? = null,
        haptics: Boolean? = null,
        difficulty: GameDifficulty? = null,
        language: AppLanguage? = null
    ) {
        val cur = _progress.value
        val updated = cur.copy(
            soundEnabled = sound ?: cur.soundEnabled,
            hapticsEnabled = haptics ?: cur.hapticsEnabled,
            difficulty = difficulty ?: cur.difficulty,
            language = language ?: cur.language
        )
        commitAndSave(updated)
    }

    fun resetProgress() {
        val fresh = synchronized(stateLock) {
            val cur = _progress.value
            PlayerProgress(
                profileCreated = cur.profileCreated,
                playerName = cur.playerName,
                playerAge = cur.playerAge,
                soundEnabled = cur.soundEnabled,
                hapticsEnabled = cur.hapticsEnabled,
                difficulty = cur.difficulty,
                language = cur.language
            )
        }
        commitAndSave(fresh)
    }

    internal fun serialize(p: PlayerProgress): String {
        val obj = JSONObject()
        obj.put("profileCreated", p.profileCreated)
        obj.put("playerName", p.playerName)
        obj.put("playerAge", p.playerAge)
        obj.put("level", p.level)
        obj.put("xp", p.xp)
        obj.put("gold", p.gold)
        obj.put("skillPoints", p.skillPoints)
        obj.put("unlockedSkillIds", JSONArray(p.unlockedSkillIds.toList()))
        obj.put("unlockedCharacterIds", JSONArray(p.unlockedCharacterIds.toList()))
        obj.put("selectedCharacterId", p.selectedCharacterId)
        obj.put("equippedWeaponId", p.equippedWeaponId)
        obj.put("equippedArmorId", p.equippedArmorId)
        obj.put("equippedTalismanId", p.equippedTalismanId)
        obj.put("ownedEquipmentIds", JSONArray(p.ownedEquipmentIds.toList()))
        val eqLvObj = JSONObject()
        p.equipmentLevels.forEach { (k, v) -> eqLvObj.put(k, v) }
        obj.put("equipmentLevels", eqLvObj)
        obj.put("highestUnlockedStageIndex", p.highestUnlockedStageIndex)
        obj.put("defeatedStageIds", JSONArray(p.defeatedStageIds.toList()))
        val starsObj = JSONObject()
        p.stageBestStars.forEach { (k, v) -> starsObj.put(k, v) }
        obj.put("stageBestStars", starsObj)
        obj.put("stagePerfectStars", JSONArray(p.stagePerfectStars.toList()))
        obj.put("totalWins", p.totalWins)
        obj.put("soundEnabled", p.soundEnabled)
        obj.put("hapticsEnabled", p.hapticsEnabled)
        obj.put("difficulty", p.difficulty.name)
        obj.put("language", p.language.name)
        obj.put("squadMemberIds", JSONArray(p.squadMemberIds))
        obj.put("ownedBijuuIds", JSONArray(p.ownedBijuuIds.toList()))
        val bijuuMapObj = JSONObject()
        p.assignedBijuuByCharacter.forEach { (k, v) -> bijuuMapObj.put(k, v) }
        obj.put("assignedBijuuByCharacter", bijuuMapObj)
        val skillRanksObj = JSONObject()
        p.skillRanks.forEach { (k, v) -> skillRanksObj.put(k, v) }
        obj.put("skillRanks", skillRanksObj)
        val resLvObj = JSONObject()
        p.resourceLevels.forEach { (k, v) -> resLvObj.put(k, v) }
        obj.put("resourceLevels", resLvObj)
        val squadLvObj = JSONObject()
        p.squadUpgradeLevels.forEach { (k, v) -> squadLvObj.put(k, v) }
        obj.put("squadUpgradeLevels", squadLvObj)
        return obj.toString()
    }

    internal fun deserialize(raw: String): PlayerProgress {
        return try {
            val obj = JSONObject(raw)
            val skills = mutableSetOf<String>()
            val skillArr = obj.optJSONArray("unlockedSkillIds")
            if (skillArr != null) {
                for (i in 0 until skillArr.length()) skills.add(skillArr.getString(i))
            }

            val unlockedChars = mutableSetOf("naruto")
            val charArr = obj.optJSONArray("unlockedCharacterIds")
            if (charArr != null) {
                for (i in 0 until charArr.length()) unlockedChars.add(charArr.getString(i))
            }

            val owned = mutableSetOf("iron_kunai", "genin_vest", "ash_seal")
            val ownedArr = obj.optJSONArray("ownedEquipmentIds")
            if (ownedArr != null) {
                for (i in 0 until ownedArr.length()) owned.add(ownedArr.getString(i))
            }

            val eqLevels = mutableMapOf("iron_kunai" to 1, "genin_vest" to 1, "ash_seal" to 1)
            val eqObj = obj.optJSONObject("equipmentLevels")
            if (eqObj != null) {
                val keys = eqObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    eqLevels[k] = eqObj.optInt(k, 1)
                }
            }

            val defeated = mutableSetOf<String>()
            val defArr = obj.optJSONArray("defeatedStageIds")
            if (defArr != null) {
                for (i in 0 until defArr.length()) defeated.add(defArr.getString(i))
            }

            val starsMap = mutableMapOf<String, Int>()
            val starsObj = obj.optJSONObject("stageBestStars")
            if (starsObj != null) {
                val keys = starsObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    starsMap[k] = starsObj.optInt(k, 0).coerceIn(0, 3)
                }
            }

            val perfectSet = mutableSetOf<String>()
            val perfArr = obj.optJSONArray("stagePerfectStars")
            if (perfArr != null) {
                for (i in 0 until perfArr.length()) perfectSet.add(perfArr.getString(i))
            }

            val level = obj.optInt("level", 1).coerceAtLeast(1)
            val totalWins = obj.optInt("totalWins", 0)
            val selectedId = obj.optString("selectedCharacterId", "naruto")

            // Preserve legacy profiles seamlessly when updating from earlier versions
            val hasLegacyProgress = totalWins > 0 || level > 1 || skills.isNotEmpty() || defeated.isNotEmpty()
            val profileCreated = if (obj.has("profileCreated")) {
                obj.optBoolean("profileCreated", false)
            } else {
                hasLegacyProgress
            }
            if (hasLegacyProgress && selectedId.isNotBlank()) {
                unlockedChars.add(selectedId)
            }

            val savedName = obj.optString("playerName", "")
            val savedAge = obj.optInt("playerAge", 0)

            val diffName = obj.optString("difficulty", GameDifficulty.CHUNIN.name)
            val diff = runCatching { GameDifficulty.valueOf(diffName) }.getOrDefault(GameDifficulty.CHUNIN)
            val langName = obj.optString("language", AppLanguage.EN.name)
            val lang = runCatching { AppLanguage.valueOf(langName) }.getOrDefault(AppLanguage.EN)

            val squadList = mutableListOf<String>()
            val squadArr = obj.optJSONArray("squadMemberIds")
            if (squadArr != null) {
                for (i in 0 until squadArr.length()) {
                    val sid = squadArr.optString(i, "")
                    if (sid.isNotBlank()) squadList.add(sid)
                }
            }

            val ownedBijuu = mutableSetOf<String>()
            val bijuuArr = obj.optJSONArray("ownedBijuuIds")
            if (bijuuArr != null) {
                for (i in 0 until bijuuArr.length()) {
                    val bid = bijuuArr.optString(i, "")
                    if (bid.isNotBlank()) ownedBijuu.add(bid)
                }
            }

            val bijuuMap = mutableMapOf<String, String>()
            val bijuuMapObj = obj.optJSONObject("assignedBijuuByCharacter")
            if (bijuuMapObj != null) {
                val keys = bijuuMapObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val v = bijuuMapObj.optString(k, "")
                    if (v.isNotBlank()) bijuuMap[k] = v
                }
            }

            val skillRanksMap = mutableMapOf<String, Int>()
            val skillRanksObj = obj.optJSONObject("skillRanks")
            if (skillRanksObj != null) {
                val keys = skillRanksObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val v = skillRanksObj.optInt(k, 0)
                    if (v > 0) skillRanksMap[k] = v
                }
            }

            val resLevelsMap = mutableMapOf<String, Int>()
            val resObj = obj.optJSONObject("resourceLevels")
            if (resObj != null) {
                val keys = resObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val v = resObj.optInt(k, 0)
                    if (v > 0) resLevelsMap[k] = v
                }
            }

            val squadLevelsMap = mutableMapOf<String, Int>()
            val squadLvObj = obj.optJSONObject("squadUpgradeLevels")
            if (squadLvObj != null) {
                val keys = squadLvObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val v = squadLvObj.optInt(k, 1).coerceIn(1, SquadRules.MAX_ALLY_RANK)
                    squadLevelsMap[k] = v
                }
            }

            PlayerProgress(
                profileCreated = profileCreated,
                playerName = if (profileCreated && savedName.isBlank()) "Shinobi" else savedName,
                playerAge = if (profileCreated && savedAge <= 0) 16 else savedAge,
                level = level,
                xp = obj.optInt("xp", 0).coerceAtLeast(0),
                gold = obj.optInt("gold", 160).coerceAtLeast(0),
                skillPoints = obj.optInt("skillPoints", 1).coerceAtLeast(0),
                unlockedSkillIds = skills,
                skillRanks = skillRanksMap,
                resourceLevels = resLevelsMap,
                squadUpgradeLevels = squadLevelsMap,
                unlockedCharacterIds = unlockedChars,
                selectedCharacterId = selectedId,
                equippedWeaponId = obj.optString("equippedWeaponId", "iron_kunai"),
                equippedArmorId = obj.optString("equippedArmorId", "genin_vest"),
                equippedTalismanId = obj.optString("equippedTalismanId", "ash_seal"),
                ownedEquipmentIds = owned,
                equipmentLevels = eqLevels,
                highestUnlockedStageIndex = obj.optInt("highestUnlockedStageIndex", 0)
                    .coerceIn(0, StageCatalog.stages.lastIndex),
                defeatedStageIds = defeated,
                stageBestStars = starsMap,
                stagePerfectStars = perfectSet,
                totalWins = totalWins,
                soundEnabled = obj.optBoolean("soundEnabled", true),
                hapticsEnabled = obj.optBoolean("hapticsEnabled", true),
                difficulty = diff,
                language = lang,
                squadMemberIds = squadList.take(4),
                ownedBijuuIds = ownedBijuu,
                assignedBijuuByCharacter = bijuuMap
            )
        } catch (_: Exception) {
            PlayerProgress()
        }
    }
}
