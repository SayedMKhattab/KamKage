package com.example.data

import androidx.compose.ui.graphics.Color
import kotlin.math.roundToInt

data class BijuuBeast(
    val id: String,
    val tails: Int,
    val name: String,
    val nameAr: String,
    val title: String,
    val titleAr: String,
    val priceGold: Int,
    val primaryColor: Color,
    val glowColor: Color,
    val hpBonusPct: Float,
    val atkBonusPct: Float,
    val defBonusPct: Float,
    val chakraRegenBonus: Float,
    val signatureSkillName: String,
    val signatureSkillNameAr: String
)

object BijuuCatalog {
    val beasts: List<BijuuBeast> = listOf(
        BijuuBeast(
            id = "shukaku",
            tails = 1,
            name = "Shukaku",
            nameAr = "شوكاكو",
            title = "One-Tail • Sand Demon",
            titleAr = "ذو الذيل الواحد • شيطان الرمال",
            priceGold = 800,
            primaryColor = Color(0xFFD4A373),
            glowColor = Color(0xFFE9C46A),
            hpBonusPct = 0.16f,
            atkBonusPct = 0.14f,
            defBonusPct = 0.22f,
            chakraRegenBonus = 2.0f,
            signatureSkillName = "Magnet Sand Bullet",
            signatureSkillNameAr = "طلقة الرمل المغناطيسي"
        ),
        BijuuBeast(
            id = "matatabi",
            tails = 2,
            name = "Matatabi",
            nameAr = "ماتاتابي",
            title = "Two-Tails • Blue Flame Cat",
            titleAr = "ذو الذيلين • قط اللهب الأزرق",
            priceGold = 1400,
            primaryColor = Color(0xFF00B4D8),
            glowColor = Color(0xFF90E0EF),
            hpBonusPct = 0.18f,
            atkBonusPct = 0.20f,
            defBonusPct = 0.14f,
            chakraRegenBonus = 2.6f,
            signatureSkillName = "Azure Cat Fireball",
            signatureSkillNameAr = "كرة اللهب الأزرق"
        ),
        BijuuBeast(
            id = "isobu",
            tails = 3,
            name = "Isobu",
            nameAr = "إيسوبو",
            title = "Three-Tails • Coral Fortress",
            titleAr = "ذو الأذيال الثلاثة • حصن المرجان",
            priceGold = 2100,
            primaryColor = Color(0xFF2EC4B6),
            glowColor = Color(0xFF80FFDB),
            hpBonusPct = 0.24f,
            atkBonusPct = 0.18f,
            defBonusPct = 0.28f,
            chakraRegenBonus = 3.0f,
            signatureSkillName = "Tidal Coral Wave",
            signatureSkillNameAr = "موجة المرجان المائية"
        ),
        BijuuBeast(
            id = "son_goku",
            tails = 4,
            name = "Son Goku",
            nameAr = "سون غوكو",
            title = "Four-Tails • Crimson Lava King",
            titleAr = "ذو الأذيال الأربعة • ملك الحمم",
            priceGold = 3000,
            primaryColor = Color(0xFFE63946),
            glowColor = Color(0xFFFF758F),
            hpBonusPct = 0.26f,
            atkBonusPct = 0.28f,
            defBonusPct = 0.22f,
            chakraRegenBonus = 3.5f,
            signatureSkillName = "Scorching Lava Orb",
            signatureSkillNameAr = "كرة الحمم الحارقة"
        ),
        BijuuBeast(
            id = "kokuo",
            tails = 5,
            name = "Kokuo",
            nameAr = "كوكو",
            title = "Five-Tails • Boil Steam Stallion",
            titleAr = "ذو الأذيال الخمسة • جواد البخار",
            priceGold = 4000,
            primaryColor = Color(0xFFE0FBFC),
            glowColor = Color(0xFF98F5E1),
            hpBonusPct = 0.28f,
            atkBonusPct = 0.30f,
            defBonusPct = 0.24f,
            chakraRegenBonus = 4.0f,
            signatureSkillName = "Unrivaled Steam Thrust",
            signatureSkillNameAr = "اندفاع البخار الخارق"
        ),
        BijuuBeast(
            id = "saiken",
            tails = 6,
            name = "Saiken",
            nameAr = "سايكن",
            title = "Six-Tails • Alkaline Mist",
            titleAr = "ذو الأذيال الستة • ضباب الأحماض",
            priceGold = 5200,
            primaryColor = Color(0xFFB5179E),
            glowColor = Color(0xFFF72585),
            hpBonusPct = 0.34f,
            atkBonusPct = 0.28f,
            defBonusPct = 0.30f,
            chakraRegenBonus = 4.5f,
            signatureSkillName = "Venom Bubble Burst",
            signatureSkillNameAr = "انفجار الفقاعات السامة"
        ),
        BijuuBeast(
            id = "chomei",
            tails = 7,
            name = "Chomei",
            nameAr = "تشومي",
            title = "Seven-Tails • Lucky Emerald Wing",
            titleAr = "ذو الأذيال السبعة • جناح الزمرد",
            priceGold = 6600,
            primaryColor = Color(0xFF52B788),
            glowColor = Color(0xFF80ED99),
            hpBonusPct = 0.34f,
            atkBonusPct = 0.34f,
            defBonusPct = 0.28f,
            chakraRegenBonus = 5.2f,
            signatureSkillName = "Scale Powder Slash",
            signatureSkillNameAr = "عاصفة غبار الزمرد"
        ),
        BijuuBeast(
            id = "gyuki",
            tails = 8,
            name = "Gyuki",
            nameAr = "غيوكي",
            title = "Eight-Tails • Ox-Octopus Titan",
            titleAr = "ذو الأذيال الثمانية • عملاق الأخطبوط",
            priceGold = 8500,
            primaryColor = Color(0xFF7209B7),
            glowColor = Color(0xFFC77DFF),
            hpBonusPct = 0.42f,
            atkBonusPct = 0.40f,
            defBonusPct = 0.34f,
            chakraRegenBonus = 6.0f,
            signatureSkillName = "Eight-Twister Ink Cannon",
            signatureSkillNameAr = "مدفع إعصار الثمانية"
        ),
        BijuuBeast(
            id = "kurama",
            tails = 9,
            name = "Kurama",
            nameAr = "كوراما",
            title = "Nine-Tails • Supreme Fox Spirit",
            titleAr = "ذو الأذيال التسعة • ثعلب النار الأسطوري",
            priceGold = 12000,
            primaryColor = Color(0xFFFF5400),
            glowColor = Color(0xFFFFD166),
            hpBonusPct = 0.52f,
            atkBonusPct = 0.50f,
            defBonusPct = 0.38f,
            chakraRegenBonus = 7.5f,
            signatureSkillName = "Kurama Tailed Beast Bomb",
            signatureSkillNameAr = "قنبلة البيجو لكوراما"
        ),
        BijuuBeast(
            id = "juubi",
            tails = 10,
            name = "Juubi",
            nameAr = "الجيوبي",
            title = "Ten-Tails • Divine Tree Calamity",
            titleAr = "ذو الأذيال العشرة • وحش الشجرة المقدسة",
            priceGold = 24000,
            primaryColor = Color(0xFF9D4EDD),
            glowColor = Color(0xFFFF0054),
            hpBonusPct = 0.68f,
            atkBonusPct = 0.66f,
            defBonusPct = 0.48f,
            chakraRegenBonus = 9.5f,
            signatureSkillName = "Tenpenchii Cataclysm Bomb",
            signatureSkillNameAr = "قنبلة كارثة العشرة ذيول"
        )
    )

