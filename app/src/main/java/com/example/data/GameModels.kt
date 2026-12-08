package com.example.data

import androidx.compose.ui.graphics.Color

enum class RankTier(val order: Int, val label: String, val accentHex: Long) {
    ANBU(1, "1. ANBU", 0xFF9E9E9E),
    ELITE_NINJA(2, "2. Elite Ninjas", 0xFF7B2CBF),
    AKATSUKI(3, "3. Akatsuki-Level", 0xFFE63946),
    LEGENDARY_SHINOBI(4, "4. Legendary Shinobi", 0xFFFF9F1C),
    TAILED_BEASTS(5, "5. Tailed Beasts", 0xFFFF4D00),
    FINAL_BOSS(6, "6. Final Boss", 0xFFFF0054)
}

enum class GameDifficulty(val label: String, val enemyMultiplier: Float, val rewardMultiplier: Float) {
    GENIN("Genin (Normal)", 1.0f, 0.9f),
    CHUNIN("Chunin (Standard)", 1.28f, 1.0f),
    KAGE("Kage (Hardcore)", 1.72f, 1.40f)
}

enum class AppLanguage(val code: String, val displayName: String, val shortBadge: String) {
    EN("en", "English", "EN"),
    AR("ar", "العربية", "عربي")
}

enum class EnemyBehaviorType {
    ANBU_RUSHER,
    ELITE_BLADE,
    AKATSUKI_CASTER,
    BOSS_KAGE
}

enum class ArenaBiome {
    BLOOD_WATCHTOWER,
    CURSED_BRIDGE,
    CRIMSON_SHRINE,
    ECLIPSE_SUMMIT
}

data class CharacterAbilitySpec(
    val specialName: String,
    val specialShort: String,
    val specialChakraCost: Float,
    val specialCooldownSec: Float,
    val techniqueName: String,
    val techniqueShort: String,
    val techniqueChakraCost: Float,
    val techniqueCooldownSec: Float,
    val ultimateName: String,
    val ultimateChakraCost: Float = 75f,
    val ultimateCooldownSec: Float = 4.2f
)

data class CharacterTemplate(
    val id: String,
    val name: String,
    val title: String,
    val clanStyle: String,
    val lore: String,
    val isPlayableInCurrentVersion: Boolean,
    val primaryColor: Color,
    val chakraColor: Color,
    val baseHp: Int,
    val baseChakra: Int,
    val baseAttack: Int,
    val baseDefense: Int,
    val baseSpeed: Int,
    val transformationName: String,
    val abilities: CharacterAbilitySpec,
    val unlockLevel: Int = 1,
    val unlockStageId: String? = null,
    val unlockConditionText: String = "Free Starting Character"
) {
    fun isUnlockedFor(progress: PlayerProgress): Boolean {
        if (id == "naruto") return true
        if (id in progress.unlockedCharacterIds) return true
        if (unlockStageId != null && unlockStageId in progress.defeatedStageIds) return true
        if (unlockLevel > 1 && progress.level >= unlockLevel) return true
        return false
    }
}

