package com.example.engine

import androidx.compose.ui.graphics.Color
import com.example.audio.SoundManager
import com.example.data.BijuuBeast
import com.example.data.BijuuCatalog
import com.example.data.CharacterTemplate
import com.example.data.ComputedPlayerStats
import com.example.data.EnemyBehaviorType
import com.example.data.GameDifficulty
import com.example.data.SquadRules
import com.example.data.StageConfig
import kotlin.math.abs
import kotlin.math.sign
import kotlin.random.Random

class CombatEngine(
    private val stage: StageConfig,
    val playerCharacter: CharacterTemplate,
    private val stats: ComputedPlayerStats,
    difficulty: GameDifficulty,
    private val soundManager: SoundManager? = null,
    val p2Character: CharacterTemplate? = null,
    private val p2Stats: ComputedPlayerStats? = null,
    val isPvpMode: Boolean = false,
    val isCoopBossMode: Boolean = false,
    val squadCompanions: List<SquadCompanionSpec> = emptyList(),
    val playerBijuu: BijuuBeast? = null
) {
    val arenaWidth = 1700f
    private val floorY = 0f
    private val gravity = 1950f

    private val abilityExecutor = CharacterAbilityExecutor(this, soundManager)

    val player: FighterState = createHeroFighter(
        slot = 1,
        character = playerCharacter,
        computedStats = stats,
        startX = if (isCoopBossMode) 320f else 380f,
        facingRight = true,
        bijuu = playerBijuu
    )

    val ally: FighterState? = if (isCoopBossMode && p2Character != null) {
        createHeroFighter(
            slot = 2,
            character = p2Character,
            computedStats = p2Stats ?: stats,
            startX = 480f,
            facingRight = true
        )
    } else null

    val squadAllies: MutableList<FighterState> = if (!isPvpMode && !isCoopBossMode) {
        val offsets = listOf(280f, 200f, 465f, 130f)
        squadCompanions.take(4).mapIndexed { idx, spec ->
            val rank = spec.allyRank.coerceIn(1, SquadRules.MAX_ALLY_RANK)
            val hpScale = SquadRules.allyHpMultiplier(rank)
            val atkScale = SquadRules.allyAtkMultiplier(rank) * (1f + (stats.squadBijuuMultiplier - 1f) * 0.45f)
            val scaledStats = spec.stats.copy(
                maxHp = (spec.stats.maxHp * hpScale).toInt().coerceAtLeast(95),
                attack = (spec.stats.attack * atkScale).toInt().coerceAtLeast(6)
            )
            createHeroFighter(
                slot = 10 + idx,
                character = spec.character,
                computedStats = scaledStats,
                startX = offsets.getOrElse(idx) { 240f },
                facingRight = true,
                bijuu = spec.bijuu,
                squadRank = rank
            )
        }.toMutableList()
    } else {
        mutableListOf()
    }

    val enemies: MutableList<FighterState> = if (isPvpMode && p2Character != null) {
        mutableListOf(
            createHeroFighter(
                slot = 2,
                character = p2Character,
                computedStats = p2Stats ?: stats,
                startX = 1220f,
                facingRight = false
            ).copy(isPlayer = false)
        )
    } else {
        val hpScale = if (isCoopBossMode) 1.65f else 1.0f
        val list = stage.allEnemies.mapIndexed { idx, cfg ->
            val spawnX = (1200f + idx * 86f).coerceAtMost(arenaWidth - 80f)
            FighterState(
                isPlayer = false,
                name = cfg.name,
                characterId = cfg.id,
                playerSlot = -idx,
                x = spawnX,
                y = 0f,
                facingRight = false,
                hp = cfg.maxHp * difficulty.enemyMultiplier * hpScale,
                maxHp = cfg.maxHp * difficulty.enemyMultiplier * hpScale,
                chakra = 100f,
                maxChakra = 100f,
                attack = cfg.attackPower * difficulty.enemyMultiplier,
                defense = cfg.defense.toFloat(),
                moveSpeed = cfg.moveSpeed,
                critChance = 0.08f,
                bodyColor = cfg.bodyColor,
                accentColor = cfg.accentColor,
                behaviorType = cfg.behaviorType,
                isBoss = cfg.isBoss
            )
        }.toMutableList()

        // 1-for-1 enemy mirror scaling: every squad ally brought by the player adds +1 enemy fighter
        if (!isCoopBossMode && squadAllies.isNotEmpty()) {
            val mirrorPool = listOf(
                Triple("enemy_anbu", "Shadow ANBU Mirror", EnemyBehaviorType.ANBU_RUSHER),
                Triple("sasuke", "Shadow Sasuke", EnemyBehaviorType.ELITE_BLADE),
                Triple("sakura", "Shadow Sakura", EnemyBehaviorType.ANBU_RUSHER),
                Triple("rock_lee", "Shadow Rock Lee", EnemyBehaviorType.ELITE_BLADE),
                Triple("gaara", "Shadow Gaara", EnemyBehaviorType.AKATSUKI_CASTER),
                Triple("deidara", "Shadow Deidara", EnemyBehaviorType.AKATSUKI_CASTER),
                Triple("kisame", "Shadow Kisame", EnemyBehaviorType.ELITE_BLADE),
                Triple("itachi", "Shadow Itachi", EnemyBehaviorType.AKATSUKI_CASTER)
            )
            val baseCount = list.size
            for (mIdx in 0 until squadAllies.size) {
                val (charId, mirrorName, behavior) = mirrorPool[(stage.stageNumber + mIdx) % mirrorPool.size]
                val totalIdx = baseCount + mIdx
                val spawnX = (1235f + (totalIdx % 5) * 78f + (totalIdx / 5) * 38f).coerceAtMost(arenaWidth - 75f)
                val ref = stage.enemy
                val mirrorHp = (ref.maxHp * 0.72f * difficulty.enemyMultiplier).coerceAtLeast(180f)
                val mirrorAtk = (ref.attackPower * 0.80f * difficulty.enemyMultiplier).coerceAtLeast(14f)
                list += FighterState(
                    isPlayer = false,
                    name = mirrorName,
                    characterId = charId,
                    playerSlot = -totalIdx,
                    x = spawnX,
                    y = 0f,
                    facingRight = false,
                    hp = mirrorHp,
                    maxHp = mirrorHp,
                    chakra = 100f,
                    maxChakra = 100f,
                    attack = mirrorAtk,
                    defense = (ref.defense * 0.85f),
                    moveSpeed = (ref.moveSpeed * 0.96f).coerceIn(220f, 360f),
                    critChance = 0.09f,
                    bodyColor = ref.bodyColor,
                    accentColor = ref.accentColor,
                    behaviorType = behavior,
                    isBoss = false
                )
            }
        }
        list
    }

    val enemy: FighterState
        get() = enemies.first()

    val projectiles = mutableListOf<Projectile>()
    val clones = mutableListOf<ShadowClone>()
    val burnZones = mutableListOf<BurnZone>()
    val hazards = mutableListOf<HazardWarning>()
    val particles = mutableListOf<Particle>()
    val afterImages = mutableListOf<AfterImage>()
    val slashArcs = mutableListOf<SlashArc>()
    val explosionRings = mutableListOf<ExplosionRing>()
    val lightningArcs = mutableListOf<LightningArc>()
    val floatingTexts = mutableListOf<FloatingText>()

    var cameraX: Float = 520f
    var screenShake: Float = 0f
    var ultimateFlashTimer: Float = 0f
    var hitStopTimer: Float = 0f

    var currentCombo: Int = 0
    var comboDecayTimer: Float = 0f
    var maxComboAchieved: Int = 0

    var battleFinished: Boolean = false
    var playerWon: Boolean = false
    private var finishDelayTimer: Float = 0f
    var readyToExitToRewards: Boolean = false

    private data class EnemyBrainState(
        var decisionTimer: Float,
        var desiredMove: Float = 0f,
        var attackCooldown: Float = 0.6f,
        var specialCooldown: Float = 2.4f,
        var blockTimer: Float = 0f
    )

    private data class AllyBrainState(
        var decisionTimer: Float = 0.1f,
        var attackCooldown: Float = 0.35f,
        var specialCooldown: Float = 1.8f,
        var techCooldown: Float = 3.0f,
        var ultCooldown: Float = 6.0f,
        var dodgeCooldown: Float = 1.2f
    )

    private val enemyBrains = MutableList(enemies.size) { idx ->
        EnemyBrainState(
            decisionTimer = 0.25f + idx * 0.12f,
            attackCooldown = 0.60f + idx * 0.22f,
            specialCooldown = 2.0f + idx * 0.55f
        )
    }

    private val squadBrains = MutableList(squadAllies.size) { idx ->
        AllyBrainState(
            decisionTimer = 0.08f + idx * 0.06f,
            attackCooldown = 0.25f + idx * 0.12f,
            specialCooldown = 1.4f + idx * 0.45f,
            techCooldown = 2.6f + idx * 0.55f,
            ultCooldown = 5.0f + idx * 0.9f
        )
    }

    val specialChakraCost: Float = (playerCharacter.abilities.specialChakraCost - if (stats.hasFlameSeal) 5f else 0f).coerceAtLeast(10f)
    val secondaryChakraCost: Float = playerCharacter.abilities.techniqueChakraCost
    val ultimateChakraCost: Float = playerCharacter.abilities.ultimateChakraCost
    val transformChakraCost: Float = 45f

    private fun createHeroFighter(
        slot: Int,
        character: CharacterTemplate,
        computedStats: ComputedPlayerStats,
        startX: Float,
        facingRight: Boolean,
        bijuu: BijuuBeast? = null,
        squadRank: Int = 1
    ): FighterState {
        return FighterState(
            isPlayer = true,
            name = character.name,
            characterId = character.id,
            playerSlot = slot,
            x = startX,
            y = 0f,
            facingRight = facingRight,
            hp = computedStats.maxHp.toFloat(),
            maxHp = computedStats.maxHp.toFloat(),
            chakra = computedStats.maxChakra * 0.55f,
            maxChakra = computedStats.maxChakra.toFloat(),
            attack = computedStats.attack.toFloat(),
            defense = computedStats.defense.toFloat(),
            moveSpeed = computedStats.speed * 3.1f,
            critChance = computedStats.critChance,
            bodyColor = character.primaryColor,
            accentColor = character.chakraColor,
            bijuuId = bijuu?.id,
            bijuuTails = bijuu?.tails ?: 0,
            bijuuColor = bijuu?.primaryColor,
            bijuuBombCooldown = 3.8f + (slot % 3) * 0.6f,
            squadRank = squadRank
        )
    }

    fun step(rawDt: Float, input: CombatInputState, p2Input: CombatInputState = CombatInputState()) {
        val dt = rawDt.coerceIn(0f, 0.04f)
        if (dt <= 0f) return

        updateVfx(dt)
        if (screenShake > 0f) screenShake = (screenShake - dt * 28f).coerceAtLeast(0f)
        if (ultimateFlashTimer > 0f) ultimateFlashTimer = (ultimateFlashTimer - dt).coerceAtLeast(0f)

        if (hitStopTimer > 0f) {
            hitStopTimer -= dt
            return
        }

        if (battleFinished) {
            finishDelayTimer += dt
            if (finishDelayTimer >= 1.35f) {
                readyToExitToRewards = true
            }
            applyPhysics(player, dt)
            ally?.let { applyPhysics(it, dt) }
            squadAllies.forEach { applyPhysics(it, dt) }
            enemies.forEach { applyPhysics(it, dt) }
            return
        }

        if (comboDecayTimer > 0f) {
            comboDecayTimer -= dt
            if (comboDecayTimer <= 0f) currentCombo = 0
        }

        regenHero(player, stats, dt)
        ally?.let { regenHero(it, p2Stats ?: stats, dt) }
        squadAllies.forEachIndexed { idx, sa ->
            val spec = squadCompanions.getOrNull(idx)
            regenHero(sa, spec?.stats ?: stats, dt)
        }
        if (isPvpMode) {
            regenHero(enemy, p2Stats ?: stats, dt)
        } else {
            enemies.forEach { e ->
                if (e.hp > 0f) {
                    e.chakra = (e.chakra + 8f * dt).coerceAtMost(e.maxChakra)
                    if (e.bossPhase == 2 && Random.nextFloat() < 0.35f) {
                        spawnAuraParticle(e, Color(0xFFFF0054))
                    }
                }
            }
        }

        // Update Player 1
        val focusEnemy = nearestAliveEnemyTo(player.x)
        if (player.hp > 0f) {
            updateHeroFighter(player, playerCharacter, stats, dt, input, target = focusEnemy)
            tickBijuuAutonomousStrike(player, focusEnemy, dt)
        } else {
            tickFighterTimers(player, dt)
        }

        // Update Auto-Fighting Squad Allies (Lv 10 / 30 / 50 / 100)
        squadAllies.forEachIndexed { idx, sa ->
            if (sa.hp > 0f) {
                updateSquadAllyAi(idx, dt)
                tickBijuuAutonomousStrike(sa, nearestAliveEnemyTo(sa.x), dt)
            } else {
                tickFighterTimers(sa, dt)
            }
        }

        // Update P2 (either Co-op Ally OR PvP Opponent) & Enemy AI(s)
        if (isCoopBossMode && ally != null) {
            if (ally.hp > 0f) {
                updateHeroFighter(ally, p2Character ?: playerCharacter, p2Stats ?: stats, dt, p2Input, target = focusEnemy)
            } else {
                tickFighterTimers(ally, dt)
            }
            for (i in enemies.indices) {
                updateEnemyAi(i, dt)
            }
        } else if (isPvpMode) {
            if (enemy.hp > 0f) {
                updateHeroFighter(enemy, p2Character ?: playerCharacter, p2Stats ?: stats, dt, p2Input, target = player)
            } else {
                tickFighterTimers(enemy, dt)
            }
        } else {
            for (i in enemies.indices) {
                if (enemies[i].hp > 0f) {
                    updateEnemyAi(i, dt)
                } else {
                    tickFighterTimers(enemies[i], dt)
                }
            }
        }

        applyPhysics(player, dt)
        ally?.let { applyPhysics(it, dt) }
        squadAllies.forEach { applyPhysics(it, dt) }
        enemies.forEach { applyPhysics(it, dt) }

        resolveMeleeHits()
        updateClones(dt)
        updateBurnZones(dt)
        updateProjectiles(dt)
        updateHazards(dt)

        val anchorHero = if (player.hp > 0f) player else allAliveHeroes().firstOrNull() ?: player
        val anchorEnemy = nearestAliveEnemyTo(anchorHero.x)
        val camTarget = when {
            isCoopBossMode && ally != null && player.hp > 0f && ally.hp > 0f ->
                (player.x * 0.35f + ally.x * 0.35f + anchorEnemy.x * 0.30f)
            isCoopBossMode && ally != null && player.hp <= 0f && ally.hp > 0f ->
                (ally.x * 0.65f + anchorEnemy.x * 0.35f)
            else -> (anchorHero.x * 0.62f + anchorEnemy.x * 0.38f)
        }.coerceIn(320f, arenaWidth - 320f)
        cameraX += (camTarget - cameraX) * (dt * 6.5f).coerceAtMost(1f)

        checkBattleEnd()
    }

    private fun regenHero(f: FighterState, s: ComputedPlayerStats, dt: Float) {
        if (f.hp <= 0f) return
        val regenRate = s.chakraRegenPerSec * (if (f.isTransformed) 1.45f else 1f)
        f.chakra = (f.chakra + regenRate * dt).coerceAtMost(f.maxChakra)
        if (f.isTransformed) {
            f.transformTimer -= dt
            if (Random.nextFloat() < 0.45f) {
                spawnAuraParticle(f, f.accentColor)
            }
            if (f.transformTimer <= 0f) {
                f.isTransformed = false
                floatingTexts += FloatingText(f.x, f.y - 130f, "MODE FADED", Color.LightGray, 0.9f)
            }
        }
        if (f.bijuuTails > 0 && Random.nextFloat() < 0.22f) {
            spawnAuraParticle(f, f.bijuuColor ?: f.accentColor)
        }
    }

    private fun tickBijuuAutonomousStrike(f: FighterState, target: FighterState, dt: Float) {
        if (f.bijuuTails <= 0 || f.hp <= 0f || target.hp <= 0f) return
        f.bijuuBombCooldown -= dt
        if (f.bijuuBombCooldown <= 0f) {
            val beast = BijuuCatalog.getById(f.bijuuId)
            val tailFactor = 1f + f.bijuuTails * 0.14f
            val isSquadAlly = f.playerSlot >= 10
            val cdMult = if (isSquadAlly) SquadRules.allyCooldownMultiplier(f.squadRank) else 1f
            val dmgScale = if (isSquadAlly) {
                (0.30f + (f.squadRank - 1) * 0.055f) * stats.squadBijuuMultiplier
            } else {
                stats.squadBijuuMultiplier
            }
            f.bijuuBombCooldown = (4.6f - f.bijuuTails * 0.14f).coerceAtLeast(3.0f) * cdMult
            val dx = target.x - f.x
            if (abs(dx) <= 680f) {
                val dir = if (dx >= 0f) 1f else -1f
                val beastColor = beast?.primaryColor ?: f.bijuuColor ?: f.accentColor
                val glowColor = beast?.glowColor ?: Color(0xFFFFD166)
                projectiles += Projectile(
                    ownerSlot = f.playerSlot,
                    fromPlayer = true,
                    x = f.x + dir * 46f,
                    y = f.y - 68f,
                    vx = dir * 760f,
                    vy = 0f,
                    radius = 20f + f.bijuuTails * 1.6f,
                    damage = f.attack * 1.18f * tailFactor * dmgScale,
                    color = beastColor,
                    coreColor = glowColor,
                    life = 1.25f,
                    piercing = f.bijuuTails >= 6
                )
                spawnBurst(f.x + dir * 42f, f.y - 68f, beastColor, 10)
                if (beast != null) {
                    floatingTexts += FloatingText(
                        f.x,
                        f.y - 145f,
                        "${beast.name.uppercase()} BLAST!",
                        glowColor,
                        0.85f,
                        isLarge = f.bijuuTails >= 7
                    )
                }
            }
        }
    }

    private fun allAliveHeroes(): List<FighterState> = buildList {
        if (player.hp > 0f) add(player)
        ally?.takeIf { it.hp > 0f }?.let { add(it) }
        squadAllies.forEach { if (it.hp > 0f) add(it) }
    }

    fun nearestAliveHeroTo(xPos: Float): FighterState {
        return allAliveHeroes().minByOrNull { abs(it.x - xPos) } ?: player
    }

    fun nearestAliveEnemyTo(xPos: Float): FighterState {
        return enemies.filter { it.hp > 0f }.minByOrNull { abs(it.x - xPos) } ?: enemies.first()
    }

    private fun findHeroBySlot(ownerSlot: Int): FighterState {
        if (ownerSlot == 1) return player
        if (ownerSlot == 2 && ally != null) return ally
        return squadAllies.firstOrNull { it.playerSlot == ownerSlot } ?: player
    }

    private fun findEnemyBySlot(ownerSlot: Int): FighterState {
        val idx = -ownerSlot
        return enemies.getOrNull(idx) ?: enemies.first()
    }

    private fun checkBattleEnd() {
        if (battleFinished) return

        // Handle individual enemy KOs cleanly so multi-enemy battles feel responsive
        enemies.forEach { e ->
            if (e.hp <= 0f && e.actionState != FighterActionState.KO) {
                e.hp = 0f
                e.actionState = FighterActionState.KO
                e.vx = if (player.x < e.x) 250f else -250f
                e.vy = -300f
                explosionRings += ExplosionRing(e.x, e.y - 60f, 130f, e.accentColor, 0.4f, 0.4f)
                spawnBurst(e.x, e.y - 60f, e.accentColor, 20)
            }
        }

        if (enemies.all { it.hp <= 0f }) {
            if (player.hp > 0f) {
                player.actionState = FighterActionState.VICTORY
                player.vx = 0f
            }
            ally?.let {
                if (it.hp > 0f) {
                    it.actionState = FighterActionState.VICTORY
                    it.vx = 0f
                }
            }
            squadAllies.forEach { sa ->
                if (sa.hp > 0f) {
                    sa.actionState = FighterActionState.VICTORY
                    sa.vx = 0f
                }
            }
            battleFinished = true
            playerWon = true
            screenShake = 18f
            soundManager?.playVictory()
            soundManager?.vibrateImpact(heavy = true)
            return
        }

        // Individual hero / squad KOs
        if (player.hp <= 0f && player.actionState != FighterActionState.KO) {
            player.hp = 0f
            player.actionState = FighterActionState.KO
            player.vx = if (enemy.x < player.x) 240f else -240f
            player.vy = -280f
        }
        ally?.let {
            if (it.hp <= 0f && it.actionState != FighterActionState.KO) {
                it.hp = 0f
                it.actionState = FighterActionState.KO
                it.vx = 0f
            }
        }
        squadAllies.forEach { sa ->
            if (sa.hp <= 0f && sa.actionState != FighterActionState.KO) {
                sa.hp = 0f
                sa.actionState = FighterActionState.KO
                sa.vx = 0f
            }
        }

        val allHeroesDown = player.hp <= 0f &&
            (ally == null || ally.hp <= 0f) &&
            squadAllies.all { it.hp <= 0f }

        if (allHeroesDown) {
            if (isPvpMode) {
                enemy.actionState = FighterActionState.VICTORY
                enemy.vx = 0f
            }
            battleFinished = true
            playerWon = false
            screenShake = 16f
            soundManager?.playHit()
            soundManager?.vibrateImpact(heavy = true)
            explosionRings += ExplosionRing(player.x, player.y - 60f, 125f, Color(0xFFFF0054), 0.4f, 0.4f)
        }
    }

    private fun updateSquadAllyAi(squadIndex: Int, dt: Float) {
        val f = squadAllies[squadIndex]
        val spec = squadCompanions.getOrNull(squadIndex) ?: return
        val brain = squadBrains[squadIndex]
        val target = nearestAliveEnemyTo(f.x)
        if (target.hp <= 0f) return

        brain.decisionTimer -= dt
        brain.attackCooldown = (brain.attackCooldown - dt).coerceAtLeast(0f)
        brain.specialCooldown = (brain.specialCooldown - dt).coerceAtLeast(0f)
        brain.techCooldown = (brain.techCooldown - dt).coerceAtLeast(0f)
        brain.ultCooldown = (brain.ultCooldown - dt).coerceAtLeast(0f)
        brain.dodgeCooldown = (brain.dodgeCooldown - dt).coerceAtLeast(0f)

        val dx = target.x - f.x
        val dist = abs(dx)
        val dir = if (dx >= 0f) 1f else -1f

        val enemyThreatClose = enemies.any {
            it.hp > 0f && abs(it.x - f.x) < 120f && it.actionState in setOf(
                FighterActionState.ATTACK_2, FighterActionState.ATTACK_3, FighterActionState.ULTIMATE
            )
        }

        val wantsUltimate = brain.ultCooldown <= 0f &&
            f.chakra >= spec.character.abilities.ultimateChakraCost &&
            f.ultimateCooldown <= 0f &&
            dist < 380f
        val wantsSpecial = !wantsUltimate &&
            brain.specialCooldown <= 0f &&
            f.chakra >= spec.character.abilities.specialChakraCost &&
            f.specialCooldown <= 0f &&
            dist in 70f..430f
        val wantsTech = !wantsUltimate && !wantsSpecial &&
            brain.techCooldown <= 0f &&
            f.chakra >= spec.character.abilities.techniqueChakraCost &&
            f.secondaryCooldown <= 0f &&
            dist < 360f
        val wantsDodge = enemyThreatClose && brain.dodgeCooldown <= 0f && f.dodgeCooldown <= 0f && Random.nextFloat() < 0.35f
        val wantsMelee = dist <= 115f && brain.attackCooldown <= 0f
        val wantsTransform = !f.isTransformed &&
            (spec.stats.hasTransformation || f.characterId != "kaelen") &&
            f.chakra >= transformChakraCost &&
            f.hp < f.maxHp * 0.72f

        val cdScale = SquadRules.allyCooldownMultiplier(f.squadRank)
        if (wantsUltimate) brain.ultCooldown = 7.5f * cdScale
        if (wantsSpecial) brain.specialCooldown = 2.6f * cdScale
        if (wantsTech) brain.techCooldown = 4.2f * cdScale
        if (wantsDodge) brain.dodgeCooldown = 1.8f * cdScale
        if (wantsMelee) brain.attackCooldown = 0.42f * cdScale

        val desiredMove = when {
            dist > 105f -> dir
            dist < 48f -> -dir * 0.4f
            else -> 0f
        }
        val jumpUp = !target.isGrounded && f.isGrounded && dist < 160f && Random.nextFloat() < 0.08f

        val aiInput = CombatInputState(
            moveX = desiredMove,
            jumpPressed = jumpUp,
            normalPressed = wantsMelee,
            specialPressed = wantsSpecial,
            secondaryPressed = wantsTech,
            ultimatePressed = wantsUltimate,
            blockHeld = enemyThreatClose && !wantsDodge && dist < 115f && Random.nextFloat() < 0.25f,
            dodgePressed = wantsDodge,
            transformPressed = wantsTransform
        )
        updateHeroFighter(f, spec.character, spec.stats, dt, aiInput, target)
    }

    private fun updateHeroFighter(
        f: FighterState,
        charTpl: CharacterTemplate,
        fStats: ComputedPlayerStats,
        dt: Float,
        input: CombatInputState,
        target: FighterState
    ) {
        tickFighterTimers(f, dt)

        if (f.stunTimer > 0f) {
            f.vx *= 0.78f
            f.actionState = FighterActionState.HITSTUN
            return
        }

        val locked = f.actionState in setOf(
            FighterActionState.ATTACK_1,
            FighterActionState.ATTACK_2,
            FighterActionState.ATTACK_3,
            FighterActionState.SPECIAL,
            FighterActionState.TECHNIQUE,
            FighterActionState.ULTIMATE,
            FighterActionState.DODGE,
            FighterActionState.HITSTUN,
            FighterActionState.TRANSFORM
        )

        val canChainCombo = f.actionState in setOf(FighterActionState.ATTACK_1, FighterActionState.ATTACK_2) &&
            f.stateTimer > f.stateDuration * 0.45f

        val canTransform = fStats.hasTransformation || isPvpMode || isCoopBossMode || f.characterId != "kaelen"
        if (input.transformPressed && canTransform && !f.isTransformed && f.chakra >= transformChakraCost && !locked) {
            f.chakra -= transformChakraCost
            f.isTransformed = true
            f.transformTimer = 15f + fStats.transformBonusDurationSec
            f.actionState = FighterActionState.TRANSFORM
            f.stateTimer = 0f
            f.stateDuration = 0.45f
            f.invulnTimer = 0.6f
            f.vx = 0f
            screenShake = 12f
            soundManager?.playUltimate()
            soundManager?.vibrateImpact(heavy = true)
            abilityExecutor.executeTransform(f)
            return
        }

        if (input.ultimatePressed && f.chakra >= charTpl.abilities.ultimateChakraCost && f.ultimateCooldown <= 0f &&
            f.actionState != FighterActionState.HITSTUN && f.actionState != FighterActionState.ULTIMATE
        ) {
            f.chakra -= charTpl.abilities.ultimateChakraCost
            f.ultimateCooldown = charTpl.abilities.ultimateCooldownSec
            f.actionState = FighterActionState.ULTIMATE
            f.stateTimer = 0f
            f.stateDuration = 0.68f
            f.invulnTimer = 0.85f
            f.facingRight = target.x >= f.x
            f.vx = (if (f.facingRight) 1f else -1f) * 320f
            f.attackHitDelivered = false
            abilityExecutor.executeUltimate(f, fStats, target)
            return
        }

        val canCancelIntoJutsu = f.actionState in setOf(
            FighterActionState.ATTACK_1,
            FighterActionState.ATTACK_2,
            FighterActionState.ATTACK_3
        ) && f.stateTimer > f.stateDuration * 0.45f

        val specCost = (charTpl.abilities.specialChakraCost - if (fStats.hasFlameSeal) 5f else 0f).coerceAtLeast(10f)
        if (input.specialPressed && f.chakra >= specCost && f.specialCooldown <= 0f && (!locked || canCancelIntoJutsu)) {
            f.chakra -= specCost
            f.specialCooldown = charTpl.abilities.specialCooldownSec
            f.actionState = FighterActionState.SPECIAL
            f.stateTimer = 0f
            f.stateDuration = 0.42f
            f.facingRight = target.x >= f.x
            f.vx = (if (f.facingRight) 1f else -1f) * 180f
            f.attackHitDelivered = false
            soundManager?.playSpecial()
            abilityExecutor.executeSpecial(f, fStats, target)
            return
        }

        val techCost = charTpl.abilities.techniqueChakraCost
        if (input.secondaryPressed && f.chakra >= techCost && f.secondaryCooldown <= 0f && (!locked || canCancelIntoJutsu)) {
            f.chakra -= techCost
            f.secondaryCooldown = charTpl.abilities.techniqueCooldownSec
            f.actionState = FighterActionState.TECHNIQUE
            f.stateTimer = 0f
            f.stateDuration = 0.38f
            f.facingRight = target.x >= f.x
            f.vx = (if (f.facingRight) 1f else -1f) * 90f
            f.attackHitDelivered = false
            abilityExecutor.executeTechnique(f, fStats, target)
            return
        }

        if (input.dodgePressed && f.dodgeCooldown <= 0f && f.actionState != FighterActionState.HITSTUN) {
            val dir = if (abs(input.moveX) > 0.2f) sign(input.moveX) else if (f.facingRight) 1f else -1f
            f.facingRight = dir > 0f
            f.actionState = FighterActionState.DODGE
            f.stateTimer = 0f
            f.stateDuration = 0.26f
            f.dodgeCooldown = 0.65f
            f.invulnTimer = if (fStats.hasExtendedDodge) 0.42f else 0.28f
            f.vx = dir * 820f
            soundManager?.playDodge()
            afterImages += AfterImage(f.x, f.y, f.facingRight, 0.3f, f.accentColor, FighterActionState.DODGE, f.characterId)
            lightningArcs += LightningArc(
                startX = f.x,
                startY = f.y - 60f,
                endX = f.x + dir * 95f,
                endY = f.y - 60f,
                color = Color(0xFF4CC9F0),
                life = 0.18f,
                maxLife = 0.18f,
                seed = Random.nextInt()
            )
            return
        }

        if (input.normalPressed && (!locked || canChainCombo)) {
            val nextStep = if (f.comboResetTimer > 0f) (f.comboStep % 3) + 1 else 1
            f.comboStep = nextStep
            f.comboResetTimer = 0.85f
            f.actionState = when (nextStep) {
                1 -> FighterActionState.ATTACK_1
                2 -> FighterActionState.ATTACK_2
                else -> FighterActionState.ATTACK_3
            }
            f.stateTimer = 0f
            f.stateDuration = if (nextStep == 3) 0.38f else 0.28f
            f.attackHitDelivered = false
            if (abs(input.moveX) > 0.2f) {
                f.facingRight = input.moveX > 0f
            } else {
                f.facingRight = target.x >= f.x
            }
            f.vx = (if (f.facingRight) 1f else -1f) * (if (nextStep == 3) 260f else 170f)
            soundManager?.playSlash()
            slashArcs += SlashArc(
                x = f.x + (if (f.facingRight) 52f else -52f),
                y = f.y - 62f,
                facingRight = f.facingRight,
                radius = if (nextStep == 3) 76f else 58f,
                color = if (f.isTransformed) Color(0xFF9D4EDD) else f.accentColor,
                life = 0.18f,
                maxLife = 0.18f
            )
            return
        }

        if (locked) {
            if (f.actionState == FighterActionState.DODGE && Random.nextFloat() < 0.6f) {
                afterImages += AfterImage(f.x, f.y, f.facingRight, 0.22f, f.accentColor, FighterActionState.DODGE, f.characterId)
            }
            return
        }

        if (input.blockHeld && f.isGrounded) {
            f.actionState = FighterActionState.BLOCK
            f.vx *= 0.6f
            f.facingRight = target.x >= f.x
            return
        }

        if (input.jumpPressed && f.isGrounded) {
            f.vy = -760f
            f.actionState = FighterActionState.JUMP
            soundManager?.playDodge()
            spawnBurst(f.x, 0f, Color(0xFFB8B0C8), 6)
        }

        val speedMult = if (f.isTransformed) 1.2f else 1f
        if (abs(input.moveX) > 0.12f) {
            f.vx = input.moveX * f.moveSpeed * speedMult
            f.facingRight = input.moveX > 0f
            if (f.isGrounded) f.actionState = FighterActionState.RUN
        } else {
            f.vx *= 0.72f
            if (abs(f.vx) < 12f) f.vx = 0f
            if (f.isGrounded) f.actionState = FighterActionState.IDLE
        }

        if (!f.isGrounded) {
            f.actionState = FighterActionState.JUMP
        }
    }

    private fun updateEnemyAi(enemyIndex: Int, dt: Float) {
        val e = enemies[enemyIndex]
        val brain = enemyBrains[enemyIndex]
        tickFighterTimers(e, dt)

        if (e.stunTimer > 0f) {
            e.vx *= 0.75f
            e.actionState = FighterActionState.HITSTUN
            return
        }

        if (e.isBoss && e.bossPhase == 1 && e.hp <= e.maxHp * 0.5f) {
            e.bossPhase = 2
            e.superArmor = true
            e.actionState = FighterActionState.TRANSFORM
            e.stateTimer = 0f
            e.stateDuration = 0.55f
            e.invulnTimer = 0.7f
            e.vx = 0f
            screenShake = 18f
            soundManager?.playUltimate()
            spawnBurst(e.x, e.y - 70f, Color(0xFFFF0054), 30)
            floatingTexts += FloatingText(e.x, e.y - 150f, "PHASE 2: PHANTOM SUSANOO!", Color(0xFFFF0054), 1.35f, true)
            return
        }

        val locked = e.actionState in setOf(
            FighterActionState.ATTACK_1,
            FighterActionState.ATTACK_2,
            FighterActionState.ATTACK_3,
            FighterActionState.SPECIAL,
            FighterActionState.TECHNIQUE,
            FighterActionState.ULTIMATE,
            FighterActionState.DODGE,
            FighterActionState.HITSTUN,
            FighterActionState.TRANSFORM
        )
        if (locked) return

        // Slightly spread multi-enemy cadence while keeping battles intense and challenging
        val swarmDelayScale = if (enemies.size > 1) 1f + (enemies.size - 1) * 0.08f else 1f
        brain.attackCooldown = (brain.attackCooldown - dt).coerceAtLeast(0f)
        brain.specialCooldown = (brain.specialCooldown - dt).coerceAtLeast(0f)
        brain.blockTimer = (brain.blockTimer - dt).coerceAtLeast(0f)
        brain.decisionTimer -= dt

        val targetHero = nearestAliveHeroTo(e.x)
        val dx = targetHero.x - e.x
        val dist = abs(dx)
        val dirToPlayer = if (dx >= 0f) 1f else -1f
        e.facingRight = dirToPlayer > 0f

        if (brain.blockTimer > 0f && e.isGrounded) {
            e.actionState = FighterActionState.BLOCK
            e.vx *= 0.6f
            return
        }

        val playerAttacking = targetHero.actionState in setOf(FighterActionState.ATTACK_1, FighterActionState.ATTACK_2)
        if (playerAttacking && dist < 140f && e.isGrounded && brain.decisionTimer <= 0f) {
            val blockChance = when (e.behaviorType) {
                EnemyBehaviorType.ANBU_RUSHER -> 0.26f
                EnemyBehaviorType.ELITE_BLADE -> 0.44f
                EnemyBehaviorType.AKATSUKI_CASTER -> 0.32f
                EnemyBehaviorType.BOSS_KAGE -> 0.42f
            }
            if (Random.nextFloat() < blockChance) {
                brain.blockTimer = 0.42f
                brain.decisionTimer = 0.40f
                return
            }
        }

        if (brain.decisionTimer <= 0f) {
            brain.decisionTimer = when (e.behaviorType) {
                EnemyBehaviorType.ANBU_RUSHER -> 0.22f
                EnemyBehaviorType.ELITE_BLADE -> 0.19f
                EnemyBehaviorType.AKATSUKI_CASTER -> 0.25f
                EnemyBehaviorType.BOSS_KAGE -> if (e.bossPhase == 2) 0.15f else 0.20f
            } * swarmDelayScale

            when (e.behaviorType) {
                EnemyBehaviorType.ANBU_RUSHER -> {
                    brain.desiredMove = if (dist > 90f) dirToPlayer else 0f
                    if (dist > 280f && brain.specialCooldown <= 0f) {
                        triggerEnemySpecial(e, brain, dirToPlayer, swarmDelayScale)
                        return
                    }
                }
                EnemyBehaviorType.ELITE_BLADE -> {
                    if (dist in 180f..340f && brain.specialCooldown <= 0f) {
                        e.actionState = FighterActionState.ATTACK_3
                        e.stateTimer = 0f
                        e.stateDuration = 0.42f
                        e.attackHitDelivered = false
                        e.vx = dirToPlayer * 620f
                        brain.specialCooldown = 2.5f * swarmDelayScale
                        soundManager?.playSlash()
                        slashArcs += SlashArc(e.x + dirToPlayer * 50f, e.y - 60f, e.facingRight, 70f, e.accentColor, 0.2f, 0.2f)
                        return
                    }
                    brain.desiredMove = if (dist > 95f) dirToPlayer else -dirToPlayer * 0.4f
                }
                EnemyBehaviorType.AKATSUKI_CASTER -> {
                    if (dist < 110f && brain.specialCooldown <= 0f) {
                        afterImages += AfterImage(e.x, e.y, e.facingRight, 0.3f, e.accentColor, characterId = e.characterId)
                        e.x = (targetHero.x - dirToPlayer * 220f).coerceIn(90f, arenaWidth - 90f)
                        afterImages += AfterImage(e.x, e.y, e.facingRight, 0.3f, e.accentColor, characterId = e.characterId)
                        brain.specialCooldown = 2.4f * swarmDelayScale
                        soundManager?.playDodge()
                        return
                    }
                    if (dist > 170f && brain.specialCooldown <= 0f) {
                        triggerEnemySpecial(e, brain, dirToPlayer, swarmDelayScale)
                        return
                    }
                    brain.desiredMove = when {
                        dist < 160f -> -dirToPlayer * 0.85f
                        dist > 340f -> dirToPlayer * 0.9f
                        else -> 0f
                    }
                }
                EnemyBehaviorType.BOSS_KAGE -> {
                    if (brain.specialCooldown <= 0f) {
                        triggerBossPattern(e, brain, dirToPlayer, dist, targetHero, swarmDelayScale)
                        return
                    }
                    brain.desiredMove = if (dist > 110f) dirToPlayer else 0f
                }
            }
        }

        if (dist <= 112f && brain.attackCooldown <= 0f && e.isGrounded) {
            val step = Random.nextInt(1, 3)
            e.actionState = if (step == 1) FighterActionState.ATTACK_1 else FighterActionState.ATTACK_2
            e.stateTimer = 0f
            e.stateDuration = 0.38f
            e.attackHitDelivered = false
            e.vx = dirToPlayer * 140f
            brain.attackCooldown = (if (e.bossPhase == 2) 0.45f else 0.68f) * swarmDelayScale
            soundManager?.playSlash()
            slashArcs += SlashArc(e.x + dirToPlayer * 48f, e.y - 60f, e.facingRight, 62f, e.accentColor, 0.18f, 0.18f)
            return
        }

        if (abs(brain.desiredMove) > 0.1f) {
            val spd = e.moveSpeed * (if (e.bossPhase == 2) 1.2f else 1f)
            e.vx = brain.desiredMove * spd
            if (e.isGrounded) e.actionState = FighterActionState.RUN
        } else {
            e.vx *= 0.72f
            if (e.isGrounded) e.actionState = FighterActionState.IDLE
        }
    }

    private fun triggerEnemySpecial(
        e: FighterState,
        brain: EnemyBrainState,
        dir: Float,
        swarmScale: Float
    ) {
        e.actionState = FighterActionState.SPECIAL
        e.stateTimer = 0f
        e.stateDuration = 0.45f
        e.vx = 0f
        brain.specialCooldown = (if (e.behaviorType == EnemyBehaviorType.AKATSUKI_CASTER) 1.9f else 2.8f) * swarmScale
        soundManager?.playSpecial()

        when (e.behaviorType) {
            EnemyBehaviorType.ANBU_RUSHER -> {
                projectiles += Projectile(
                    ownerSlot = e.playerSlot,
                    fromPlayer = false,
                    x = e.x + dir * 35f,
                    y = e.y - 65f,
                    vx = dir * 560f,
                    vy = 0f,
                    radius = 14f,
                    damage = e.attack * 1.15f,
                    color = Color(0xFFBDBDBD),
                    coreColor = Color.White,
                    life = 1.6f
                )
            }
            EnemyBehaviorType.AKATSUKI_CASTER -> {
                for (offsetY in listOf(-12f, 18f)) {
                    projectiles += Projectile(
                        ownerSlot = e.playerSlot,
                        fromPlayer = false,
                        x = e.x + dir * 40f,
                        y = e.y - 64f + offsetY,
                        vx = dir * 510f,
                        vy = offsetY * 1.6f,
                        radius = 22f,
                        damage = e.attack * 1.3f,
                        color = Color(0xFFE63946),
                        coreColor = Color(0xFF9D4EDD),
                        life = 2.0f
                    )
                }
            }
            else -> {
                projectiles += Projectile(
                    ownerSlot = e.playerSlot,
                    fromPlayer = false,
                    x = e.x + dir * 40f,
                    y = e.y - 64f,
                    vx = dir * 560f,
                    vy = 0f,
                    radius = 20f,
                    damage = e.attack * 1.25f,
                    color = e.accentColor,
                    coreColor = Color.White,
                    life = 1.7f
                )
            }
        }
    }

    private fun triggerBossPattern(
        e: FighterState,
        brain: EnemyBrainState,
        dir: Float,
        dist: Float,
        targetHero: FighterState,
        swarmScale: Float
    ) {
        val phase2 = e.bossPhase == 2
        brain.specialCooldown = (if (phase2) 1.85f else 2.65f) * swarmScale
        val roll = Random.nextFloat()

        when {
            roll < 0.4f -> {
                e.actionState = FighterActionState.SPECIAL
                e.stateTimer = 0f
                e.stateDuration = 0.48f
                e.vx = -dir * 120f
                soundManager?.playSpecial()
                for (vy in listOf(-110f, 0f, 110f)) {
                    projectiles += Projectile(
                        ownerSlot = e.playerSlot,
                        fromPlayer = false,
                        x = e.x + dir * 45f,
                        y = e.y - 68f,
                        vx = dir * 580f,
                        vy = vy,
                        radius = 20f,
                        damage = e.attack * 1.15f,
                        color = Color(0xFFFF0054),
                        coreColor = Color.White,
                        life = 1.8f
                    )
                }
            }
            roll < 0.75f || dist > 260f -> {
                e.actionState = FighterActionState.ULTIMATE
                e.stateTimer = 0f
                e.stateDuration = 0.62f
                e.vx = 0f
                soundManager?.playUltimate()
                val count = if (phase2) 3 else 2
                for (i in 0 until count) {
                    val targetX = (targetHero.x + (i - 1) * 145f).coerceIn(80f, arenaWidth - 80f)
                    hazards += HazardWarning(
                        x = targetX,
                        timer = 0.85f,
                        maxTimer = 0.85f,
                        radius = 74f,
                        damage = e.attack * 1.6f
                    )
                }
                floatingTexts += FloatingText(e.x, e.y - 140f, "METEOR SEAL!", Color(0xFFFF0054), 1.05f)
            }
            else -> {
                e.actionState = FighterActionState.ATTACK_3
                e.stateTimer = 0f
                e.stateDuration = 0.52f
                e.attackHitDelivered = false
                e.superArmor = true
                e.vx = dir * 700f
                soundManager?.playSlash()
                slashArcs += SlashArc(e.x + dir * 65f, e.y - 70f, e.facingRight, 95f, Color(0xFFFF0054), 0.28f, 0.28f)
            }
        }
    }

    private fun tickFighterTimers(f: FighterState, dt: Float) {
        f.animTime += dt
        f.invulnTimer = (f.invulnTimer - dt).coerceAtLeast(0f)
        f.hitFlashTimer = (f.hitFlashTimer - dt).coerceAtLeast(0f)
        f.comboResetTimer = (f.comboResetTimer - dt).coerceAtLeast(0f)
        f.dodgeCooldown = (f.dodgeCooldown - dt).coerceAtLeast(0f)
        f.specialCooldown = (f.specialCooldown - dt).coerceAtLeast(0f)
        f.secondaryCooldown = (f.secondaryCooldown - dt).coerceAtLeast(0f)
        f.ultimateCooldown = (f.ultimateCooldown - dt).coerceAtLeast(0f)
        f.sharinganTimer = (f.sharinganTimer - dt).coerceAtLeast(0f)
        f.stunTimer = (f.stunTimer - dt).coerceAtLeast(0f)

        val timedStates = setOf(
            FighterActionState.ATTACK_1,
            FighterActionState.ATTACK_2,
            FighterActionState.ATTACK_3,
            FighterActionState.SPECIAL,
            FighterActionState.TECHNIQUE,
            FighterActionState.ULTIMATE,
            FighterActionState.DODGE,
            FighterActionState.HITSTUN,
            FighterActionState.TRANSFORM
        )
        if (f.actionState in timedStates) {
            f.stateTimer += dt
            if (f.stateTimer >= f.stateDuration && f.stunTimer <= 0f) {
                f.actionState = if (f.isGrounded) FighterActionState.IDLE else FighterActionState.JUMP
                f.stateTimer = 0f
                if (!f.isBoss || f.bossPhase == 1) f.superArmor = false
            }
        }
    }

    private fun applyPhysics(f: FighterState, dt: Float) {
        f.x = (f.x + f.vx * dt).coerceIn(55f, arenaWidth - 55f)
        f.y += f.vy * dt
        if (f.y < floorY) {
            f.vy += gravity * dt
        }
        if (f.y >= floorY) {
            f.y = floorY
            f.vy = 0f
        }
        if (f.actionState == FighterActionState.HITSTUN || f.actionState == FighterActionState.KO) {
            f.vx *= 0.92f
        }
    }

    private fun resolveMeleeHits() {
        resolveHeroMeleeAgainstEnemies(player, stats)
        ally?.let { if (it.hp > 0f) resolveHeroMeleeAgainstEnemies(it, p2Stats ?: stats) }
        squadAllies.forEachIndexed { idx, sa ->
            if (sa.hp > 0f) {
                val spec = squadCompanions.getOrNull(idx)
                resolveHeroMeleeAgainstEnemies(sa, spec?.stats ?: stats)
            }
        }

        if (isPvpMode) {
            resolveHeroMeleeSingle(enemy, p2Stats ?: stats, player)
        } else {
            val heroes = allAliveHeroes()
            enemies.forEach { e ->
                if (e.hp <= 0f) return@forEach
                val eAttacking = e.actionState in setOf(
                    FighterActionState.ATTACK_1,
                    FighterActionState.ATTACK_2,
                    FighterActionState.ATTACK_3
                )
                if (eAttacking && !e.attackHitDelivered && e.stateTimer >= e.stateDuration * 0.35f) {
                    val reach = if (e.actionState == FighterActionState.ATTACK_3) 145f else 118f
                    val dir = if (e.facingRight) 1f else -1f
                    val targetHero = heroes.firstOrNull { hero ->
                        val dx = (hero.x - e.x) * dir
                        val dy = abs(hero.y - e.y)
                        dx in -30f..reach && dy < 105f
                    }
                    if (targetHero != null) {
                        e.attackHitDelivered = true
                        dealDamage(
                            attacker = e,
                            defender = targetHero,
                            rawDamage = e.attack * (if (e.actionState == FighterActionState.ATTACK_3) 1.45f else 1.0f),
                            knockbackX = dir * 240f,
                            knockbackY = if (e.actionState == FighterActionState.ATTACK_3) -160f else 0f,
                            heavy = e.actionState == FighterActionState.ATTACK_3
                        )
                    }
                }
            }
        }
    }

    private fun resolveHeroMeleeAgainstEnemies(attacker: FighterState, aStats: ComputedPlayerStats) {
        if (attacker.hp <= 0f) return
        val attacking = attacker.actionState in setOf(
            FighterActionState.ATTACK_1,
            FighterActionState.ATTACK_2,
            FighterActionState.ATTACK_3,
            FighterActionState.ULTIMATE
        )
        if (!attacking || attacker.attackHitDelivered || attacker.stateTimer < attacker.stateDuration * 0.25f) return

        val reach = if (attacker.actionState == FighterActionState.ULTIMATE) 220f else 128f
        val dir = if (attacker.facingRight) 1f else -1f
        val hitTargets = enemies.filter { defender ->
            if (defender.hp <= 0f) return@filter false
            val dx = (defender.x - attacker.x) * dir
            val dy = abs(defender.y - attacker.y)
            dx in -35f..reach && dy < 115f
        }
        if (hitTargets.isEmpty()) return

        attacker.attackHitDelivered = true
        val comboBoost = if (aStats.hasComboBoost) aStats.comboDamageMultiplier else 1f
        val transformBoost = if (attacker.isTransformed) 1.35f else 1f
        val baseMult = when (attacker.actionState) {
            FighterActionState.ATTACK_1 -> 1.0f * comboBoost
            FighterActionState.ATTACK_2 -> 1.15f * comboBoost
            FighterActionState.ATTACK_3 -> 1.45f * comboBoost
            FighterActionState.ULTIMATE -> (if (aStats.hasCelestialOverload) 4.1f else 3.1f) * aStats.ultimateDamageMultiplier
            else -> 1.0f
        }
        val heavyStrike = attacker.actionState == FighterActionState.ATTACK_3 || attacker.actionState == FighterActionState.ULTIMATE
        // Heavy & Ultimate cleave all enemies inside arc; normal 1-2 strikes cleave up to 2 close targets
        val affected = if (heavyStrike) hitTargets else hitTargets.take(2)
        affected.forEach { defender ->
            dealDamage(
                attacker = attacker,
                defender = defender,
                rawDamage = attacker.attack * baseMult * transformBoost,
                knockbackX = dir * (if (heavyStrike) 420f else 185f),
                knockbackY = if (heavyStrike) -240f else 0f,
                heavy = heavyStrike
            )
        }
    }

    private fun resolveHeroMeleeSingle(attacker: FighterState, aStats: ComputedPlayerStats, defender: FighterState) {
        if (attacker.hp <= 0f || defender.hp <= 0f) return
        val attacking = attacker.actionState in setOf(
            FighterActionState.ATTACK_1,
            FighterActionState.ATTACK_2,
            FighterActionState.ATTACK_3,
            FighterActionState.ULTIMATE
        )
        if (!attacking || attacker.attackHitDelivered || attacker.stateTimer < attacker.stateDuration * 0.25f) return

        val reach = if (attacker.actionState == FighterActionState.ULTIMATE) 220f else 128f
        val dir = if (attacker.facingRight) 1f else -1f
        val dx = (defender.x - attacker.x) * dir
        val dy = abs(defender.y - attacker.y)

        if (dx in -35f..reach && dy < 115f) {
            attacker.attackHitDelivered = true
            val comboBoost = if (aStats.hasComboBoost) aStats.comboDamageMultiplier else 1f
            val transformBoost = if (attacker.isTransformed) 1.35f else 1f
            val baseMult = when (attacker.actionState) {
                FighterActionState.ATTACK_1 -> 1.0f * comboBoost
                FighterActionState.ATTACK_2 -> 1.15f * comboBoost
                FighterActionState.ATTACK_3 -> 1.45f * comboBoost
                FighterActionState.ULTIMATE -> (if (aStats.hasCelestialOverload) 4.1f else 3.1f) * aStats.ultimateDamageMultiplier
                else -> 1.0f
            }
            dealDamage(
                attacker = attacker,
                defender = defender,
                rawDamage = attacker.attack * baseMult * transformBoost,
                knockbackX = dir * (if (attacker.actionState == FighterActionState.ATTACK_3 || attacker.actionState == FighterActionState.ULTIMATE) 420f else 185f),
                knockbackY = if (attacker.actionState == FighterActionState.ATTACK_3 || attacker.actionState == FighterActionState.ULTIMATE) -240f else 0f,
                heavy = attacker.actionState == FighterActionState.ATTACK_3 || attacker.actionState == FighterActionState.ULTIMATE
            )
        }
    }

    private fun updateClones(dt: Float) {
        val iter = clones.iterator()
        while (iter.hasNext()) {
            val c = iter.next()
            c.x += c.vx * dt
            c.life -= dt
            val isHeroClone = c.ownerSlot == 1 || c.ownerSlot >= 10 || (isCoopBossMode && c.ownerSlot == 2)
            val targets = if (isHeroClone) enemies.filter { it.hp > 0f } else listOf(player)
            val owner = if (isHeroClone) findHeroBySlot(c.ownerSlot) else enemy

            val struck = targets.firstOrNull { target ->
                abs(c.x - target.x) < 62f && abs(c.y - target.y) < 85f
            }
            if (!c.hitDelivered && struck != null) {
                c.hitDelivered = true
                val dir = if (c.vx >= 0f) 1f else -1f
                dealDamage(owner, struck, c.damage, dir * 195f, -120f, heavy = false)
                spawnBurst(c.x, c.y - 55f, Color(0xFFE5E5E5), 10)
                iter.remove()
                continue
            }
            if (c.life <= 0f || c.x < 40f || c.x > arenaWidth - 40f) {
                spawnBurst(c.x, c.y - 55f, Color(0xFFD0D0D0), 6)
                iter.remove()
            }
        }
    }

    private fun updateBurnZones(dt: Float) {
        val iter = burnZones.iterator()
        while (iter.hasNext()) {
            val bz = iter.next()
            bz.life -= dt
            bz.tickTimer -= dt
            if (Random.nextFloat() < 0.45f) {
                particles += Particle(
                    x = bz.x + (Random.nextFloat() - 0.5f) * bz.radius * 1.4f,
                    y = -Random.nextFloat() * 24f,
                    vx = (Random.nextFloat() - 0.5f) * 25f,
                    vy = -65f - Random.nextFloat() * 45f,
                    life = 0.35f,
                    maxLife = 0.35f,
                    size = 5f,
                    color = if (Random.nextBoolean()) Color.Black else Color(0xFFE63946)
                )
            }
            if (bz.tickTimer <= 0f) {
                bz.tickTimer = 0.52f
                val isHeroZone = bz.ownerSlot == 1 || bz.ownerSlot >= 10 || (isCoopBossMode && bz.ownerSlot == 2)
                val targets = if (isHeroZone) enemies.filter { it.hp > 0f } else listOf(player)
                val owner = if (isHeroZone) findHeroBySlot(bz.ownerSlot) else enemy
                targets.forEach { target ->
                    if (target.hp > 0f && abs(target.x - bz.x) <= bz.radius && target.y > -100f) {
                        dealDamage(owner, target, bz.tickDamage, 0f, 0f, heavy = false)
                    }
                }
            }
            if (bz.life <= 0f) iter.remove()
        }
    }

    private fun updateProjectiles(dt: Float) {
        val iter = projectiles.iterator()
        while (iter.hasNext()) {
            val p = iter.next()
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.life -= dt

            if (Random.nextFloat() < 0.65f) {
                particles += Particle(
                    x = p.x,
                    y = p.y,
                    vx = -p.vx * 0.12f + (Random.nextFloat() - 0.5f) * 50f,
                    vy = (Random.nextFloat() - 0.5f) * 50f,
                    life = 0.22f,
                    maxLife = 0.22f,
                    size = p.radius * 0.35f,
                    color = p.color
                )
            }

            val targets: List<FighterState> = when {
                p.fromPlayer -> enemies.filter { it.hp > 0f }
                isPvpMode -> listOf(player)
                else -> allAliveHeroes()
            }
            val attacker = if (p.fromPlayer) findHeroBySlot(p.ownerSlot) else findEnemyBySlot(p.ownerSlot)

            var removed = false
            for (target in targets) {
                val targetKey = System.identityHashCode(target)
                val canHit = if (p.piercing) targetKey !in p.hitTargetIds else !p.hitDelivered
                if (canHit && abs(p.x - target.x) < p.radius + 34f && abs(p.y - (target.y - 60f)) < p.radius + 54f) {
                    val dir = sign(p.vx).takeIf { it != 0f } ?: 1f
                    dealDamage(attacker, target, p.damage, dir * 210f, 0f, heavy = p.radius >= 22f)
                    if (p.isGenjutsuWave && target.hp > 0f) {
                        target.stunTimer = if (target.isBoss) 0.65f else 1.35f
                        floatingTexts += FloatingText(target.x, target.y - 135f, "GENJUTSU STUN!", Color(0xFFE63946), 0.9f, true)
                    }
                    p.hitTargetIds.add(targetKey)
                    p.hitDelivered = true
                    if (!p.piercing) {
                        iter.remove()
                        removed = true
                        break
                    }
                }
            }
            if (removed) continue

            if (p.life <= 0f || p.x < -50f || p.x > arenaWidth + 50f) {
                iter.remove()
            }
        }
    }

    private fun updateHazards(dt: Float) {
        val iter = hazards.iterator()
        while (iter.hasNext()) {
            val h = iter.next()
            h.timer -= dt
            if (h.timer <= 0f) {
                screenShake = 14f
                soundManager?.playHit()
                explosionRings += ExplosionRing(h.x, -30f, h.radius * 1.45f, Color(0xFFFF4D00), 0.4f, 0.4f)
                lightningArcs += LightningArc(h.x, -320f, h.x, -10f, Color(0xFFFF0054), 0.24f, 0.24f, Random.nextInt())
                spawnBurst(h.x, -45f, Color(0xFFFF0054), 22)
                allAliveHeroes().forEach { hero ->
                    if (hero.hp > 0f && abs(hero.x - h.x) <= h.radius && hero.y > -120f) {
                        val dir = if (hero.x >= h.x) 1f else -1f
                        dealDamage(enemy, hero, h.damage, dir * 280f, -260f, heavy = true)
                    }
                }
                iter.remove()
            }
        }
    }

    internal fun dealDamage(
        attacker: FighterState,
        defender: FighterState,
        rawDamage: Float,
        knockbackX: Float,
        knockbackY: Float,
        heavy: Boolean
    ) {
        if (defender.actionState == FighterActionState.KO) return
        if (defender.invulnTimer > 0f) {
            floatingTexts += FloatingText(defender.x, defender.y - 115f, "DODGED!", Color(0xFF4CC9F0), 0.7f)
            return
        }
        if (defender.sharinganTimer > 0f && Random.nextFloat() < 0.45f) {
            defender.sharinganTimer = (defender.sharinganTimer - 0.8f).coerceAtLeast(0f)
            defender.invulnTimer = 0.2f
            afterImages += AfterImage(defender.x, defender.y, defender.facingRight, 0.25f, Color(0xFFE63946), FighterActionState.DODGE, defender.characterId)
            floatingTexts += FloatingText(defender.x, defender.y - 125f, "SHARINGAN EVADE!", Color(0xFFE63946), 0.85f, true)
            return
        }

        val isBlocked = defender.actionState == FighterActionState.BLOCK
        val critBonus = if (attacker.sharinganTimer > 0f) 0.2f else 0f
        val isCrit = !isBlocked && Random.nextFloat() < (attacker.critChance + critBonus)
        var dmg = (rawDamage - defender.defense * 0.45f).coerceAtLeast(4f)
        val critMult = when {
            attacker.playerSlot == 1 -> stats.critDamageMultiplier
            attacker.playerSlot >= 10 -> squadCompanions.getOrNull(attacker.playerSlot - 10)?.stats?.critDamageMultiplier ?: 1.55f
            else -> 1.55f
        }
        if (isCrit) dmg *= critMult
        if (isBlocked) {
            dmg *= 0.25f
            defender.chakra = (defender.chakra + 8f).coerceAtMost(defender.maxChakra)
            soundManager?.playBlock()
            floatingTexts += FloatingText(defender.x, defender.y - 115f, "BLOCK -${dmg.toInt()}", Color(0xFF90E0EF), 0.75f)
            spawnBurst(defender.x, defender.y - 60f, Color(0xFF4CC9F0), 8)
            defender.vx = knockbackX * 0.35f
        } else {
            soundManager?.playHit()
            if (attacker.playerSlot == 1) {
                currentCombo++
                comboDecayTimer = 2.4f
                if (currentCombo > maxComboAchieved) maxComboAchieved = currentCombo
                attacker.chakra = (attacker.chakra + 6f).coerceAtMost(attacker.maxChakra)
            } else if (attacker.isPlayer) {
                attacker.chakra = (attacker.chakra + 6f).coerceAtMost(attacker.maxChakra)
            }
            if (heavy) {
                hitStopTimer = 0.045f
                screenShake = (screenShake + 9f).coerceAtMost(20f)
                soundManager?.vibrateImpact(heavy = true)
                explosionRings += ExplosionRing(defender.x, defender.y - 60f, 92f, defender.accentColor, 0.26f, 0.26f)
                lightningArcs += LightningArc(
                    startX = attacker.x,
                    startY = attacker.y - 64f,
                    endX = defender.x,
                    endY = defender.y - 64f,
                    color = if (attacker.isTransformed) Color(0xFF9D4EDD) else Color(0xFFFFD166),
                    life = 0.16f,
                    maxLife = 0.16f,
                    seed = Random.nextInt()
                )
            } else {
                soundManager?.vibrateImpact(heavy = false)
                explosionRings += ExplosionRing(defender.x, defender.y - 60f, 52f, Color.White, 0.16f, 0.16f)
            }

            if (!defender.superArmor && knockbackX != 0f) {
                defender.actionState = FighterActionState.HITSTUN
                defender.stateTimer = 0f
                defender.stateDuration = if (heavy) 0.32f else 0.2f
                defender.vx = knockbackX
                if (knockbackY != 0f) defender.vy = knockbackY
            }

            val label = if (isCrit) "CRIT! -${dmg.toInt()}" else "-${dmg.toInt()}"
            val color = if (isCrit) Color(0xFFFFD166) else Color(0xFFFF4D6D)
            floatingTexts += FloatingText(
                x = defender.x + (Random.nextFloat() - 0.5f) * 24f,
                y = defender.y - 110f,
                text = label,
                color = color,
                life = 0.85f,
                isLarge = isCrit || heavy
            )
            spawnBurst(defender.x, defender.y - 60f, defender.accentColor, if (heavy) 16 else 9)
        }

        defender.hp = (defender.hp - dmg).coerceAtLeast(0f)
        defender.hitFlashTimer = 0.12f
    }

    internal fun spawnBurst(x: Float, y: Float, color: Color, count: Int) {
        repeat(count) {
            particles += Particle(
                x = x,
                y = y,
                vx = (Random.nextFloat() - 0.5f) * 460f,
                vy = (Random.nextFloat() - 0.65f) * 420f,
                life = 0.35f + Random.nextFloat() * 0.25f,
                maxLife = 0.6f,
                size = 4f + Random.nextFloat() * 6f,
                color = color
            )
        }
    }

    private fun spawnAuraParticle(f: FighterState, color: Color) {
        particles += Particle(
            x = f.x + (Random.nextFloat() - 0.5f) * 52f,
            y = f.y - Random.nextFloat() * 100f,
            vx = (Random.nextFloat() - 0.5f) * 35f,
            vy = -80f - Random.nextFloat() * 90f,
            life = 0.4f,
            maxLife = 0.4f,
            size = 4f + Random.nextFloat() * 5f,
            color = color
        )
    }

    private fun updateVfx(dt: Float) {
        val pIter = particles.iterator()
        while (pIter.hasNext()) {
            val p = pIter.next()
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.life -= dt
            if (p.life <= 0f) pIter.remove()
        }

        val aIter = afterImages.iterator()
        while (aIter.hasNext()) {
            val a = aIter.next()
            a.life -= dt
            if (a.life <= 0f) aIter.remove()
        }

        val sIter = slashArcs.iterator()
        while (sIter.hasNext()) {
            val s = sIter.next()
            s.life -= dt
            if (s.life <= 0f) sIter.remove()
        }

        val tIter = floatingTexts.iterator()
        while (tIter.hasNext()) {
            val t = tIter.next()
            t.y -= 48f * dt
            t.life -= dt
            if (t.life <= 0f) tIter.remove()
        }

        val eIter = explosionRings.iterator()
        while (eIter.hasNext()) {
            val e = eIter.next()
            e.life -= dt
            if (e.life <= 0f) eIter.remove()
        }

        val lIter = lightningArcs.iterator()
        while (lIter.hasNext()) {
            val l = lIter.next()
            l.life -= dt
            if (l.life <= 0f) lIter.remove()
        }
    }
}