    fun getById(id: String?): BijuuBeast? = if (id == null) null else beasts.firstOrNull { it.id == id }
}

object SquadRules {
    /**
     * Level milestones required to unlock each of the 4 auto-fighting squad companion slots:
     * - After first 9 levels -> Level 10
     * - After level 29 -> Level 30
     * - After level 49 -> Level 50
     * - At/after level 100 -> Level 100
     */
    val SLOT_UNLOCK_LEVELS = listOf(10, 30, 50, 100)
    const val MAX_ALLY_RANK = 15

    fun unlockedSlotsForLevel(level: Int): Int {
        var count = 0
        for (req in SLOT_UNLOCK_LEVELS) {
            if (level >= req) count++
        }
        return count
    }

    fun isSlotUnlocked(slotIndex: Int, level: Int): Boolean {
        val req = SLOT_UNLOCK_LEVELS.getOrNull(slotIndex) ?: return false
        return level >= req
    }

    fun requiredLevelForSlot(slotIndex: Int): Int = SLOT_UNLOCK_LEVELS.getOrElse(slotIndex) { 100 }

    fun nextUnlockLevel(level: Int): Int? = SLOT_UNLOCK_LEVELS.firstOrNull { level < it }

    fun allyUpgradeCost(currentRank: Int): Int = 300 + currentRank * currentRank * 140