object CharacterCatalog {
    val characters: List<CharacterTemplate> = listOf(
        CharacterTemplate(
            id = "naruto",
            name = "Child Naruto Uzumaki",
            title = "Hero of the Hidden Leaf",
            clanStyle = "Wind Release & Nine-Tails Chakra",
            lore = "Unpredictable Hidden Leaf shinobi wielding Rasengan, Multi Shadow Clones, and Kurama Chakra Mode.",
            isPlayableInCurrentVersion = true,
            primaryColor = Color(0xFFFF7A00),
            chakraColor = Color(0xFF4CC9F0),
            baseHp = 235,
            baseChakra = 115,
            baseAttack = 25,
            baseDefense = 11,
            baseSpeed = 102,
            transformationName = "Kurama Chakra Mode",
            abilities = CharacterAbilitySpec(
                specialName = "Rasengan",
                specialShort = "RASEN",
                specialChakraCost = 24f,
                specialCooldownSec = 1.2f,
                techniqueName = "Shadow Clone Jutsu",
                techniqueShort = "CLONE",
                techniqueChakraCost = 22f,
                techniqueCooldownSec = 3.2f,
                ultimateName = "Giant Rasenshuriken"
            ),
            unlockLevel = 1,
            unlockStageId = null,
            unlockConditionText = "Free Starting Character (Lv 1)"
        ),
        CharacterTemplate(
            id = "sakura",
            name = "Sakura Haruno",
            title = "Cherry Blossom Brawler",
            clanStyle = "Monster Strength & Medical Ninjutsu",
            lore = "Kunoichi trained by the Fifth Hokage delivering ground-shattering Cherry Blossom Impact punches and healing.",
            isPlayableInCurrentVersion = true,
            primaryColor = Color(0xFFFF4D8D),
            chakraColor = Color(0xFFFFB3C6),
            baseHp = 230,
            baseChakra = 110,
            baseAttack = 25,
            baseDefense = 12,
            baseSpeed = 101,
            transformationName = "Hundred Healings Seal",
            abilities = CharacterAbilitySpec(
                specialName = "Cherry Blossom Impact",
                specialShort = "IMPACT",
                specialChakraCost = 23f,
                specialCooldownSec = 1.25f,
                techniqueName = "Mystical Palm Heal",
                techniqueShort = "HEAL",
                techniqueChakraCost = 24f,
                techniqueCooldownSec = 3.8f,
                ultimateName = "Crimson Blossom Breaker"
            ),
            unlockLevel = 1,
            unlockStageId = "stage_2",
            unlockConditionText = "Clear Stage 2"
        ),
        CharacterTemplate(
            id = "sasuke",
            name = "Sasuke Uchiha",
            title = "Avenger of the Uchiha",
            clanStyle = "Lightning Release, Fire Style & Sharingan",
            lore = "Prodigy of the Uchiha Clan channeling Chidori, Fireball Jutsu, Sharingan evasion, and Susanoo.",
            isPlayableInCurrentVersion = true,
            primaryColor = Color(0xFF3F37C9),
            chakraColor = Color(0xFF9D4EDD),
            baseHp = 215,
            baseChakra = 105,
            baseAttack = 27,
            baseDefense = 9,
            baseSpeed = 108,
            transformationName = "Purple Susanoo Shroud",
            abilities = CharacterAbilitySpec(
                specialName = "Chidori",
                specialShort = "CHIDORI",
                specialChakraCost = 25f,
                specialCooldownSec = 1.25f,
                techniqueName = "Fire Style & Sharingan",
                techniqueShort = "SHARINGAN",
                techniqueChakraCost = 22f,
                techniqueCooldownSec = 3.1f,
                ultimateName = "Kirin Thunder Strike"
            ),
            unlockLevel = 1,
            unlockStageId = "stage_3",
            unlockConditionText = "Clear Stage 3"
        ),
        CharacterTemplate(
            id = "rock_lee",
            name = "Rock Lee",
            title = "Handsome Devil of the Leaf",
            clanStyle = "Strong Fist & Eight Inner Gates",
            lore = "Relentless taijutsu master who overwhelms foes with Leaf Hurricane kicks and Primary Lotus speed.",
            isPlayableInCurrentVersion = true,
            primaryColor = Color(0xFF2D936C),
            chakraColor = Color(0xFF80ED99),
            baseHp = 225,
            baseChakra = 100,
            baseAttack = 28,
            baseDefense = 10,
            baseSpeed = 116,
            transformationName = "Gate of Wonder",
            abilities = CharacterAbilitySpec(
                specialName = "Leaf Hurricane",
                specialShort = "WHIRL",
                specialChakraCost = 22f,
                specialCooldownSec = 1.15f,
                techniqueName = "Gate Speed Surge",
                techniqueShort = "GATES",
                techniqueChakraCost = 20f,
                techniqueCooldownSec = 3.0f,
                ultimateName = "Hidden Lotus Finale"
            ),
            unlockLevel = 1,
            unlockStageId = "stage_4",
            unlockConditionText = "Clear Stage 4"
        ),
        CharacterTemplate(
            id = "kakashi",
            name = "Kakashi Hatake",
            title = "The Copy Ninja",
            clanStyle = "Raikiri & Sharingan Copy Arts",
            lore = "Jonin tactician who strikes with piercing Lightning Blade and counters enemies with Copy Ninja techniques.",
            isPlayableInCurrentVersion = true,
            primaryColor = Color(0xFF3A7D5C),
            chakraColor = Color(0xFF48CAE4),
            baseHp = 220,
            baseChakra = 110,
            baseAttack = 26,
            baseDefense = 10,
            baseSpeed = 106,
            transformationName = "Kamui Sharingan Awakening",
            abilities = CharacterAbilitySpec(
                specialName = "Lightning Blade (Raikiri)",
                specialShort = "RAIKIRI",
                specialChakraCost = 24f,
                specialCooldownSec = 1.2f,
                techniqueName = "Copy Ninja Mirror",
                techniqueShort = "COPY",
                techniqueChakraCost = 20f,
                techniqueCooldownSec = 2.9f,
                ultimateName = "Kamui Raikiri Flash"
            ),
            unlockLevel = 1,
            unlockStageId = "stage_5",
            unlockConditionText = "Defeat Boss 5 (Kakashi)"
        ),
        CharacterTemplate(
            id = "gaara",
            name = "Gaara",
            title = "Fifth Kazekage",
            clanStyle = "Absolute Sand Defense & Coffin",
            lore = "Master of desert sand storms who crushes targets in Sand Tsunami waves and impenetrable armor.",
            isPlayableInCurrentVersion = true,
            primaryColor = Color(0xFF8C2F39),
            chakraColor = Color(0xFFE9C46A),
            baseHp = 245,
            baseChakra = 115,
            baseAttack = 25,
            baseDefense = 14,
            baseSpeed = 96,
            transformationName = "Shukaku Sand Coat",
            abilities = CharacterAbilitySpec(
                specialName = "Sand Tsunami",
                specialShort = "SAND",
                specialChakraCost = 24f,
                specialCooldownSec = 1.3f,
                techniqueName = "Sand Armor Shield",
                techniqueShort = "ARMOR",
                techniqueChakraCost = 22f,
                techniqueCooldownSec = 3.4f,
                ultimateName = "Giant Sand Burial"
            ),
            unlockLevel = 1,
            unlockStageId = "stage_6",
            unlockConditionText = "Clear Stage 6"
        ),
        CharacterTemplate(
            id = "might_guy",
            name = "Might Guy",
            title = "Konoha's Sublime Green Beast",
            clanStyle = "Eight Inner Gates Taijutsu",
            lore = "Explosive taijutsu legend unleashing Asakujaku flame punches and Hirudora shockwaves.",
            isPlayableInCurrentVersion = true,
            primaryColor = Color(0xFF1B7A43),
            chakraColor = Color(0xFF52B788),
            baseHp = 240,
            baseChakra = 105,
            baseAttack = 29,
            baseDefense = 11,
            baseSpeed = 114,
            transformationName = "Seventh Gate: Shock",
            abilities = CharacterAbilitySpec(
                specialName = "Dynamic Entry",
                specialShort = "ENTRY",
                specialChakraCost = 23f,
                specialCooldownSec = 1.15f,
                techniqueName = "Morning Peacock",
                techniqueShort = "FLAME",
                techniqueChakraCost = 23f,
                techniqueCooldownSec = 3.1f,
                ultimateName = "Daytime Tiger (Hirudora)"
            ),
            unlockLevel = 6,
            unlockStageId = null,
            unlockConditionText = "Reach Level 6"
        ),
        CharacterTemplate(
            id = "deidara",
            name = "Deidara",
            title = "Akatsuki Explosive Artist",
            clanStyle = "Explosion Release Detonating Clay",
            lore = "Rogue bomber launching homing clay birds and devastating C3 blasts across the arena.",
            isPlayableInCurrentVersion = true,
            primaryColor = Color(0xFF2B2D42),
            chakraColor = Color(0xFFFFBE0B),
            baseHp = 210,
            baseChakra = 120,
            baseAttack = 27,
            baseDefense = 9,
            baseSpeed = 104,
            transformationName = "C4 Garuda Aura",
            abilities = CharacterAbilitySpec(
                specialName = "C1 Clay Birds",
                specialShort = "CLAY",
                specialChakraCost = 22f,
                specialCooldownSec = 1.25f,
                techniqueName = "C2 Clay Mine",
                techniqueShort = "MINE",
                techniqueChakraCost = 24f,
                techniqueCooldownSec = 3.2f,
                ultimateName = "C0 Art Is An Explosion"
            ),
            unlockLevel = 1,
            unlockStageId = "stage_7",
            unlockConditionText = "Clear Stage 7"
        ),
        CharacterTemplate(
            id = "sasori",
            name = "Sasori",
            title = "Red Sand Puppet Master",
            clanStyle = "Iron Sand & Hundred Puppets",
            lore = "Akatsuki artisan controlling Iron Sand needles and toxic crimson puppet volleys.",
            isPlayableInCurrentVersion = true,
            primaryColor = Color(0xFF780000),
            chakraColor = Color(0xFFFF758F),
            baseHp = 220,
            baseChakra = 118,
            baseAttack = 26,
            baseDefense = 11,
            baseSpeed = 100,
            transformationName = "Puppet Core Unleashed",
            abilities = CharacterAbilitySpec(
                specialName = "Iron Sand Drizzle",
                specialShort = "SAND",
                specialChakraCost = 23f,
                specialCooldownSec = 1.25f,
                techniqueName = "Puppet Needle Barrage",
                techniqueShort = "PUPPET",
                techniqueChakraCost = 21f,
                techniqueCooldownSec = 3.0f,
                ultimateName = "Performance of 100 Puppets"
            ),
            unlockLevel = 7,
            unlockStageId = null,
            unlockConditionText = "Reach Level 7"
        ),
        CharacterTemplate(
            id = "kisame",
            name = "Kisame Hoshigaki",
            title = "Monster of the Hidden Mist",
            clanStyle = "Samehada & Water Shark Release",
            lore = "Tailless Tailed Beast wielding Samehada to cleave defenses and summon Water Shark Bombs.",
            isPlayableInCurrentVersion = true,
            primaryColor = Color(0xFF1D3557),
            chakraColor = Color(0xFF00B4D8),
            baseHp = 250,
            baseChakra = 120,
            baseAttack = 27,
            baseDefense = 13,
            baseSpeed = 97,
            transformationName = "Samehada Fusion",
            abilities = CharacterAbilitySpec(
                specialName = "Water Shark Bomb",
                specialShort = "SHARK",
                specialChakraCost = 25f,
                specialCooldownSec = 1.3f,
                techniqueName = "Samehada Chakra Drain",
                techniqueShort = "DRAIN",
                techniqueChakraCost = 20f,
                techniqueCooldownSec = 3.2f,
                ultimateName = "Super Shark Bomb"
            ),
            unlockLevel = 8,
            unlockStageId = null,
            unlockConditionText = "Reach Level 8"
        ),
        CharacterTemplate(
            id = "itachi",
            name = "Itachi Uchiha",
            title = "Phantom of the Akatsuki",
            clanStyle = "Mangekyo Genjutsu & Amaterasu",
            lore = "Master of Tsukuyomi illusions, inextinguishable Amaterasu black flames, and Crimson Susanoo.",
            isPlayableInCurrentVersion = true,
            primaryColor = Color(0xFF1E1420),
            chakraColor = Color(0xFFE63946),
            baseHp = 215,
            baseChakra = 125,
            baseAttack = 27,
            baseDefense = 10,
            baseSpeed = 104,
            transformationName = "Crimson Susanoo",
            abilities = CharacterAbilitySpec(
                specialName = "Amaterasu Black Flames",
                specialShort = "AMATERASU",
                specialChakraCost = 27f,
                specialCooldownSec = 1.55f,
                techniqueName = "Tsukuyomi Genjutsu",
                techniqueShort = "GENJUTSU",
                techniqueChakraCost = 24f,
                techniqueCooldownSec = 3.6f,
                ultimateName = "Totsuka Crimson Slash"
            ),
            unlockLevel = 1,
            unlockStageId = "stage_8",
            unlockConditionText = "Defeat Boss 8 (Itachi)"
        ),
        CharacterTemplate(
            id = "jiraiya",
            name = "Jiraiya",
            title = "The Toad Sage",
            clanStyle = "Sage Mode & Fire Toad Oil",
            lore = "Legendary Sannin combining Giant Rasengan, Toad Flame Bombs, and Hermit Sage vitality.",
            isPlayableInCurrentVersion = true,
            primaryColor = Color(0xFF9B2226),
            chakraColor = Color(0xFFF4A261),
            baseHp = 245,
            baseChakra = 122,
            baseAttack = 27,
            baseDefense = 12,
            baseSpeed = 100,
            transformationName = "Hermit Sage Mode",
            abilities = CharacterAbilitySpec(
                specialName = "Toad Oil Flame Bomb",
                specialShort = "OIL",
                specialChakraCost = 24f,
                specialCooldownSec = 1.25f,
                techniqueName = "Massive Rasengan",
                techniqueShort = "SAGE",
                techniqueChakraCost = 24f,
                techniqueCooldownSec = 3.2f,
                ultimateName = "Ultra-Big Ball Rasengan"
            ),
            unlockLevel = 9,
            unlockStageId = null,
            unlockConditionText = "Reach Level 9"
        ),
        CharacterTemplate(
            id = "pain",
            name = "Pain",
            title = "Leader of the Six Paths",
            clanStyle = "Rinnegan Gravity Control",
            lore = "Wielder of the Rinnegan commanding Almighty Push shockwaves and Planetary Devastation.",
            isPlayableInCurrentVersion = true,
            primaryColor = Color(0xFF2B1B30),
            chakraColor = Color(0xFFB5179E),
            baseHp = 240,
            baseChakra = 128,
            baseAttack = 28,
            baseDefense = 12,
            baseSpeed = 103,
            transformationName = "Deva Path Awakening",
            abilities = CharacterAbilitySpec(
                specialName = "Almighty Push",
                specialShort = "SHINRA",
                specialChakraCost = 26f,
                specialCooldownSec = 1.35f,
                techniqueName = "Universal Pull",
                techniqueShort = "BANSHO",
                techniqueChakraCost = 22f,
                techniqueCooldownSec = 3.2f,
                ultimateName = "Planetary Devastation"
            ),
            unlockLevel = 1,
            unlockStageId = "stage_9",
            unlockConditionText = "Defeat Boss 9 (Pain)"
        ),
        CharacterTemplate(
            id = "minato",
            name = "Minato Namikaze",
            title = "Yellow Flash of the Leaf",
            clanStyle = "Flying Raijin & Golden Rasengan",
            lore = "Fourth Hokage who teleports instantly across the battlefield with golden Flying Raijin strikes.",
            isPlayableInCurrentVersion = true,
            primaryColor = Color(0xFFFFB703),
            chakraColor = Color(0xFFFFEA00),
            baseHp = 225,
            baseChakra = 125,
            baseAttack = 28,
            baseDefense = 10,
            baseSpeed = 118,
            transformationName = "Kurama Link Mode",
            abilities = CharacterAbilitySpec(
                specialName = "Flying Raijin Flash",
                specialShort = "RAIJIN",
                specialChakraCost = 24f,
                specialCooldownSec = 1.15f,
                techniqueName = "Space-Time Kunai Mark",
                techniqueShort = "TELEPORT",
                techniqueChakraCost = 20f,
                techniqueCooldownSec = 2.7f,
                ultimateName = "Flying Raijin Level 2"
            ),
            unlockLevel = 10,
            unlockStageId = null,
            unlockConditionText = "Reach Level 10"
        ),
        CharacterTemplate(
            id = "madara",
            name = "Madara Uchiha",
            title = "Ghost of the Uchiha",
            clanStyle = "Eternal Mangekyo & Perfect Susanoo",
            lore = "Legendary Uchiha founder unleashing Majestic Destroyer Flame, meteor falls, and Perfect Susanoo.",
            isPlayableInCurrentVersion = true,
            primaryColor = Color(0xFF7A092B),
            chakraColor = Color(0xFF9D4EDD),
            baseHp = 250,
            baseChakra = 130,
            baseAttack = 30,
            baseDefense = 13,
            baseSpeed = 106,
            transformationName = "Perfect Susanoo",
            abilities = CharacterAbilitySpec(
                specialName = "Majestic Destroyer Flame",
                specialShort = "INFERNO",
                specialChakraCost = 26f,
                specialCooldownSec = 1.35f,
                techniqueName = "Uchiha Reflection",
                techniqueShort = "GUNBAI",
                techniqueChakraCost = 22f,
                techniqueCooldownSec = 3.1f,
                ultimateName = "Tengai Shinsei Meteor"
            ),
            unlockLevel = 1,
            unlockStageId = "stage_10",
            unlockConditionText = "Defeat Boss 10 (Madara)"
        ),
        CharacterTemplate(
            id = "kaelen",
            name = "Kaelen Kurosawa",
            title = "Shadow-Flame Shinobi",
            clanStyle = "Crimson Eclipse Taijutsu & Flame Ninjutsu",
            lore = "Original KemKage shinobi mastering forbidden purple-flame chakra to overthrow the Shadow Kage.",
            isPlayableInCurrentVersion = true,
            primaryColor = Color(0xFFE63946),
            chakraColor = Color(0xFF9D4EDD),
            baseHp = 220,
            baseChakra = 105,
            baseAttack = 26,
            baseDefense = 10,
            baseSpeed = 100,
            transformationName = "Kage Eclipse Mode",
            abilities = CharacterAbilitySpec(
                specialName = "Crimson Flame Blast",
                specialShort = "JUTSU",
                specialChakraCost = 24f,
                specialCooldownSec = 1.1f,
                techniqueName = "Eclipse Kunai Barrage",
                techniqueShort = "KUNAI",
                techniqueChakraCost = 18f,
                techniqueCooldownSec = 2.6f,
                ultimateName = "Celestial Eclipse"
            ),
            unlockLevel = 1,
            unlockStageId = "stage_1",
            unlockConditionText = "Clear Stage 1"
        )
    )

