package com.example.engine

import androidx.compose.ui.graphics.Color
import com.example.audio.SoundManager
import com.example.data.ComputedPlayerStats
import kotlin.random.Random

internal class CharacterAbilityExecutor(
    private val engine: CombatEngine,
    private val soundManager: SoundManager?
) {
    fun executeSpecial(caster: FighterState, stats: ComputedPlayerStats, target: FighterState?) {
        val dir = if (caster.facingRight) 1f else -1f
        val mult = stats.specialDamageMultiplier * (if (caster.isTransformed) 1.35f else 1f)
        val dmg = caster.attack * 1.75f * mult

        when (caster.characterId) {
            "naruto" -> {
                caster.vx = dir * 680f
                caster.invulnTimer = maxOf(caster.invulnTimer, 0.22f)
                engine.projectiles += Projectile(
                    ownerSlot = caster.playerSlot,
                    fromPlayer = caster.isPlayer,
                    x = caster.x + dir * 48f,
                    y = caster.y - 62f,
                    vx = dir * 740f,
                    vy = 0f,
                    radius = if (caster.isTransformed) 34f else 28f,
                    damage = dmg * 1.1f,
                    color = if (caster.isTransformed) Color(0xFFFFB703) else Color(0xFF0096C7),
                    coreColor = Color(0xFF90E0EF),
                    life = 0.72f,
                    piercing = false
                )
                engine.explosionRings += ExplosionRing(caster.x + dir * 42f, caster.y - 62f, 88f, Color(0xFF4CC9F0), 0.26f, 0.26f)
                engine.floatingTexts += FloatingText(caster.x, caster.y - 130f, "RASENGAN!", Color(0xFF4CC9F0), 0.9f, true)
                engine.spawnBurst(caster.x + dir * 45f, caster.y - 62f, Color(0xFF72EFDD), 16)
            }
            "sakura" -> {
                caster.vx = dir * 700f
                caster.invulnTimer = maxOf(caster.invulnTimer, 0.2f)
                engine.projectiles += Projectile(
                    ownerSlot = caster.playerSlot,
                    fromPlayer = caster.isPlayer,
                    x = caster.x + dir * 50f,
                    y = caster.y - 54f,
                    vx = dir * 680f,
                    vy = 0f,
                    radius = 30f,
                    damage = dmg * 1.12f,
                    color = Color(0xFFFF4D8D),
                    coreColor = Color(0xFFFFB3C6),
                    life = 0.55f,
                    piercing = false
                )
                engine.explosionRings += ExplosionRing(caster.x + dir * 50f, caster.y - 40f, 105f, Color(0xFFFF4D8D), 0.28f, 0.28f)
                engine.floatingTexts += FloatingText(caster.x, caster.y - 130f, "CHERRY BLOSSOM IMPACT!", Color(0xFFFFB3C6), 0.9f, true)
            }
            "sasuke" -> {
                caster.vx = dir * 780f
                caster.invulnTimer = maxOf(caster.invulnTimer, 0.25f)
                engine.projectiles += Projectile(
                    ownerSlot = caster.playerSlot,
                    fromPlayer = caster.isPlayer,
                    x = caster.x + dir * 50f,
                    y = caster.y - 62f,
                    vx = dir * 820f,
                    vy = 0f,
                    radius = 25f,
                    damage = dmg * 1.12f,
                    color = Color(0xFF4CC9F0),
                    coreColor = Color.White,
                    life = 0.58f,
                    piercing = true
                )
                repeat(3) {
                    engine.lightningArcs += LightningArc(
                        startX = caster.x,
                        startY = caster.y - 62f,
                        endX = caster.x + dir * (135f + Random.nextFloat() * 70f),
                        endY = caster.y - 62f + (Random.nextFloat() - 0.5f) * 50f,
                        color = Color(0xFF4CC9F0),
                        life = 0.24f,
                        maxLife = 0.24f,
                        seed = Random.nextInt()
                    )
                }
                engine.floatingTexts += FloatingText(caster.x, caster.y - 130f, "CHIDORI!", Color(0xFF4CC9F0), 0.9f, true)
            }
            "rock_lee", "might_guy" -> {
                caster.vx = dir * 820f
                caster.invulnTimer = maxOf(caster.invulnTimer, 0.25f)
                val label = if (caster.characterId == "rock_lee") "LEAF HURRICANE!" else "DYNAMIC ENTRY!"
                engine.projectiles += Projectile(
                    ownerSlot = caster.playerSlot,
                    fromPlayer = caster.isPlayer,
                    x = caster.x + dir * 48f,
                    y = caster.y - 60f,
                    vx = dir * 790f,
                    vy = 0f,
                    radius = 28f,
                    damage = dmg * 1.15f,
                    color = Color(0xFF52B788),
                    coreColor = Color(0xFF80ED99),
                    life = 0.52f,
                    piercing = true
                )
                engine.slashArcs += SlashArc(caster.x + dir * 55f, caster.y - 60f, caster.facingRight, 90f, Color(0xFF80ED99), 0.25f, 0.25f)
                engine.floatingTexts += FloatingText(caster.x, caster.y - 130f, label, Color(0xFF80ED99), 0.9f, true)
            }
            "kakashi" -> {
                caster.vx = dir * 760f
                caster.invulnTimer = maxOf(caster.invulnTimer, 0.24f)
                engine.projectiles += Projectile(
                    ownerSlot = caster.playerSlot,
                    fromPlayer = caster.isPlayer,
                    x = caster.x + dir * 48f,
                    y = caster.y - 64f,
                    vx = dir * 850f,
                    vy = 0f,
                    radius = 24f,
                    damage = dmg * 1.15f,
                    color = Color(0xFF48CAE4),
                    coreColor = Color.White,
                    life = 0.56f,
                    piercing = true
                )
                engine.lightningArcs += LightningArc(
                    startX = caster.x,
                    startY = caster.y - 64f,
                    endX = caster.x + dir * 185f,
                    endY = caster.y - 64f,
                    color = Color(0xFF90E0EF),
                    life = 0.25f,
                    maxLife = 0.25f,
                    seed = Random.nextInt()
                )
                engine.floatingTexts += FloatingText(caster.x, caster.y - 130f, "LIGHTNING BLADE!", Color(0xFF90E0EF), 0.9f, true)
            }
            "gaara" -> {
                engine.projectiles += Projectile(
                    ownerSlot = caster.playerSlot,
                    fromPlayer = caster.isPlayer,
                    x = caster.x + dir * 52f,
                    y = caster.y - 52f,
                    vx = dir * 640f,
                    vy = 0f,
                    radius = 34f,
                    damage = dmg * 1.1f,
                    color = Color(0xFFD4A373),
                    coreColor = Color(0xFFE9C46A),
                    life = 1.25f,
                    piercing = true
                )
                engine.spawnBurst(caster.x + dir * 52f, caster.y - 45f, Color(0xFFE9C46A), 16)
                engine.floatingTexts += FloatingText(caster.x, caster.y - 130f, "SAND TSUNAMI!", Color(0xFFE9C46A), 0.9f, true)
            }
            "deidara" -> {
                for (vy in listOf(-45f, 35f)) {
                    engine.projectiles += Projectile(
                        ownerSlot = caster.playerSlot,
                        fromPlayer = caster.isPlayer,
                        x = caster.x + dir * 42f,
                        y = caster.y - 72f,
                        vx = dir * 690f,
                        vy = vy,
                        radius = 22f,
                        damage = dmg * 0.68f,
                        color = Color(0xFFFFBE0B),
                        coreColor = Color.White,
                        life = 1.4f
                    )
                }
                engine.floatingTexts += FloatingText(caster.x, caster.y - 130f, "C1 CLAY BIRDS!", Color(0xFFFFBE0B), 0.9f, true)
            }
            "sasori" -> {
                for (vy in listOf(-50f, 0f, 50f)) {
                    engine.projectiles += Projectile(
                        ownerSlot = caster.playerSlot,
                        fromPlayer = caster.isPlayer,
                        x = caster.x + dir * 42f,
                        y = caster.y - 62f,
                        vx = dir * 770f,
                        vy = vy,
                        radius = 16f,
                        damage = dmg * 0.48f,
                        color = Color(0xFF9D0208),
                        coreColor = Color(0xFFFF758F),
                        life = 1.35f,
                        piercing = true
                    )
                }
                engine.floatingTexts += FloatingText(caster.x, caster.y - 130f, "IRON SAND DRIZZLE!", Color(0xFFFF758F), 0.9f, true)
            }
            "kisame" -> {
                engine.projectiles += Projectile(
                    ownerSlot = caster.playerSlot,
                    fromPlayer = caster.isPlayer,
                    x = caster.x + dir * 48f,
                    y = caster.y - 60f,
                    vx = dir * 670f,
                    vy = 0f,
                    radius = 32f,
                    damage = dmg * 1.12f,
                    color = Color(0xFF0077B6),
                    coreColor = Color(0xFF90E0EF),
                    life = 1.35f,
                    piercing = false
                )
                engine.floatingTexts += FloatingText(caster.x, caster.y - 130f, "WATER SHARK BOMB!", Color(0xFF00B4D8), 0.9f, true)
            }
            "itachi" -> {
                val zoneX = ((target?.x ?: (caster.x + dir * 210f))).coerceIn(80f, engine.arenaWidth - 80f)
                engine.burnZones += BurnZone(
                    ownerSlot = caster.playerSlot,
                    x = zoneX,
                    y = 0f,
                    radius = 96f,
                    life = 3.8f,
                    maxLife = 3.8f,
                    tickDamage = caster.attack * 0.58f * mult,
                    tickTimer = 0f
                )
                engine.explosionRings += ExplosionRing(zoneX, -28f, 110f, Color(0xFFE63946), 0.35f, 0.35f)
                engine.spawnBurst(zoneX, -35f, Color(0xFFE63946), 18)
                engine.floatingTexts += FloatingText(zoneX, -135f, "AMATERASU!", Color(0xFFE63946), 1.0f, true)
            }
            "jiraiya" -> {
                engine.projectiles += Projectile(
                    ownerSlot = caster.playerSlot,
                    fromPlayer = caster.isPlayer,
                    x = caster.x + dir * 46f,
                    y = caster.y - 64f,
                    vx = dir * 680f,
                    vy = 0f,
                    radius = 32f,
                    damage = dmg * 1.12f,
                    color = Color(0xFFFF5400),
                    coreColor = Color(0xFFFFD166),
                    life = 1.35f
                )
                engine.floatingTexts += FloatingText(caster.x, caster.y - 130f, "TOAD OIL FLAME!", Color(0xFFF4A261), 0.9f, true)
            }
            "pain" -> {
                engine.explosionRings += ExplosionRing(caster.x, caster.y - 60f, 175f, Color(0xFFB5179E), 0.35f, 0.35f)
                engine.projectiles += Projectile(
                    ownerSlot = caster.playerSlot,
                    fromPlayer = caster.isPlayer,
                    x = caster.x + dir * 42f,
                    y = caster.y - 62f,
                    vx = dir * 820f,
                    vy = 0f,
                    radius = 36f,
                    damage = dmg * 1.16f,
                    color = Color(0xFFB5179E),
                    coreColor = Color.White,
                    life = 0.55f,
                    piercing = true
                )
                engine.floatingTexts += FloatingText(caster.x, caster.y - 130f, "ALMIGHTY PUSH!", Color(0xFFB5179E), 1.0f, true)
            }
            "minato" -> {
                val destX = ((target?.x ?: (caster.x + dir * 240f)) - dir * 70f).coerceIn(70f, engine.arenaWidth - 70f)
                engine.afterImages += AfterImage(caster.x, caster.y, caster.facingRight, 0.35f, Color(0xFFFFEA00), FighterActionState.SPECIAL, "minato")
                caster.x = destX
                caster.invulnTimer = maxOf(caster.invulnTimer, 0.28f)
                engine.projectiles += Projectile(
                    ownerSlot = caster.playerSlot,
                    fromPlayer = caster.isPlayer,
                    x = caster.x + dir * 32f,
                    y = caster.y - 62f,
                    vx = dir * 860f,
                    vy = 0f,
                    radius = 26f,
                    damage = dmg * 1.15f,
                    color = Color(0xFFFFB703),
                    coreColor = Color.White,
                    life = 0.45f,
                    piercing = true
                )
                engine.floatingTexts += FloatingText(caster.x, caster.y - 130f, "FLYING RAIJIN!", Color(0xFFFFEA00), 0.95f, true)
            }
            "madara" -> {
                engine.projectiles += Projectile(
                    ownerSlot = caster.playerSlot,
                    fromPlayer = caster.isPlayer,
                    x = caster.x + dir * 50f,
                    y = caster.y - 66f,
                    vx = dir * 690f,
                    vy = 0f,
                    radius = 36f,
                    damage = dmg * 1.2f,
                    color = Color(0xFFFF4D00),
                    coreColor = Color(0xFFFFD166),
                    life = 1.4f,
                    piercing = true
                )
                engine.spawnBurst(caster.x + dir * 48f, caster.y - 66f, Color(0xFFFF4D00), 18)
                engine.floatingTexts += FloatingText(caster.x, caster.y - 130f, "MAJESTIC DESTROYER FLAME!", Color(0xFFFF4D00), 1.0f, true)
            }
            else -> {
                engine.projectiles += Projectile(
                    ownerSlot = caster.playerSlot,
                    fromPlayer = caster.isPlayer,
                    x = caster.x + dir * 45f,
                    y = caster.y - 62f,
                    vx = dir * 690f,
                    vy = 0f,
                    radius = 26f,
                    damage = dmg,
                    color = Color(0xFFE63946),
                    coreColor = Color(0xFFFFD166),
                    life = 1.4f,
                    piercing = false
                )
                engine.spawnBurst(caster.x + dir * 40f, caster.y - 60f, Color(0xFFE63946), 12)
            }
        }

        if (stats.hasTwinDragon && caster.characterId != "itachi") {
            engine.projectiles += Projectile(
                ownerSlot = caster.playerSlot,
                fromPlayer = caster.isPlayer,
                x = caster.x + dir * 30f,
                y = caster.y - 84f,
                vx = dir * 780f,
                vy = 35f,
                radius = 18f,
                damage = dmg * 0.55f,
                color = Color(0xFF9D4EDD),
                coreColor = Color.White,
                life = 1.2f,
                piercing = true
            )
        }
    }

    fun executeTechnique(caster: FighterState, stats: ComputedPlayerStats, target: FighterState?) {
        val dir = if (caster.facingRight) 1f else -1f
        val mult = stats.techDamageMultiplier * (if (stats.hasFlameSeal) 1.08f else 1f) * (if (caster.isTransformed) 1.25f else 1f)

        when (caster.characterId) {
            "naruto" -> {
                repeat(2) { idx ->
                    val offset = (idx + 1) * 44f * dir
                    engine.clones += ShadowClone(
                        ownerSlot = caster.playerSlot,
                        characterId = "naruto",
                        x = (caster.x + offset).coerceIn(60f, engine.arenaWidth - 60f),
                        y = caster.y,
                        vx = dir * (440f + idx * 85f),
                        facingRight = caster.facingRight,
                        life = 1.45f,
                        maxLife = 1.45f,
                        damage = caster.attack * 1.15f * mult
                    )
                }
                engine.spawnBurst(caster.x + dir * 35f, caster.y - 50f, Color(0xFFE5E5E5), 14)
                engine.floatingTexts += FloatingText(caster.x, caster.y - 135f, "SHADOW CLONE JUTSU!", Color(0xFFFFD166), 1.0f, true)
                soundManager?.playSpecial()
            }
            "sakura" -> {
                val heal = caster.maxHp * 0.16f
                caster.hp = (caster.hp + heal).coerceAtMost(caster.maxHp)
                caster.invulnTimer = maxOf(caster.invulnTimer, 0.35f)
                engine.spawnBurst(caster.x, caster.y - 60f, Color(0xFF80ED99), 16)
                engine.floatingTexts += FloatingText(caster.x, caster.y - 135f, "MYSTICAL PALM +${heal.toInt()} HP", Color(0xFF80ED99), 1.0f, true)
                soundManager?.playSpecial()
            }
            "sasuke" -> {
                caster.sharinganTimer = 2.8f
                engine.projectiles += Projectile(
                    ownerSlot = caster.playerSlot,
                    fromPlayer = caster.isPlayer,
                    x = caster.x + dir * 48f,
                    y = caster.y - 66f,
                    vx = dir * 640f,
                    vy = 0f,
                    radius = 30f,
                    damage = caster.attack * 1.65f * mult,
                    color = Color(0xFFFF5400),
                    coreColor = Color(0xFFFFD166),
                    life = 1.35f,
                    piercing = false
                )
                engine.spawnBurst(caster.x + dir * 45f, caster.y - 66f, Color(0xFFFF5400), 14)
                engine.floatingTexts += FloatingText(caster.x, caster.y - 135f, "SHARINGAN • FIREBALL!", Color(0xFFFF4D6D), 1.0f, true)
                soundManager?.playSpecial()
            }
            "kakashi" -> {
                caster.sharinganTimer = 2.6f
                engine.projectiles += Projectile(
                    ownerSlot = caster.playerSlot,
                    fromPlayer = caster.isPlayer,
                    x = caster.x + dir * 44f,
                    y = caster.y - 60f,
                    vx = dir * 720f,
                    vy = -25f,
                    radius = 22f,
                    damage = caster.attack * 1.15f * mult,
                    color = Color(0xFF0077B6),
                    coreColor = Color(0xFF90E0EF),
                    life = 1.25f,
                    piercing = false
                )
                engine.projectiles += Projectile(
                    ownerSlot = caster.playerSlot,
                    fromPlayer = caster.isPlayer,
                    x = caster.x + dir * 44f,
                    y = caster.y - 76f,
                    vx = dir * 760f,
                    vy = 25f,
                    radius = 20f,
                    damage = caster.attack * 1.1f * mult,
                    color = Color(0xFF4CC9F0),
                    coreColor = Color.White,
                    life = 1.25f,
                    piercing = true
                )
                engine.floatingTexts += FloatingText(caster.x, caster.y - 135f, "COPY NINJA STYLE!", Color(0xFF4CC9F0), 1.0f, true)
                soundManager?.playSpecial()
            }
            "itachi" -> {
                caster.sharinganTimer = 2.0f
                engine.projectiles += Projectile(
                    ownerSlot = caster.playerSlot,
                    fromPlayer = caster.isPlayer,
                    x = caster.x + dir * 44f,
                    y = caster.y - 66f,
                    vx = dir * 790f,
                    vy = 0f,
                    radius = 28f,
                    damage = caster.attack * 1.25f * mult,
                    color = Color(0xFFE63946),
                    coreColor = Color(0xFF9D4EDD),
                    life = 1.15f,
                    piercing = false,
                    isGenjutsuWave = true
                )
                engine.explosionRings += ExplosionRing(caster.x, caster.y - 70f, 120f, Color(0xFFE63946), 0.3f, 0.3f)
                engine.floatingTexts += FloatingText(caster.x, caster.y - 135f, "TSUKUYOMI GENJUTSU!", Color(0xFFE63946), 1.0f, true)
                soundManager?.playUltimate()
            }
            "rock_lee", "might_guy" -> {
                caster.invulnTimer = maxOf(caster.invulnTimer, 0.55f)
                caster.vx = dir * 640f
                engine.clones += ShadowClone(
                    ownerSlot = caster.playerSlot,
                    characterId = caster.characterId,
                    x = (caster.x + dir * 36f).coerceIn(60f, engine.arenaWidth - 60f),
                    y = caster.y,
                    vx = dir * 560f,
                    facingRight = caster.facingRight,
                    life = 1.1f,
                    maxLife = 1.1f,
                    damage = caster.attack * 1.45f * mult
                )
                engine.floatingTexts += FloatingText(caster.x, caster.y - 135f, "INNER GATE SURGE!", Color(0xFF80ED99), 1.0f, true)
                soundManager?.playSpecial()
            }
            "gaara", "pain", "madara" -> {
                caster.sharinganTimer = 2.2f
                engine.projectiles += Projectile(
                    ownerSlot = caster.playerSlot,
                    fromPlayer = caster.isPlayer,
                    x = caster.x + dir * 44f,
                    y = caster.y - 66f,
                    vx = dir * 740f,
                    vy = 0f,
                    radius = 26f,
                    damage = caster.attack * 1.55f * mult,
                    color = caster.accentColor,
                    coreColor = Color.White,
                    life = 1.2f,
                    piercing = false,
                    isGenjutsuWave = caster.characterId == "madara" || caster.characterId == "pain"
                )
                engine.floatingTexts += FloatingText(caster.x, caster.y - 135f, "SHINOBI COUNTER SEAL!", caster.accentColor, 1.0f, true)
                soundManager?.playSpecial()
            }
            "kisame" -> {
                val drainHeal = caster.maxHp * 0.1f
                caster.hp = (caster.hp + drainHeal).coerceAtMost(caster.maxHp)
                caster.chakra = (caster.chakra + 18f).coerceAtMost(caster.maxChakra)
                engine.projectiles += Projectile(
                    ownerSlot = caster.playerSlot,
                    fromPlayer = caster.isPlayer,
                    x = caster.x + dir * 44f,
                    y = caster.y - 62f,
                    vx = dir * 720f,
                    vy = 0f,
                    radius = 24f,
                    damage = caster.attack * 1.35f * mult,
                    color = Color(0xFF00B4D8),
                    coreColor = Color.White,
                    life = 1.15f
                )
                engine.floatingTexts += FloatingText(caster.x, caster.y - 135f, "SAMEHADA DRAIN!", Color(0xFF00B4D8), 1.0f, true)
                soundManager?.playSpecial()
            }
            "minato" -> {
                val destX = ((target?.x ?: (caster.x + dir * 200f)) + dir * 90f).coerceIn(70f, engine.arenaWidth - 70f)
                engine.afterImages += AfterImage(caster.x, caster.y, caster.facingRight, 0.35f, Color(0xFFFFEA00), FighterActionState.TECHNIQUE, "minato")
                caster.x = destX
                caster.facingRight = (target?.x ?: caster.x) >= caster.x
                caster.invulnTimer = 0.45f
                engine.floatingTexts += FloatingText(caster.x, caster.y - 135f, "SPACE-TIME MARK!", Color(0xFFFFEA00), 1.0f, true)
                soundManager?.playDodge()
            }
            else -> {
                for (vy in listOf(-60f, 0f, 60f)) {
                    engine.projectiles += Projectile(
                        ownerSlot = caster.playerSlot,
                        fromPlayer = caster.isPlayer,
                        x = caster.x + dir * 42f,
                        y = caster.y - 64f,
                        vx = dir * 740f,
                        vy = vy,
                        radius = 15f,
                        damage = caster.attack * 0.75f * mult,
                        color = caster.accentColor,
                        coreColor = Color.White,
                        life = 1.15f,
                        piercing = false
                    )
                }
                engine.floatingTexts += FloatingText(caster.x, caster.y - 130f, "SHINOBI BARRAGE!", caster.accentColor, 0.9f)
                soundManager?.playSpecial()
            }
        }
    }

    fun executeUltimate(caster: FighterState, stats: ComputedPlayerStats, target: FighterState?) {
        val dir = if (caster.facingRight) 1f else -1f
        val ultColor = caster.accentColor
        val ultLabel = when (caster.characterId) {
            "naruto" -> "GIANT RASENSHURIKEN!"
            "sakura" -> "CRIMSON BLOSSOM BREAKER!"
            "sasuke" -> "KIRIN THUNDER!"
            "rock_lee" -> "HIDDEN LOTUS!"
            "might_guy" -> "DAYTIME TIGER!"
            "kakashi" -> "KAMUI RAIKIRI!"
            "gaara" -> "GIANT SAND BURIAL!"
            "deidara" -> "C0 ART IS AN EXPLOSION!"
            "sasori" -> "HUNDRED PUPPETS!"
            "kisame" -> "SUPER SHARK BOMB!"
            "itachi" -> "TOTSUKA SUSANOO!"
            "jiraiya" -> "ULTRA-BIG BALL RASENGAN!"
            "pain" -> "PLANETARY DEVASTATION!"
            "minato" -> "FLYING RAIJIN LEVEL 2!"
            "madara" -> "TENGAI SHINSEI METEOR!"
            else -> "CELESTIAL ECLIPSE!"
        }
        engine.ultimateFlashTimer = 0.55f
        engine.screenShake = 20f
        soundManager?.playUltimate()
        soundManager?.vibrateImpact(heavy = true)
        engine.explosionRings += ExplosionRing(caster.x, caster.y - 60f, 220f, ultColor, 0.55f, 0.55f)
        repeat(5) {
            engine.lightningArcs += LightningArc(
                startX = caster.x + dir * 40f,
                startY = caster.y - 240f,
                endX = (target?.x ?: (caster.x + dir * 160f)) + (Random.nextFloat() - 0.5f) * 90f,
                endY = (target?.y ?: 0f) - 40f,
                color = ultColor,
                life = 0.35f,
                maxLife = 0.35f,
                seed = Random.nextInt()
            )
        }
        if (caster.characterId != "kaelen") {
            engine.projectiles += Projectile(
                ownerSlot = caster.playerSlot,
                fromPlayer = caster.isPlayer,
                x = caster.x + dir * 52f,
                y = caster.y - 66f,
                vx = dir * 820f,
                vy = 0f,
                radius = 40f,
                damage = caster.attack * (if (stats.hasCelestialOverload) 3.15f else 2.65f) * stats.ultimateDamageMultiplier,
                color = ultColor,
                coreColor = Color.White,
                life = 1.0f,
                piercing = true
            )
        }
        if (stats.hasCelestialOverload) {
            val heal = caster.maxHp * 0.15f
            caster.hp = (caster.hp + heal).coerceAtMost(caster.maxHp)
            engine.floatingTexts += FloatingText(caster.x, caster.y - 120f, "+${heal.toInt()} HP", Color(0xFF4CC9F0), 1.0f)
        }
        engine.floatingTexts += FloatingText(caster.x, caster.y - 145f, ultLabel, ultColor, 1.15f, true)
    }

    fun executeTransform(caster: FighterState) {
        val label = when (caster.characterId) {
            "naruto" -> "KURAMA CHAKRA MODE!"
            "sakura" -> "HUNDRED HEALINGS SEAL!"
            "sasuke" -> "SUSANOO AWAKENED!"
            "rock_lee", "might_guy" -> "EIGHT GATES OPENED!"
            "kakashi" -> "KAMUI MANGEKYO!"
            "gaara" -> "SHUKAKU SAND COAT!"
            "itachi" -> "CRIMSON SUSANOO!"
            "jiraiya" -> "HERMIT SAGE MODE!"
            "pain" -> "DEVA PATH AWAKENING!"
            "minato" -> "KURAMA LINK MODE!"
            "madara" -> "PERFECT SUSANOO!"
            else -> "KAGE ECLIPSE!"
        }
        val color = caster.accentColor
        engine.explosionRings += ExplosionRing(caster.x, caster.y - 60f, 160f, color, 0.45f, 0.45f)
        repeat(4) {
            engine.lightningArcs += LightningArc(
                startX = caster.x + (Random.nextFloat() - 0.5f) * 80f,
                startY = caster.y - 160f,
                endX = caster.x + (Random.nextFloat() - 0.5f) * 90f,
                endY = caster.y,
                color = color,
                life = 0.28f,
                maxLife = 0.28f,
                seed = Random.nextInt()
            )
        }
        engine.spawnBurst(caster.x, caster.y - 60f, color, 24)
        engine.floatingTexts += FloatingText(caster.x, caster.y - 140f, label, color, 1.2f, true)
    }
}
