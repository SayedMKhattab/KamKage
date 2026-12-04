package com.example.engine

import androidx.compose.ui.graphics.Color
import com.example.audio.SoundManager
import com.example.data.CharacterCatalog
import com.example.data.CharacterTemplate
import com.example.data.ComputedPlayerStats
import com.example.data.EnemyBehaviorType
import com.example.data.GameDifficulty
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
    val isCoopBossMode: Boolean = false
) {
    val arenaWidth = 1700f
    private val floorY = 0f
    private val gravity = 1950f

    private val abilityExecutor = CharacterAbilityExecutor(this, soundManager)

    val player = createHeroFighter(
        slot = 1,
        character = playerCharacter,
        computedStats = stats,
        startX = if (isCoopBossMode) 320f else 380f,
        facingRight = true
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

    private val eCfg = stage.enemy
    val enemy: FighterState = if (isPvpMode && p2Character != null) {
        createHeroFighter(
            slot = 2,
            character = p2Character,
            computedStats = p2Stats ?: stats,
            startX = 1220f,
            facingRight = false
        ).copy(isPlayer = false)
    } else {
        val hpScale = if (isCoopBossMode) 1.65f else 1.0f
        FighterState(
            isPlayer = false,
            name = eCfg.name,
            characterId = eCfg.id,
            playerSlot = 0,
            x = 1220f,
            y = 0f,
            facingRight = false,
            hp = eCfg.maxHp * difficulty.enemyMultiplier * hpScale,
            maxHp = eCfg.maxHp * difficulty.enemyMultiplier * hpScale,
            chakra = 100f,
            maxChakra = 100f,
            attack = eCfg.attackPower * difficulty.enemyMultiplier,
            defense = eCfg.defense.toFloat(),
            moveSpeed = eCfg.moveSpeed,
            critChance = 0.08f,
            bodyColor = eCfg.bodyColor,
            accentColor = eCfg.accentColor,
            behaviorType = eCfg.behaviorType,
            isBoss = eCfg.isBoss
        )
    }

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

    private var aiDecisionTimer: Float = 0.25f
    private var aiDesiredMove: Float = 0f
    private var aiAttackCooldown: Float = 0.6f
    private var aiSpecialCooldown: Float = 2.4f
    private var aiBlockTimer: Float = 0f

    val specialChakraCost: Float = (playerCharacter.abilities.specialChakraCost - if (stats.hasFlameSeal) 5f else 0f).coerceAtLeast(10f)
    val secondaryChakraCost: Float = playerCharacter.abilities.techniqueChakraCost
    val ultimateChakraCost: Float = playerCharacter.abilities.ultimateChakraCost
    val transformChakraCost: Float = 45f

    private fun createHeroFighter(
        slot: Int,
        character: CharacterTemplate,
        computedStats: ComputedPlayerStats,
        startX: Float,
        facingRight: Boolean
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
            accentColor = character.chakraColor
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
            applyPhysics(enemy, dt)
            return
        }

        if (comboDecayTimer > 0f) {
            comboDecayTimer -= dt
            if (comboDecayTimer <= 0f) currentCombo = 0
        }

        regenHero(player, stats, dt)
        ally?.let { regenHero(it, p2Stats ?: stats, dt) }
        if (isPvpMode) {
            regenHero(enemy, p2Stats ?: stats, dt)
        } else {
            enemy.chakra = (enemy.chakra + 8f * dt).coerceAtMost(enemy.maxChakra)
            if (enemy.bossPhase == 2 && Random.nextFloat() < 0.4f) {
                spawnAuraParticle(enemy, Color(0xFFFF0054))
            }
        }

        // Update Player 1
        if (player.hp > 0f) {
            updateHeroFighter(player, playerCharacter, stats, dt, input, target = enemy)
        } else {
            tickFighterTimers(player, dt)
        }

        // Update P2 (either Co-op Ally OR PvP Opponent OR PvE AI)
        if (isCoopBossMode && ally != null) {
            if (ally.hp > 0f) {
                updateHeroFighter(ally, p2Character ?: playerCharacter, p2Stats ?: stats, dt, p2Input, target = enemy)
            } else {
                tickFighterTimers(ally, dt)
            }
            updateEnemyAi(dt)
        } else if (isPvpMode) {
            if (enemy.hp > 0f) {
                updateHeroFighter(enemy, p2Character ?: playerCharacter, p2Stats ?: stats, dt, p2Input, target = player)
            } else {
                tickFighterTimers(enemy, dt)
            }
        } else {
            updateEnemyAi(dt)
        }

        applyPhysics(player, dt)
        ally?.let { applyPhysics(it, dt) }
        applyPhysics(enemy, dt)

        resolveMeleeHits()
        updateClones(dt)
        updateBurnZones(dt)
        updateProjectiles(dt)
        updateHazards(dt)

        val camTarget = when {
            isCoopBossMode && ally != null && player.hp > 0f && ally.hp > 0f ->
                (player.x * 0.35f + ally.x * 0.35f + enemy.x * 0.30f)
            isCoopBossMode && ally != null && player.hp <= 0f && ally.hp > 0f ->
                (ally.x * 0.65f + enemy.x * 0.35f)
            else -> (player.x * 0.62f + enemy.x * 0.38f)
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
    }

    private fun checkBattleEnd() {
        if (battleFinished) return
        if (enemy.hp <= 0f) {
            enemy.hp = 0f
            enemy.actionState = FighterActionState.KO
            enemy.vx = if (player.x < enemy.x) 260f else -260f
            enemy.vy = -320f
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
            battleFinished = true
            playerWon = true
            screenShake = 18f
            soundManager?.playVictory()
            soundManager?.vibrateImpact(heavy = true)
            explosionRings += ExplosionRing(enemy.x, enemy.y - 60f, 145f, enemy.accentColor, 0.45f, 0.45f)
            spawnBurst(enemy.x, enemy.y - 60f, enemy.accentColor, 26)
            return
        }

        val allHeroesDown = player.hp <= 0f && (ally == null || ally.hp <= 0f)
        if (allHeroesDown) {
            player.hp = 0f
            player.actionState = FighterActionState.KO
            player.vx = if (enemy.x < player.x) 240f else -240f
            player.vy = -300f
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
        } else {
            if (player.hp <= 0f && player.actionState != FighterActionState.KO) {
                player.hp = 0f
                player.actionState = FighterActionState.KO
                player.vx = 0f
            }
            ally?.let {
                if (it.hp <= 0f && it.actionState != FighterActionState.KO) {
                    it.hp = 0f
                    it.actionState = FighterActionState.KO
                    it.vx = 0f
                }
            }
        }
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
            f.transformTimer = 15f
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

    private fun nearestAliveHeroTo(xPos: Float): FighterState {
        val a = ally
        return if (a != null && a.hp > 0f && (player.hp <= 0f || abs(a.x - xPos) < abs(player.x - xPos))) a else player
    }

    private fun updateEnemyAi(dt: Float) {
        tickFighterTimers(enemy, dt)

        if (enemy.stunTimer > 0f) {
            enemy.vx *= 0.75f
            enemy.actionState = FighterActionState.HITSTUN
            return
        }

        if (enemy.isBoss && enemy.bossPhase == 1 && enemy.hp <= enemy.maxHp * 0.5f) {
            enemy.bossPhase = 2
            enemy.superArmor = true
            enemy.actionState = FighterActionState.TRANSFORM
            enemy.stateTimer = 0f
            enemy.stateDuration = 0.55f
            enemy.invulnTimer = 0.7f
            enemy.vx = 0f
            screenShake = 18f
            soundManager?.playUltimate()
            spawnBurst(enemy.x, enemy.y - 70f, Color(0xFFFF0054), 30)
            floatingTexts += FloatingText(enemy.x, enemy.y - 150f, "PHASE 2: PHANTOM SUSANOO!", Color(0xFFFF0054), 1.35f, true)
            return
        }

        val locked = enemy.actionState in setOf(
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

        aiAttackCooldown = (aiAttackCooldown - dt).coerceAtLeast(0f)
        aiSpecialCooldown = (aiSpecialCooldown - dt).coerceAtLeast(0f)
        aiBlockTimer = (aiBlockTimer - dt).coerceAtLeast(0f)
        aiDecisionTimer -= dt

        val targetHero = nearestAliveHeroTo(enemy.x)
        val dx = targetHero.x - enemy.x
        val dist = abs(dx)
        val dirToPlayer = if (dx >= 0f) 1f else -1f
        enemy.facingRight = dirToPlayer > 0f

        if (aiBlockTimer > 0f && enemy.isGrounded) {
            enemy.actionState = FighterActionState.BLOCK
            enemy.vx *= 0.6f
            return
        }

        val playerAttacking = targetHero.actionState in setOf(FighterActionState.ATTACK_1, FighterActionState.ATTACK_2)
        if (playerAttacking && dist < 135f && enemy.isGrounded && aiDecisionTimer <= 0f) {
            val blockChance = when (enemy.behaviorType) {
                EnemyBehaviorType.ANBU_RUSHER -> 0.18f
                EnemyBehaviorType.ELITE_BLADE -> 0.36f
                EnemyBehaviorType.AKATSUKI_CASTER -> 0.25f
                EnemyBehaviorType.BOSS_KAGE -> 0.32f
            }
            if (Random.nextFloat() < blockChance) {
                aiBlockTimer = 0.45f
                aiDecisionTimer = 0.45f
                return
            }
        }

        if (aiDecisionTimer <= 0f) {
            aiDecisionTimer = when (enemy.behaviorType) {
                EnemyBehaviorType.ANBU_RUSHER -> 0.28f
                EnemyBehaviorType.ELITE_BLADE -> 0.24f
                EnemyBehaviorType.AKATSUKI_CASTER -> 0.32f
                EnemyBehaviorType.BOSS_KAGE -> if (enemy.bossPhase == 2) 0.18f else 0.25f
            }

            when (enemy.behaviorType) {
                EnemyBehaviorType.ANBU_RUSHER -> {
                    aiDesiredMove = if (dist > 90f) dirToPlayer else 0f
                    if (dist > 280f && aiSpecialCooldown <= 0f) {
                        triggerEnemySpecial(dirToPlayer)
                        return
                    }
                }
                EnemyBehaviorType.ELITE_BLADE -> {
                    if (dist in 180f..340f && aiSpecialCooldown <= 0f) {
                        enemy.actionState = FighterActionState.ATTACK_3
                        enemy.stateTimer = 0f
                        enemy.stateDuration = 0.42f
                        enemy.attackHitDelivered = false
                        enemy.vx = dirToPlayer * 620f
                        aiSpecialCooldown = 2.5f
                        soundManager?.playSlash()
                        slashArcs += SlashArc(enemy.x + dirToPlayer * 50f, enemy.y - 60f, enemy.facingRight, 70f, enemy.accentColor, 0.2f, 0.2f)
                        return
                    }
                    aiDesiredMove = if (dist > 95f) dirToPlayer else -dirToPlayer * 0.4f
                }
                EnemyBehaviorType.AKATSUKI_CASTER -> {
                    if (dist < 110f && aiSpecialCooldown <= 0f) {
                        afterImages += AfterImage(enemy.x, enemy.y, enemy.facingRight, 0.3f, enemy.accentColor)
                        enemy.x = (targetHero.x - dirToPlayer * 220f).coerceIn(90f, arenaWidth - 90f)
                        afterImages += AfterImage(enemy.x, enemy.y, enemy.facingRight, 0.3f, enemy.accentColor)
                        aiSpecialCooldown = 2.4f
                        soundManager?.playDodge()
                        return
                    }
                    if (dist > 170f && aiSpecialCooldown <= 0f) {
                        triggerEnemySpecial(dirToPlayer)
                        return
                    }
                    aiDesiredMove = when {
                        dist < 160f -> -dirToPlayer * 0.85f
                        dist > 340f -> dirToPlayer * 0.9f
                        else -> 0f
                    }
                }
                EnemyBehaviorType.BOSS_KAGE -> {
                    if (aiSpecialCooldown <= 0f) {
                        triggerBossPattern(dirToPlayer, dist, targetHero)
                        return
                    }
                    aiDesiredMove = if (dist > 110f) dirToPlayer else 0f
                }
            }
        }

        if (dist <= 112f && aiAttackCooldown <= 0f && enemy.isGrounded) {
            val step = Random.nextInt(1, 3)
            enemy.actionState = if (step == 1) FighterActionState.ATTACK_1 else FighterActionState.ATTACK_2
            enemy.stateTimer = 0f
            enemy.stateDuration = 0.38f
            enemy.attackHitDelivered = false
            enemy.vx = dirToPlayer * 140f
            aiAttackCooldown = if (enemy.bossPhase == 2) 0.55f else 0.85f
            soundManager?.playSlash()
            slashArcs += SlashArc(enemy.x + dirToPlayer * 48f, enemy.y - 60f, enemy.facingRight, 62f, enemy.accentColor, 0.18f, 0.18f)
            return
        }

        if (abs(aiDesiredMove) > 0.1f) {
            val spd = enemy.moveSpeed * (if (enemy.bossPhase == 2) 1.2f else 1f)
            enemy.vx = aiDesiredMove * spd
            if (enemy.isGrounded) enemy.actionState = FighterActionState.RUN
        } else {
            enemy.vx *= 0.72f
            if (enemy.isGrounded) enemy.actionState = FighterActionState.IDLE
        }
    }

    private fun triggerEnemySpecial(dir: Float) {
        enemy.actionState = FighterActionState.SPECIAL
        enemy.stateTimer = 0f
        enemy.stateDuration = 0.45f
        enemy.vx = 0f
        aiSpecialCooldown = if (enemy.behaviorType == EnemyBehaviorType.AKATSUKI_CASTER) 1.9f else 2.8f
        soundManager?.playSpecial()

        when (enemy.behaviorType) {
            EnemyBehaviorType.ANBU_RUSHER -> {
                projectiles += Projectile(
                    ownerSlot = 0,
                    fromPlayer = false,
                    x = enemy.x + dir * 35f,
                    y = enemy.y - 65f,
                    vx = dir * 560f,
                    vy = 0f,
                    radius = 14f,
                    damage = enemy.attack * 1.15f,
                    color = Color(0xFFBDBDBD),
                    coreColor = Color.White,
                    life = 1.6f
                )
            }
            EnemyBehaviorType.AKATSUKI_CASTER -> {
                for (offsetY in listOf(-12f, 18f)) {
                    projectiles += Projectile(
                        ownerSlot = 0,
                        fromPlayer = false,
                        x = enemy.x + dir * 40f,
                        y = enemy.y - 64f + offsetY,
                        vx = dir * 510f,
                        vy = offsetY * 1.6f,
                        radius = 22f,
                        damage = enemy.attack * 1.3f,
                        color = Color(0xFFE63946),
                        coreColor = Color(0xFF9D4EDD),
                        life = 2.0f
                    )
                }
            }
            else -> Unit
        }
    }

    private fun triggerBossPattern(dir: Float, dist: Float, targetHero: FighterState) {
        val phase2 = enemy.bossPhase == 2
        aiSpecialCooldown = if (phase2) 1.85f else 2.65f
        val roll = Random.nextFloat()

        when {
            roll < 0.4f -> {
                enemy.actionState = FighterActionState.SPECIAL
                enemy.stateTimer = 0f
                enemy.stateDuration = 0.48f
                enemy.vx = -dir * 120f
                soundManager?.playSpecial()
                for (vy in listOf(-110f, 0f, 110f)) {
                    projectiles += Projectile(
                        ownerSlot = 0,
                        fromPlayer = false,
                        x = enemy.x + dir * 45f,
                        y = enemy.y - 68f,
                        vx = dir * 580f,
                        vy = vy,
                        radius = 20f,
                        damage = enemy.attack * 1.15f,
                        color = Color(0xFFFF0054),
                        coreColor = Color.White,
                        life = 1.8f
                    )
                }
            }
            roll < 0.75f || dist > 260f -> {
                enemy.actionState = FighterActionState.ULTIMATE
                enemy.stateTimer = 0f
                enemy.stateDuration = 0.62f
                enemy.vx = 0f
                soundManager?.playUltimate()
                val count = if (phase2) 3 else 2
                for (i in 0 until count) {
                    val targetX = (targetHero.x + (i - 1) * 145f).coerceIn(80f, arenaWidth - 80f)
                    hazards += HazardWarning(
                        x = targetX,
                        timer = 0.85f,
                        maxTimer = 0.85f,
                        radius = 74f,
                        damage = enemy.attack * 1.6f
                    )
                }
                floatingTexts += FloatingText(enemy.x, enemy.y - 140f, "METEOR SEAL!", Color(0xFFFF0054), 1.05f)
            }
            else -> {
                enemy.actionState = FighterActionState.ATTACK_3
                enemy.stateTimer = 0f
                enemy.stateDuration = 0.52f
                enemy.attackHitDelivered = false
                enemy.superArmor = true
                enemy.vx = dir * 700f
                soundManager?.playSlash()
                slashArcs += SlashArc(enemy.x + dir * 65f, enemy.y - 70f, enemy.facingRight, 95f, Color(0xFFFF0054), 0.28f, 0.28f)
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
        resolveFighterMelee(player, stats, enemy)
        ally?.let { if (it.hp > 0f) resolveFighterMelee(it, p2Stats ?: stats, enemy) }

        if (isPvpMode) {
            resolveFighterMelee(enemy, p2Stats ?: stats, player)
        } else {
            val eAttacking = enemy.actionState in setOf(
                FighterActionState.ATTACK_1,
                FighterActionState.ATTACK_2,
                FighterActionState.ATTACK_3
            )
            if (eAttacking && !enemy.attackHitDelivered && enemy.stateTimer >= enemy.stateDuration * 0.35f) {
                val targetHero = nearestAliveHeroTo(enemy.x)
                val reach = if (enemy.actionState == FighterActionState.ATTACK_3) 145f else 118f
                val dir = if (enemy.facingRight) 1f else -1f
                val dx = (targetHero.x - enemy.x) * dir
                val dy = abs(targetHero.y - enemy.y)
                if (dx in -30f..reach && dy < 105f) {
                    enemy.attackHitDelivered = true
                    dealDamage(
                        attacker = enemy,
                        defender = targetHero,
                        rawDamage = enemy.attack * (if (enemy.actionState == FighterActionState.ATTACK_3) 1.45f else 1.0f),
                        knockbackX = dir * 240f,
                        knockbackY = if (enemy.actionState == FighterActionState.ATTACK_3) -160f else 0f,
                        heavy = enemy.actionState == FighterActionState.ATTACK_3
                    )
                }
            }
        }
    }

    private fun resolveFighterMelee(attacker: FighterState, aStats: ComputedPlayerStats, defender: FighterState) {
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
            val comboBoost = if (aStats.hasComboBoost) 1.22f else 1f
            val transformBoost = if (attacker.isTransformed) 1.35f else 1f
            val baseMult = when (attacker.actionState) {
                FighterActionState.ATTACK_1 -> 1.0f * comboBoost
                FighterActionState.ATTACK_2 -> 1.15f * comboBoost
                FighterActionState.ATTACK_3 -> 1.45f * comboBoost
                FighterActionState.ULTIMATE -> if (aStats.hasCelestialOverload) 4.1f else 3.1f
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
            val target = if (c.ownerSlot == 1) enemy else if (isPvpMode) player else enemy
            val owner = if (c.ownerSlot == 1) player else (ally ?: enemy)
            if (!c.hitDelivered && abs(c.x - target.x) < 62f && abs(c.y - target.y) < 85f) {
                c.hitDelivered = true
                val dir = if (c.vx >= 0f) 1f else -1f
                dealDamage(owner, target, c.damage, dir * 195f, -120f, heavy = false)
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
                val target = if (bz.ownerSlot == 1) enemy else if (isPvpMode) player else enemy
                val owner = if (bz.ownerSlot == 1) player else (ally ?: enemy)
                if (target.hp > 0f && abs(target.x - bz.x) <= bz.radius && target.y > -100f) {
                    dealDamage(owner, target, bz.tickDamage, 0f, 0f, heavy = false)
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
                p.ownerSlot == 1 || p.ownerSlot == 2 -> listOf(if (isPvpMode && p.ownerSlot == 2) player else enemy)
                else -> listOfNotNull(player.takeIf { it.hp > 0f }, ally?.takeIf { it.hp > 0f })
            }
            val attacker = when (p.ownerSlot) {
                1 -> player
                2 -> ally ?: enemy
                else -> enemy
            }

            var removed = false
            for (target in targets) {
                if (!p.hitDelivered && abs(p.x - target.x) < p.radius + 34f && abs(p.y - (target.y - 60f)) < p.radius + 54f) {
                    val dir = sign(p.vx).takeIf { it != 0f } ?: 1f
                    dealDamage(attacker, target, p.damage, dir * 210f, 0f, heavy = p.radius >= 22f)
                    if (p.isGenjutsuWave && target.hp > 0f) {
                        target.stunTimer = if (target.isBoss) 0.65f else 1.35f
                        floatingTexts += FloatingText(target.x, target.y - 135f, "GENJUTSU STUN!", Color(0xFFE63946), 0.9f, true)
                    }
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
                listOfNotNull(player, ally).forEach { hero ->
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
        if (isCrit) dmg *= 1.55f
        if (isBlocked) {
            dmg *= 0.25f
            defender.chakra = (defender.chakra + 8f).coerceAtMost(defender.maxChakra)
            soundManager?.playBlock()
            floatingTexts += FloatingText(defender.x, defender.y - 115f, "BLOCK -${dmg.toInt()}", Color(0xFF90E0EF), 0.75f)
            spawnBurst(defender.x, defender.y - 60f, Color(0xFF4CC9F0), 8)
            defender.vx = knockbackX * 0.35f
        } else {
            soundManager?.playHit()
            if (attacker.isPlayer) {
                currentCombo++
                comboDecayTimer = 2.4f
                if (currentCombo > maxComboAchieved) maxComboAchieved = currentCombo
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