    val playableCharacters: List<CharacterTemplate>
        get() = characters.filter { it.isPlayableInCurrentVersion }

    fun getById(id: String): CharacterTemplate =
        characters.firstOrNull { it.id == id && it.isPlayableInCurrentVersion } ?: characters.first()
}

enum class SkillBranch(val title: String, val accent: Color) {
    TAIJUTSU("Taijutsu", Color(0xFFE63946)),
    NINJUTSU("Ninjutsu", Color(0xFF9D4EDD)),
    CHAKRA_CONTROL("Chakra Control", Color(0xFF4CC9F0))
}

data class SkillNode(
    val id: String,
    val name: String,
    val branch: SkillBranch,
    val tier: Int,
    val costSp: Int,
    val prerequisiteId: String?,
    val description: String,
    val effectSummary: String,
    val maxRank: Int = 12
) {
    fun costForNextRank(currentRank: Int): Int = costSp + (currentRank / 4)
}

object SkillTreeCatalog {
    val nodes: List<SkillNode> = listOf(
        SkillNode(
            id = "tai_1",
            name = "Iron Fist Kata",
            branch = SkillBranch.TAIJUTSU,
            tier = 1,
            costSp = 1,
            prerequisiteId = null,
            description = "Hardens your shinobi strikes with focused impact.",
            effectSummary = "+12 ATK per rank",
            maxRank = 15
        ),
        SkillNode(
            id = "tai_2",
            name = "Shadow Step",
            branch = SkillBranch.TAIJUTSU,
            tier = 2,
            costSp = 1,
            prerequisiteId = "tai_1",
            description = "Extends dodge invulnerability and movement agility.",
            effectSummary = "+12 SPD & Longer Dodge I-Frames (+4 SPD/rank)",
            maxRank = 10
        ),
        SkillNode(
            id = "tai_3",
            name = "Lethal Combo Arts",
            branch = SkillBranch.TAIJUTSU,
            tier = 3,
            costSp = 2,
            prerequisiteId = "tai_2",
            description = "Channels lethal precision into every melee chain.",
            effectSummary = "+10% Crit & +15% Combo (+3% Crit/+6% Combo per rank)",
            maxRank = 10
        ),
        SkillNode(
            id = "tai_4",
            name = "Eight Gates Overdrive",
            branch = SkillBranch.TAIJUTSU,
            tier = 4,
            costSp = 2,
            prerequisiteId = "tai_3",
            description = "Unleashes inner gate physical limits across all strikes.",
            effectSummary = "+22 ATK & +8% Crit DMG per rank",
            maxRank = 10
        ),
        SkillNode(
            id = "nin_1",
            name = "Crimson Flame Seal",
            branch = SkillBranch.NINJUTSU,
            tier = 1,
            costSp = 1,
            prerequisiteId = null,
            description = "Empowers your Special Jutsu with condensed fire chakra.",
            effectSummary = "+12% Special DMG per rank & -5 CK Cost",
            maxRank = 15
        ),
        SkillNode(
            id = "nin_2",
            name = "Twin Dragon Wave",
            branch = SkillBranch.NINJUTSU,
            tier = 2,
            costSp = 1,
            prerequisiteId = "nin_1",
            description = "Launches a second piercing wave and amplifies Ninjutsu Techs.",
            effectSummary = "Dual Special Wave & +10% Tech DMG per rank",
            maxRank = 10
        ),
        SkillNode(
            id = "nin_3",
            name = "Kage Eclipse Awakening",
            branch = SkillBranch.NINJUTSU,
            tier = 3,
            costSp = 2,
            prerequisiteId = "nin_2",
            description = "Unlocks the Awaken transformation and deepens mode duration.",
            effectSummary = "Transform Awaken (+35% ATK) & +1.5s Duration/rank",
            maxRank = 10
        ),
        SkillNode(
            id = "nin_4",
            name = "Forbidden Scroll Mastery",
            branch = SkillBranch.NINJUTSU,
            tier = 4,
            costSp = 2,
            prerequisiteId = "nin_3",
            description = "Resonates all Jutsu and Bijuu attacks with forbidden seals.",
            effectSummary = "+10% All Jutsu & Bijuu DMG per rank",
            maxRank = 10
        ),
        SkillNode(
            id = "chk_1",
            name = "Vitality Vessel",
            branch = SkillBranch.CHAKRA_CONTROL,
            tier = 1,
            costSp = 1,
            prerequisiteId = null,
            description = "Reinforces body meridians against heavy shinobi blows.",
            effectSummary = "+80 Max HP & +8 DEF per rank",
            maxRank = 15
        ),
        SkillNode(
            id = "chk_2",
            name = "Deep Chakra Pool",
            branch = SkillBranch.CHAKRA_CONTROL,
            tier = 2,
            costSp = 1,
            prerequisiteId = "chk_1",
            description = "Expands chakra reserves and accelerates natural recovery.",
            effectSummary = "+28 Max CK & +15% CK Regen per rank",
            maxRank = 12
        ),
        SkillNode(
            id = "chk_3",
            name = "Celestial Overload",
            branch = SkillBranch.CHAKRA_CONTROL,
            tier = 3,
            costSp = 2,
            prerequisiteId = "chk_2",
            description = "Supercharges your Ultimate Ability and restores vitality on cast.",
            effectSummary = "+20% Ultimate DMG (+10%/rank) & Heal 15% HP",
            maxRank = 10
        ),
        SkillNode(
            id = "chk_4",
            name = "Sage Command Seal",
            branch = SkillBranch.CHAKRA_CONTROL,
            tier = 4,
            costSp = 2,
            prerequisiteId = "chk_3",
            description = "Empowers your Auto-Squad allies and Bijuu chakra bond.",
            effectSummary = "+9% Squad Ally & Bijuu Power per rank",
            maxRank = 10
        )
    )