    /**
     * Rank 1 companions start weak (~24% ATK, ~45% HP) so leaving them alone will NOT solo enemies.
     * Upgrading them from Lv 1 -> Lv 15 evolves them into true frontline allies.
     */
    fun allyAtkMultiplier(rank: Int): Float {
        val r = rank.coerceIn(1, MAX_ALLY_RANK)
        return 0.24f + (r - 1) * 0.065f
    }

    fun allyHpMultiplier(rank: Int): Float {
        val r = rank.coerceIn(1, MAX_ALLY_RANK)
        return 0.45f + (r - 1) * 0.065f
    }

    fun allyCooldownMultiplier(rank: Int): Float {
        val r = rank.coerceIn(1, MAX_ALLY_RANK)
        return (1.95f - (r - 1) * 0.072f).coerceAtLeast(0.92f)
    }
}

internal object StageGenerator {

    private data class EnemyBlueprint(
        val id: String,
        val name: String,
        val title: String,
        val behavior: EnemyBehaviorType,
        val bodyColor: Color,
        val accentColor: Color,
        val speed: Float
    )

    private val enemyPool = listOf(
        EnemyBlueprint("enemy_anbu", "Shadow ANBU Operative", "Masked Black-Ops", EnemyBehaviorType.ANBU_RUSHER, Color(0xFF2B2D42), Color(0xFF9E9E9E), 235f),
        EnemyBlueprint("sakura", "Sakura Haruno", "Cherry Blossom Brawler", EnemyBehaviorType.ANBU_RUSHER, Color(0xFFFF4D8D), Color(0xFFFFB3C6), 245f),
        EnemyBlueprint("sasuke", "Sasuke Uchiha", "Uchiha Prodigy", EnemyBehaviorType.ELITE_BLADE, Color(0xFF3F37C9), Color(0xFF9D4EDD), 265f),
        EnemyBlueprint("rock_lee", "Rock Lee", "Taijutsu Specialist", EnemyBehaviorType.ELITE_BLADE, Color(0xFF2D936C), Color(0xFF80ED99), 285f),
        EnemyBlueprint("kakashi", "Kakashi Hatake", "Copy Ninja Commander", EnemyBehaviorType.BOSS_KAGE, Color(0xFF3A7D5C), Color(0xFF48CAE4), 270f),
        EnemyBlueprint("gaara", "Gaara", "Fifth Kazekage", EnemyBehaviorType.AKATSUKI_CASTER, Color(0xFF8C2F39), Color(0xFFE9C46A), 245f),
        EnemyBlueprint("might_guy", "Might Guy", "Green Beast of Konoha", EnemyBehaviorType.ELITE_BLADE, Color(0xFF1B7A43), Color(0xFF52B788), 290f),
        EnemyBlueprint("deidara", "Deidara", "Explosion Artist", EnemyBehaviorType.AKATSUKI_CASTER, Color(0xFF2B2D42), Color(0xFFFFBE0B), 255f),
        EnemyBlueprint("sasori", "Sasori", "Red Sand Puppet Master", EnemyBehaviorType.AKATSUKI_CASTER, Color(0xFF780000), Color(0xFFFF758F), 252f),
        EnemyBlueprint("kisame", "Kisame Hoshigaki", "Mist Monster", EnemyBehaviorType.ELITE_BLADE, Color(0xFF1D3557), Color(0xFF00B4D8), 262f),
        EnemyBlueprint("itachi", "Itachi Uchiha", "Mangekyo Phantom", EnemyBehaviorType.AKATSUKI_CASTER, Color(0xFF1E1420), Color(0xFFE63946), 272f),
        EnemyBlueprint("jiraiya", "Jiraiya", "Toad Sage", EnemyBehaviorType.BOSS_KAGE, Color(0xFF9B2226), Color(0xFFF4A261), 266f),
        EnemyBlueprint("pain", "Pain", "Six Paths Leader", EnemyBehaviorType.BOSS_KAGE, Color(0xFF2B1B30), Color(0xFFB5179E), 276f),
        EnemyBlueprint("minato", "Minato Namikaze", "Yellow Flash", EnemyBehaviorType.ELITE_BLADE, Color(0xFFFFB703), Color(0xFFFFEA00), 295f),
        EnemyBlueprint("madara", "Madara Uchiha", "Ghost of the Uchiha", EnemyBehaviorType.BOSS_KAGE, Color(0xFF7A092B), Color(0xFF9D4EDD), 285f)
    )