    fun getById(id: String): SkillNode? = nodes.firstOrNull { it.id == id }
}

enum class EquipmentSlot(val label: String) {
    WEAPON("Weapon"),
    ARMOR("Armor"),
    TALISMAN("Talisman")
}

data class EquipmentItem(
    val id: String,
    val name: String,
    val slot: EquipmentSlot,
    val purchasePrice: Int,
    val baseAtk: Int = 0,
    val atkPerLevel: Int = 0,
    val baseDef: Int = 0,
    val defPerLevel: Int = 0,
    val baseHp: Int = 0,
    val hpPerLevel: Int = 0,
    val baseChakra: Int = 0,
    val chakraPerLevel: Int = 0,
    val bonusCrit: Float = 0f,
    val bonusRegenPct: Float = 0f,
    val description: String
) {
    fun atkAt(level: Int): Int = baseAtk + (level - 1) * atkPerLevel
    fun defAt(level: Int): Int = baseDef + (level - 1) * defPerLevel
    fun hpAt(level: Int): Int = baseHp + (level - 1) * hpPerLevel
    fun chakraAt(level: Int): Int = baseChakra + (level - 1) * chakraPerLevel
    fun upgradeCost(currentLevel: Int): Int = 90 + currentLevel * 125 + currentLevel * currentLevel * 16
}

object EquipmentCatalog {
    const val maxLevel = 25

    val items: List<EquipmentItem> = listOf(
        EquipmentItem(
            id = "iron_kunai",
            name = "Shadow Iron Kunai",
            slot = EquipmentSlot.WEAPON,
            purchasePrice = 0,
            baseAtk = 8,
            atkPerLevel = 5,
            description = "Balanced black-steel shinobi kunai."
        ),
        EquipmentItem(
            id = "blood_katana",
            name = "Crimson Fang Katana",
            slot = EquipmentSlot.WEAPON,
            purchasePrice = 240,
            baseAtk = 18,
            atkPerLevel = 8,
            bonusCrit = 0.05f,
            description = "Forged in dark chakra; slices cleanly through ANBU guards."
        ),
        EquipmentItem(
            id = "eclipse_blade",
            name = "Kage Eclipse Odachi",
            slot = EquipmentSlot.WEAPON,
            purchasePrice = 580,
            baseAtk = 34,
            atkPerLevel = 12,
            bonusCrit = 0.10f,
            description = "Mythic blade resonating with purple eclipse flames."
        ),
        EquipmentItem(
            id = "genin_vest",
            name = "Shinobi Mesh Vest",
            slot = EquipmentSlot.ARMOR,
            purchasePrice = 0,
            baseDef = 6,
            defPerLevel = 3,
            baseHp = 35,
            hpPerLevel = 22,
            description = "Lightweight chainmail worn by wandering shinobi."
        ),
        EquipmentItem(
            id = "anbu_cloak",
            name = "Black-Ops ANBU Haori",
            slot = EquipmentSlot.ARMOR,
            purchasePrice = 220,
            baseDef = 14,
            defPerLevel = 5,
            baseHp = 85,
            hpPerLevel = 36,
            description = "Reinforced stealth cloak built for high-rank duels."
        ),
        EquipmentItem(
            id = "kage_robe",
            name = "Crimson Cloud Mantle",
            slot = EquipmentSlot.ARMOR,
            purchasePrice = 540,
            baseDef = 24,
            defPerLevel = 8,
            baseHp = 155,
            hpPerLevel = 55,
            description = "Dark ceremonial mantle humming with defensive seals."
        ),
        EquipmentItem(
            id = "ash_seal",
            name = "Ash Chakra Seal",
            slot = EquipmentSlot.TALISMAN,
            purchasePrice = 0,
            baseChakra = 15,
            chakraPerLevel = 6,
            bonusRegenPct = 0.10f,
            description = "Basic paper seal that steadies chakra flow."
        ),
        EquipmentItem(
            id = "crimson_magatama",
            name = "Crimson Magatama",
            slot = EquipmentSlot.TALISMAN,
            purchasePrice = 250,
            baseChakra = 30,
            chakraPerLevel = 10,
            bonusRegenPct = 0.25f,
            bonusCrit = 0.06f,
            description = "Carved bloodstone bead amplifying jutsu recovery."
        ),
        EquipmentItem(
            id = "eclipse_eye",
            name = "Phantom Rinne Crest",
            slot = EquipmentSlot.TALISMAN,
            purchasePrice = 620,
            baseChakra = 55,
            chakraPerLevel = 14,
            bonusRegenPct = 0.45f,
            bonusCrit = 0.12f,
            description = "Ancient eye-seal pulsing with boundless dark energy."
        )
    )

    fun getById(id: String): EquipmentItem = items.firstOrNull { it.id == id } ?: items.first()
}

data class ShinobiResourceItem(
    val id: String,
    val name: String,
    val nameAr: String,
    val description: String,
    val descriptionAr: String,
    val bonusLabel: String,
    val bonusLabelAr: String,
    val baseCost: Int,
    val stepCost: Int,
    val maxLevel: Int = 30,
    val accentColor: Color
) {
    fun costForNext(currentLevel: Int): Int =
        baseCost + currentLevel * stepCost + (currentLevel * currentLevel) * 18
}

object TrainingResourceCatalog {
    val resources: List<ShinobiResourceItem> = listOf(
        ShinobiResourceItem(
            id = "scroll_atk",
            name = "Crimson Attack Scroll",
            nameAr = "لفافة الهجوم القرمزية",
            description = "Forbidden taijutsu manual sharpening every strike.",
            descriptionAr = "مخطوطة قتالية تزيد قوة ضرباتك باستمرار.",
            bonusLabel = "+12 ATK per level",
            bonusLabelAr = "+12 هجوم لكل مستوى",
            baseCost = 180,
            stepCost = 140,
            accentColor = Color(0xFFE63946)
        ),
        ShinobiResourceItem(
            id = "elixir_hp",
            name = "Konoha Vitality Elixir",
            nameAr = "إكسير الحيوية الكونوهاوي",
            description = "Medicinal brew that fortifies shinobi endurance.",
            descriptionAr = "جرعة طبية ترفع أقصى صحة في كل معركة.",
            bonusLabel = "+85 Max HP per level",
            bonusLabelAr = "+85 صحة قصوى لكل مستوى",
            baseCost = 160,
            stepCost = 125,
            accentColor = Color(0xFF52B788)
        ),
        ShinobiResourceItem(
            id = "seal_def",
            name = "Iron Bastion Seal",
            nameAr = "ختم الحصن الحديدي",
            description = "Protective chakra talisman absorbing heavy blows.",
            descriptionAr = "ختم دفاعي يقلل الضرر القادم من الأعداء.",
            bonusLabel = "+7 DEF per level",
            bonusLabelAr = "+7 دفاع لكل مستوى",
            baseCost = 170,
            stepCost = 130,
            accentColor = Color(0xFF4CC9F0)
        ),
        ShinobiResourceItem(
            id = "core_chakra",
            name = "Sage Chakra Core",
            nameAr = "نواة تشاكرا الحكيم",
            description = "Condensed natural energy accelerating jutsu recovery.",
            descriptionAr = "طاقة طبيعية توسع مخزون التشاكرا وتجددها.",
            bonusLabel = "+18 Max CK & +1.2 CK/s per level",
            bonusLabelAr = "+18 تشاكرا و +1.2 تجدد/ث لكل مستوى",
            baseCost = 200,
            stepCost = 155,
            accentColor = Color(0xFF9D4EDD)
        ),
        ShinobiResourceItem(
            id = "manual_crit",
            name = "ANBU Precision Manual",
            nameAr = "دليل دقة الأنبو",
            description = "Black-ops assassination drills raising crit & speed.",
            descriptionAr = "تدريبات الأنبو لرفع الضربات الحرجة والسرعة.",
            bonusLabel = "+2% Crit & +5 SPD per level",
            bonusLabelAr = "+2% حرج و +5 سرعة لكل مستوى",
            baseCost = 220,
            stepCost = 170,
            accentColor = Color(0xFFFFB703)
        ),
        ShinobiResourceItem(
            id = "tome_bijuu",
            name = "Bijuu & Squad Command Tome",
            nameAr = "مجلد قيادة الفريق والبيجو",
            description = "Boosts Tailed Beast bombs and Auto-Squad combat output.",
            descriptionAr = "يعزز ضربات البيجو وأداء شخصيات فريقك المساعدة.",
            bonusLabel = "+8% Bijuu & Squad Power per level",
            bonusLabelAr = "+8% قوة البيجو والفريق لكل مستوى",
            baseCost = 340,
            stepCost = 240,
            accentColor = Color(0xFFFF5400)
        )
    )

    fun getById(id: String): ShinobiResourceItem? = resources.firstOrNull { it.id == id }
}

data class EnemyConfig(
    val id: String,
    val name: String,
    val title: String,
    val rankTier: RankTier,
    val behaviorType: EnemyBehaviorType,
    val isBoss: Boolean,
    val maxHp: Int,
    val attackPower: Int,
    val defense: Int,
    val moveSpeed: Float,
    val bodyColor: Color,
    val accentColor: Color,
    val description: String
)