    private val arcNamesEn = listOf(
        "Chunin Exam Gauntlet",
        "Sound Four Ambush",
        "Rogue Shinobi Hunt",
        "Kazekage Rescue Front",
        "Bridge of Heaven & Earth",
        "Akatsuki Suppression",
        "Rain Village Infiltration",
        "Five Kage Summit",
        "Fourth Great Ninja War",
        "Tailed Beast Eclipse"
    )

    fun generate500Stages(starterTen: List<StageConfig>): List<StageConfig> {
        val result = ArrayList<StageConfig>(500)
        result.addAll(starterTen)

        for (stageNum in 11..500) {
            val idx = stageNum - 1
            val enemyCount = when {
                stageNum <= 40 -> 2      // 1 vs 2
                stageNum <= 100 -> 3     // 1 vs 3
                stageNum <= 220 -> 4     // 1 vs 4
                else -> 5                // 1 vs 5
            }

            val isBoss = stageNum % 5 == 0
            val isMajorBoss = stageNum % 10 == 0
            val rankTier = when {
                stageNum <= 40 -> RankTier.ELITE_NINJA
                stageNum <= 120 -> RankTier.AKATSUKI
                stageNum <= 260 -> RankTier.LEGENDARY_SHINOBI
                stageNum <= 420 -> RankTier.TAILED_BEASTS
                else -> RankTier.FINAL_BOSS
            }
            val biome = ArenaBiome.entries[(stageNum / 10) % ArenaBiome.entries.size]
            val arcTitle = arcNamesEn[((stageNum - 11) / 49).coerceIn(0, arcNamesEn.lastIndex)]
            val stageTitle = if (isMajorBoss) {
                "$arcTitle Boss $stageNum"
            } else {
                "$arcTitle • Wave $stageNum"
            }

            val poolStart = ((stageNum - 11) / 38).coerceIn(0, enemyPool.size - 5)
            val leadBp = if (isMajorBoss) {
                enemyPool[(10 + ((stageNum / 10) % 5)).coerceIn(0, enemyPool.lastIndex)]
            } else {
                enemyPool[(poolStart + (stageNum % 6)).coerceIn(0, enemyPool.lastIndex)]
            }

            // Challenging scaling from stage 11 to 500
            val progress = stageNum - 10
            val combinedHp = (3400f + progress * 128f + (progress * progress) * 0.14f) *
                (if (isBoss) 1.32f else 1f)
            val divisor = 1f + (enemyCount - 1) * 0.68f
            val mainHp = (combinedHp / divisor * (if (isBoss) 1.35f else 1.0f)).roundToInt()
            val escortHp = (combinedHp / divisor * 0.84f).roundToInt()

            val baseAtk = (76f + progress * 1.55f + (if (isMajorBoss) 16f else 0f))
            val swarmAtkFactor = when (enemyCount) {
                2 -> 0.92f
                3 -> 0.84f
                4 -> 0.78f
                5 -> 0.72f
                else -> 1f
            }
            val leadAtk = (baseAtk * swarmAtkFactor).roundToInt()
            val escortAtk = (baseAtk * swarmAtkFactor * 0.88f).roundToInt()
            val leadDef = 24 + (progress / 4)
            val escortDef = 18 + (progress / 5)

            val mainEnemy = EnemyConfig(
                id = leadBp.id,
                name = leadBp.name,
                title = leadBp.title,
                rankTier = rankTier,
                behaviorType = if (isBoss) EnemyBehaviorType.BOSS_KAGE else leadBp.behavior,
                isBoss = isBoss,
                maxHp = mainHp,
                attackPower = leadAtk,
                defense = leadDef,
                moveSpeed = (leadBp.speed + (progress * 0.16f)).coerceAtMost(375f),
                bodyColor = leadBp.bodyColor,
                accentColor = leadBp.accentColor,
                description = "1 vs $enemyCount • Stage $stageNum Shinobi Combat"
            )

            val extras = (1 until enemyCount).map { slotOffset ->
                val bp = enemyPool[(poolStart + slotOffset * 2 + stageNum) % enemyPool.size]
                EnemyConfig(
                    id = bp.id,
                    name = bp.name,
                    title = bp.title,
                    rankTier = rankTier,
                    behaviorType = if (bp.behavior == EnemyBehaviorType.BOSS_KAGE) EnemyBehaviorType.ELITE_BLADE else bp.behavior,
                    isBoss = false,
                    maxHp = escortHp,
                    attackPower = escortAtk,
                    defense = escortDef,
                    moveSpeed = (bp.speed * 0.98f + (progress * 0.12f)).coerceAtMost(355f),
                    bodyColor = bp.bodyColor,
                    accentColor = bp.accentColor,
                    description = "Allied wave shinobi #$slotOffset"
                )
            }

            val rewardGold = 1500 + progress * 145 + (if (isBoss) 580 else 0) + (enemyCount - 1) * 360
            val rewardXp = 1350 + progress * 155 + (if (isBoss) 500 else 0) + (enemyCount - 1) * 300
            val recPower = 920 + progress * 22 + (enemyCount - 1) * 180

            result += StageConfig(
                index = idx,
                stageNumber = stageNum,
                id = "stage_$stageNum",
                title = stageTitle,
                subtitle = "Stage $stageNum • 1 vs $enemyCount",
                difficultyLabel = "1v$enemyCount • ${if (isMajorBoss) "Kage Boss" else if (isBoss) "Boss" else rankTier.label.substringAfter(". ")}",
                rankTier = rankTier,
                biome = biome,
                recommendedPower = recPower,
                rewardGold = rewardGold,
                rewardXp = rewardXp,
                rewardPreview = "+${rewardGold}G • +${rewardXp} XP • 1v$enemyCount",
                isPlayableInCurrentVersion = true,
                enemy = mainEnemy,
                extraEnemies = extras
            )
        }
        return result
    }
}