data class StageConfig(
    val index: Int,
    val stageNumber: Int,
    val id: String,
    val title: String,
    val subtitle: String,
    val difficultyLabel: String,
    val rankTier: RankTier,
    val biome: ArenaBiome,
    val recommendedPower: Int,
    val rewardGold: Int,
    val rewardXp: Int,
    val rewardPreview: String,
    val isPlayableInCurrentVersion: Boolean,
    val enemy: EnemyConfig,
    val extraEnemies: List<EnemyConfig> = emptyList()
) {
    val allEnemies: List<EnemyConfig> get() = listOf(enemy) + extraEnemies
    val enemyCount: Int get() = 1 + extraEnemies.size
    val vsModeBadge: String get() = "1v$enemyCount"
}

object StageCatalog {
    private val starterStages: List<StageConfig> = listOf(
        StageConfig(
            index = 0,
            stageNumber = 1,
            id = "stage_1",
            title = "Konoha Training Grounds",
            subtitle = "Stage 1 • Academy ANBU Test",
            difficultyLabel = "Genin",
            rankTier = RankTier.ANBU,
            biome = ArenaBiome.BLOOD_WATCHTOWER,
            recommendedPower = 130,
            rewardGold = 120,
            rewardXp = 100,
            rewardPreview = "+120G • +100 XP • Unlocks Kaelen",
            isPlayableInCurrentVersion = true,
            enemy = EnemyConfig(
                id = "enemy_anbu",
                name = "Shadow ANBU Operative",
                title = "Masked Black-Ops Enforcer",
                rankTier = RankTier.ANBU,
                behaviorType = EnemyBehaviorType.ANBU_RUSHER,
                isBoss = false,
                maxHp = 275,
                attackPower = 19,
                defense = 5,
                moveSpeed = 235f,
                bodyColor = Color(0xFF2B2D42),
                accentColor = Color(0xFF9E9E9E),
                description = "Fast melee rusher who leaps back to throw steel kunai."
            )
        ),
        StageConfig(
            index = 1,
            stageNumber = 2,
            id = "stage_2",
            title = "Cherry Blossom Spar",
            subtitle = "Stage 2 • Hidden Leaf Trial",
            difficultyLabel = "Genin+",
            rankTier = RankTier.ANBU,
            biome = ArenaBiome.BLOOD_WATCHTOWER,
            recommendedPower = 175,
            rewardGold = 165,
            rewardXp = 140,
            rewardPreview = "+165G • +140 XP • Unlocks Sakura",
            isPlayableInCurrentVersion = true,
            enemy = EnemyConfig(
                id = "sakura",
                name = "Sakura Haruno",
                title = "Cherry Blossom Brawler",
                rankTier = RankTier.ANBU,
                behaviorType = EnemyBehaviorType.ANBU_RUSHER,
                isBoss = false,
                maxHp = 420,
                attackPower = 26,
                defense = 8,
                moveSpeed = 250f,
                bodyColor = Color(0xFFFF4D8D),
                accentColor = Color(0xFFFFB3C6),
                description = "Charges forward with heavy Cherry Blossom punches."
            )
        ),
        StageConfig(
            index = 2,
            stageNumber = 3,
            id = "stage_3",
            title = "Uchiha Rival Bridge",
            subtitle = "Stage 3 • Cursed Bamboo Bridge",
            difficultyLabel = "Chunin",
            rankTier = RankTier.ELITE_NINJA,
            biome = ArenaBiome.CURSED_BRIDGE,
            recommendedPower = 230,
            rewardGold = 220,
            rewardXp = 185,
            rewardPreview = "+220G • +185 XP • Unlocks Sasuke",
            isPlayableInCurrentVersion = true,
            enemy = EnemyConfig(
                id = "sasuke",
                name = "Sasuke Uchiha",
                title = "Uchiha Prodigy",
                rankTier = RankTier.ELITE_NINJA,
                behaviorType = EnemyBehaviorType.ELITE_BLADE,
                isBoss = false,
                maxHp = 580,
                attackPower = 33,
                defense = 11,
                moveSpeed = 270f,
                bodyColor = Color(0xFF3F37C9),
                accentColor = Color(0xFF9D4EDD),
                description = "Uses lunging Chidori dashes, blocks combos, and counters fast."
            )
        ),
        StageConfig(
            index = 3,
            stageNumber = 4,
            id = "stage_4",
            title = "Chunin Arena Gates",
            subtitle = "Stage 4 • Taijutsu Gauntlet",
            difficultyLabel = "Chunin+",
            rankTier = RankTier.ELITE_NINJA,
            biome = ArenaBiome.CURSED_BRIDGE,
            recommendedPower = 290,
            rewardGold = 280,
            rewardXp = 240,
            rewardPreview = "+280G • +240 XP • Unlocks Rock Lee",
            isPlayableInCurrentVersion = true,
            enemy = EnemyConfig(
                id = "rock_lee",
                name = "Rock Lee",
                title = "Taijutsu Specialist",
                rankTier = RankTier.ELITE_NINJA,
                behaviorType = EnemyBehaviorType.ELITE_BLADE,
                isBoss = false,
                maxHp = 740,
                attackPower = 38,
                defense = 12,
                moveSpeed = 295f,
                bodyColor = Color(0xFF2D936C),
                accentColor = Color(0xFF80ED99),
                description = "Relentless close-range rushes with Leaf Hurricane kicks."
            )
        ),
        StageConfig(
            index = 4,
            stageNumber = 5,
            id = "stage_5",
            title = "Bell Test: Copy Ninja",
            subtitle = "Stage 5 • BOSS SHOWDOWN",
            difficultyLabel = "Jonin Boss",
            rankTier = RankTier.LEGENDARY_SHINOBI,
            biome = ArenaBiome.BLOOD_WATCHTOWER,
            recommendedPower = 370,
            rewardGold = 420,
            rewardXp = 360,
            rewardPreview = "+420G • +360 XP • Unlocks Kakashi",
            isPlayableInCurrentVersion = true,
            enemy = EnemyConfig(
                id = "kakashi",
                name = "Kakashi Hatake",
                title = "The Copy Ninja",
                rankTier = RankTier.LEGENDARY_SHINOBI,
                behaviorType = EnemyBehaviorType.BOSS_KAGE,
                isBoss = true,
                maxHp = 1120,
                attackPower = 44,
                defense = 15,
                moveSpeed = 278f,
                bodyColor = Color(0xFF3A7D5C),
                accentColor = Color(0xFF48CAE4),
                description = "2-Phase Boss! Strikes with Raikiri lunges and Lightning seals."
            )
        ),
        StageConfig(
            index = 5,
            stageNumber = 6,
            id = "stage_6",
            title = "Sunagakure Sandstorm",
            subtitle = "Stage 6 • Kazekage Trial",
            difficultyLabel = "Jonin",
            rankTier = RankTier.LEGENDARY_SHINOBI,
            biome = ArenaBiome.CRIMSON_SHRINE,
            recommendedPower = 450,
            rewardGold = 490,
            rewardXp = 420,
            rewardPreview = "+490G • +420 XP • Unlocks Gaara",
            isPlayableInCurrentVersion = true,
            enemy = EnemyConfig(
                id = "gaara",
                name = "Gaara",
                title = "Wielder of Absolute Sand",
                rankTier = RankTier.LEGENDARY_SHINOBI,
                behaviorType = EnemyBehaviorType.AKATSUKI_CASTER,
                isBoss = false,
                maxHp = 1320,
                attackPower = 50,
                defense = 19,
                moveSpeed = 250f,
                bodyColor = Color(0xFF8C2F39),
                accentColor = Color(0xFFE9C46A),
                description = "Controls mid-range sand waves and high armor defense."
            )
        ),
        StageConfig(
            index = 6,
            stageNumber = 7,
            id = "stage_7",
            title = "Akatsuki Canyon Ambush",
            subtitle = "Stage 7 • S-Rank Rogue Ninja",
            difficultyLabel = "S-Rank",
            rankTier = RankTier.AKATSUKI,
            biome = ArenaBiome.CRIMSON_SHRINE,
            recommendedPower = 540,
            rewardGold = 580,
            rewardXp = 500,
            rewardPreview = "+580G • +500 XP • Unlocks Deidara",
            isPlayableInCurrentVersion = true,
            enemy = EnemyConfig(
                id = "deidara",
                name = "Deidara",
                title = "Akatsuki Demolition Artist",
                rankTier = RankTier.AKATSUKI,
                behaviorType = EnemyBehaviorType.AKATSUKI_CASTER,
                isBoss = false,
                maxHp = 1560,
                attackPower = 56,
                defense = 18,
                moveSpeed = 266f,
                bodyColor = Color(0xFF2B2D42),
                accentColor = Color(0xFFFFBE0B),
                description = "Fires explosive clay volleys and blinks away from pressure."
            )
        ),
        StageConfig(
            index = 7,
            stageNumber = 8,
            id = "stage_8",
            title = "Crimson Mangekyo Shrine",
            subtitle = "Stage 8 • Akatsuki Duel",
            difficultyLabel = "S-Rank+",
            rankTier = RankTier.AKATSUKI,
            biome = ArenaBiome.CRIMSON_SHRINE,
            recommendedPower = 650,
            rewardGold = 760,
            rewardXp = 650,
            rewardPreview = "+760G • +650 XP • Unlocks Itachi",
            isPlayableInCurrentVersion = true,
            enemy = EnemyConfig(
                id = "itachi",
                name = "Itachi Uchiha",
                title = "Phantom of the Akatsuki",
                rankTier = RankTier.AKATSUKI,
                behaviorType = EnemyBehaviorType.AKATSUKI_CASTER,
                isBoss = false,
                maxHp = 1980,
                attackPower = 64,
                defense = 22,
                moveSpeed = 278f,
                bodyColor = Color(0xFF1E1420),
                accentColor = Color(0xFFE63946),
                description = "Mangekyo master unleashing Amaterasu flames and crow illusions."
            )
        ),
        StageConfig(
            index = 8,
            stageNumber = 9,
            id = "stage_9",
            title = "Rain Tower Six Paths",
            subtitle = "Stage 9 • Akatsuki Vanguard",
            difficultyLabel = "Six Paths",
            rankTier = RankTier.TAILED_BEASTS,
            biome = ArenaBiome.ECLIPSE_SUMMIT,
            recommendedPower = 770,
            rewardGold = 980,
            rewardXp = 840,
            rewardPreview = "+980G • +840 XP • Unlocks Pain",
            isPlayableInCurrentVersion = true,
            enemy = EnemyConfig(
                id = "pain",
                name = "Pain",
                title = "Leader of Akatsuki",
                rankTier = RankTier.TAILED_BEASTS,
                behaviorType = EnemyBehaviorType.AKATSUKI_CASTER,
                isBoss = false,
                maxHp = 2480,
                attackPower = 72,
                defense = 25,
                moveSpeed = 285f,
                bodyColor = Color(0xFF2B1B30),
                accentColor = Color(0xFFB5179E),
                description = "Wields Rinnegan gravity waves before the Stage 10 Final Boss."
            )
        ),
        StageConfig(
            index = 9,
            stageNumber = 10,
            id = "stage_10",
            title = "Valley of the End Eclipse",
            subtitle = "Stage 10 • FINAL BOSS",
            difficultyLabel = "Final Boss",
            rankTier = RankTier.FINAL_BOSS,
            biome = ArenaBiome.ECLIPSE_SUMMIT,
            recommendedPower = 920,
            rewardGold = 1500,
            rewardXp = 1300,
            rewardPreview = "+1500G • +1300 XP • Unlocks Madara",
            isPlayableInCurrentVersion = true,
            enemy = EnemyConfig(
                id = "madara",
                name = "Madara Uchiha",
                title = "Ghost of the Uchiha",
                rankTier = RankTier.FINAL_BOSS,
                behaviorType = EnemyBehaviorType.BOSS_KAGE,
                isBoss = true,
                maxHp = 3250,
                attackPower = 82,
                defense = 30,
                moveSpeed = 296f,
                bodyColor = Color(0xFF7A092B),
                accentColor = Color(0xFF9D4EDD),
                description = "Final 2-Phase Boss! Perfect Susanoo cleaves & Tengai Shinsei meteors."
            )
        )
    )

    val stages: List<StageConfig> = StageGenerator.generate500Stages(starterStages)
}

fun calculateBattleStarRating(victory: Boolean, remainingHp: Float, maxHp: Float): Pair<Int, Boolean> {
    if (!victory) return 0 to false
    if (maxHp <= 0f) return 1 to false
    val clampedHp = remainingHp.coerceIn(0f, maxHp)
    if (clampedHp >= maxHp - 0.01f) return 3 to true // 100% HP -> 3 Golden Glowing Stars
    val pct = (clampedHp / maxHp) * 100f
    return when {
        pct >= 85f -> 3 to false
        pct >= 50f -> 2 to false
        else -> 1 to false
    }
}

data class PlayerProgress(
    val profileCreated: Boolean = false,
    val playerName: String = "",
    val playerAge: Int = 0,
    val level: Int = 1,
    val xp: Int = 0,
    val gold: Int = 160,
    val skillPoints: Int = 1,
    val unlockedSkillIds: Set<String> = emptySet(),
    val skillRanks: Map<String, Int> = emptyMap(),
    val resourceLevels: Map<String, Int> = emptyMap(),
    val squadUpgradeLevels: Map<String, Int> = emptyMap(),
    val unlockedCharacterIds: Set<String> = setOf("naruto"),
    val selectedCharacterId: String = "naruto",
    val equippedWeaponId: String = "iron_kunai",
    val equippedArmorId: String = "genin_vest",
    val equippedTalismanId: String = "ash_seal",
    val ownedEquipmentIds: Set<String> = setOf("iron_kunai", "genin_vest", "ash_seal"),
    val equipmentLevels: Map<String, Int> = mapOf(
        "iron_kunai" to 1,
        "genin_vest" to 1,
        "ash_seal" to 1
    ),
    val highestUnlockedStageIndex: Int = 0,
    val defeatedStageIds: Set<String> = emptySet(),
    val stageBestStars: Map<String, Int> = emptyMap(),
    val stagePerfectStars: Set<String> = emptySet(),
    val totalWins: Int = 0,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val difficulty: GameDifficulty = GameDifficulty.CHUNIN,
    val language: AppLanguage = AppLanguage.EN,
    val squadMemberIds: List<String> = emptyList(),
    val ownedBijuuIds: Set<String> = emptySet(),
    val assignedBijuuByCharacter: Map<String, String> = emptyMap()
) {
    fun xpToNextLevel(): Int = 100 + (level - 1) * 75

    fun getEquipmentLevel(id: String): Int = equipmentLevels[id] ?: 1

    fun getSkillRank(id: String): Int =
        (skillRanks[id] ?: if (id in unlockedSkillIds) 1 else 0).coerceAtLeast(0)

    fun isSkillUnlocked(id: String): Boolean = getSkillRank(id) >= 1

    fun getResourceLevel(id: String): Int = (resourceLevels[id] ?: 0).coerceAtLeast(0)

    fun getSquadRank(characterId: String): Int =
        (squadUpgradeLevels[characterId] ?: 1).coerceIn(1, SquadRules.MAX_ALLY_RANK)

    fun bestStarsForStage(stageId: String): Int = stageBestStars[stageId] ?: 0

    fun isPerfectGoldenForStage(stageId: String): Boolean = stageId in stagePerfectStars

    fun unlockedSquadSlotCount(): Int = SquadRules.unlockedSlotsForLevel(level)

    fun bijuuForCharacter(characterId: String = selectedCharacterId): BijuuBeast? =
        BijuuCatalog.getById(assignedBijuuByCharacter[characterId])

    fun activeSquadCharacterIds(): List<String> {
        val slots = unlockedSquadSlotCount()
        if (slots <= 0) return emptyList()
        return squadMemberIds
            .take(slots)
            .filter { it in unlockedCharacterIds || CharacterCatalog.getById(it).isUnlockedFor(this) }
    }

    fun computeStats(characterId: String = selectedCharacterId): ComputedPlayerStats {
        val hero = CharacterCatalog.getById(characterId)
        val weapon = EquipmentCatalog.getById(equippedWeaponId)
        val armor = EquipmentCatalog.getById(equippedArmorId)
        val talisman = EquipmentCatalog.getById(equippedTalismanId)

        val wLv = getEquipmentLevel(weapon.id)
        val aLv = getEquipmentLevel(armor.id)
        val tLv = getEquipmentLevel(talisman.id)

        var maxHp = hero.baseHp + (level - 1) * 32 + armor.hpAt(aLv)
        var maxChakra = hero.baseChakra + (level - 1) * 8 + talisman.chakraAt(tLv)
        var attack = hero.baseAttack + (level - 1) * 5 + weapon.atkAt(wLv)
        var defense = hero.baseDefense + (level - 1) * 2 + armor.defAt(aLv)
        var speed = hero.baseSpeed + (level - 1) * 2
        var critChance = 0.08f + weapon.bonusCrit + talisman.bonusCrit
        var chakraRegen = 7.5f * (1f + talisman.bonusRegenPct)

        // Multi-rank Skill Tree bonuses
        val tai1 = getSkillRank("tai_1")
        val tai2 = getSkillRank("tai_2")
        val tai3 = getSkillRank("tai_3")
        val tai4 = getSkillRank("tai_4")
        val nin1 = getSkillRank("nin_1")
        val nin2 = getSkillRank("nin_2")
        val nin3 = getSkillRank("nin_3")
        val nin4 = getSkillRank("nin_4")
        val chk1 = getSkillRank("chk_1")
        val chk2 = getSkillRank("chk_2")
        val chk3 = getSkillRank("chk_3")
        val chk4 = getSkillRank("chk_4")

        if (tai1 > 0) attack += 12 * tai1
        if (tai2 > 0) speed += 12 + 4 * tai2
        if (tai3 > 0) critChance += 0.12f + (tai3 - 1) * 0.03f
        if (tai4 > 0) attack += 22 * tai4

        if (chk1 > 0) {
            maxHp += 80 * chk1
            defense += 8 * chk1
        }
        if (chk2 > 0) {
            maxChakra += 40 + (chk2 - 1) * 28
            chakraRegen *= (1.35f + chk2 * 0.15f)
        }

        // Training Resource upgrades (Gold Sinks)
        val rAtk = getResourceLevel("scroll_atk")
        val rHp = getResourceLevel("elixir_hp")
        val rDef = getResourceLevel("seal_def")
        val rCk = getResourceLevel("core_chakra")
        val rCrit = getResourceLevel("manual_crit")
        val rBijuu = getResourceLevel("tome_bijuu")

        attack += rAtk * 12
        maxHp += rHp * 85
        defense += rDef * 7
        maxChakra += rCk * 18
        chakraRegen += rCk * 1.2f
        critChance += rCrit * 0.02f
        speed += rCrit * 5

        bijuuForCharacter(hero.id)?.let { beast ->
            maxHp = (maxHp * (1f + beast.hpBonusPct)).toInt()
            attack = (attack * (1f + beast.atkBonusPct)).toInt()
            defense = (defense * (1f + beast.defBonusPct)).toInt()
            chakraRegen += beast.chakraRegenBonus
        }

        val specialMult = (1f + nin1 * 0.12f + nin4 * 0.10f)
        val techMult = (1f + nin2 * 0.10f + nin4 * 0.10f)
        val ultMult = (1f + chk3 * 0.14f + nin4 * 0.08f)
        val comboMult = if (tai3 > 0) 1.18f + (tai3 - 1) * 0.06f else 1f
        val critMult = 1.55f + tai4 * 0.08f
        val squadBijuuMult = 1f + chk4 * 0.09f + rBijuu * 0.08f

        return ComputedPlayerStats(
            maxHp = maxHp,
            maxChakra = maxChakra,
            attack = attack,
            defense = defense,
            speed = speed,
            critChance = critChance.coerceAtMost(0.75f),
            chakraRegenPerSec = chakraRegen,
            hasExtendedDodge = tai2 > 0,
            hasComboBoost = tai3 > 0,
            hasFlameSeal = nin1 > 0,
            hasTwinDragon = nin2 > 0,
            hasTransformation = nin3 > 0,
            hasCelestialOverload = chk3 > 0,
            specialDamageMultiplier = specialMult,
            techDamageMultiplier = techMult,
            ultimateDamageMultiplier = ultMult,
            comboDamageMultiplier = comboMult,
            critDamageMultiplier = critMult,
            squadBijuuMultiplier = squadBijuuMult,
            transformBonusDurationSec = if (nin3 > 1) (nin3 - 1) * 1.5f else 0f
        )
    }
}

data class ComputedPlayerStats(
    val maxHp: Int,
    val maxChakra: Int,
    val attack: Int,
    val defense: Int,
    val speed: Int,
    val critChance: Float,
    val chakraRegenPerSec: Float,
    val hasExtendedDodge: Boolean,
    val hasComboBoost: Boolean,
    val hasFlameSeal: Boolean,
    val hasTwinDragon: Boolean,
    val hasTransformation: Boolean,
    val hasCelestialOverload: Boolean,
    val specialDamageMultiplier: Float = 1f,
    val techDamageMultiplier: Float = 1f,
    val ultimateDamageMultiplier: Float = 1f,
    val comboDamageMultiplier: Float = 1f,
    val critDamageMultiplier: Float = 1.55f,
    val squadBijuuMultiplier: Float = 1f,
    val transformBonusDurationSec: Float = 0f
) {
    val powerRating: Int
        get() = (maxHp / 2) + (attack * 4) + (defense * 3) + (speed / 2) + (maxChakra / 2)
}

data class BattleRewardSummary(
    val stageNumber: Int,
    val stageTitle: String,
    val enemyName: String,
    val victory: Boolean,
    val remainingHpPercent: Int,
    val earnedStars: Int,
    val isGoldenPerfectStars: Boolean,
    val goldEarned: Int,
    val xpEarned: Int,
    val oldLevel: Int,
    val newLevel: Int,
    val skillPointsGained: Int,
    val unlockedNextStageTitle: String?,
    val newlyUnlockedCharacters: List<String> = emptyList(),
    val newlyUnlockedSquadSlots: Int = 0,
    val maxCombo: Int,
    val stageIndex: Int
)
