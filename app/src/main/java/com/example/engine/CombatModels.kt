package com.example.engine

import androidx.compose.ui.graphics.Color
import com.example.data.EnemyBehaviorType

enum class FighterActionState {
    IDLE,
    RUN,
    JUMP,
    ATTACK_1,
    ATTACK_2,
    ATTACK_3,
    SPECIAL,
    TECHNIQUE,
    ULTIMATE,
    BLOCK,
    DODGE,
    HITSTUN,
    TRANSFORM,
    VICTORY,
    KO
}

data class FighterState(
    val isPlayer: Boolean,
    val name: String,
    val characterId: String = "kaelen",
    val playerSlot: Int = if (isPlayer) 1 else 0,
    var x: Float,
    var y: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var facingRight: Boolean = true,
    var hp: Float,
    val maxHp: Float,
    var chakra: Float,
    val maxChakra: Float,
    val attack: Float,
    val defense: Float,
    val moveSpeed: Float,
    val critChance: Float = 0.1f,
    val bodyColor: Color,
    val accentColor: Color,
    var actionState: FighterActionState = FighterActionState.IDLE,
    var stateTimer: Float = 0f,
    var stateDuration: Float = 0.3f,
    var animTime: Float = 0f,
    var invulnTimer: Float = 0f,
    var hitFlashTimer: Float = 0f,
    var attackHitDelivered: Boolean = false,
    var comboStep: Int = 0,
    var comboResetTimer: Float = 0f,
    var dodgeCooldown: Float = 0f,
    var specialCooldown: Float = 0f,
    var secondaryCooldown: Float = 0f,
    var ultimateCooldown: Float = 0f,
    var isTransformed: Boolean = false,
    var transformTimer: Float = 0f,
    var sharinganTimer: Float = 0f,
    var stunTimer: Float = 0f,
    var superArmor: Boolean = false,
    var bossPhase: Int = 1,
    val behaviorType: EnemyBehaviorType = EnemyBehaviorType.ANBU_RUSHER,
    val isBoss: Boolean = false,
    val bijuuId: String? = null,
    val bijuuTails: Int = 0,
    val bijuuColor: Color? = null,
    var bijuuBombCooldown: Float = 4.2f,
    val squadRank: Int = 1
) {
    val isGrounded: Boolean get() = y >= 0f
}

data class Projectile(
    val ownerSlot: Int,
    val fromPlayer: Boolean,
    var x: Float,
    var y: Float,
    val vx: Float,
    val vy: Float,
    val radius: Float,
    val damage: Float,
    val color: Color,
    val coreColor: Color,
    var life: Float,
    val piercing: Boolean = false,
    var hitDelivered: Boolean = false,
    val isGenjutsuWave: Boolean = false,
    val hitTargetIds: MutableSet<Int> = mutableSetOf()
)

data class ShadowClone(
    val ownerSlot: Int,
    val characterId: String,
    var x: Float,
    var y: Float,
    var vx: Float,
    var facingRight: Boolean,
    var life: Float,
    val maxLife: Float,
    val damage: Float,
    var hitDelivered: Boolean = false
)

data class BurnZone(
    val ownerSlot: Int,
    var x: Float,
    var y: Float,
    val radius: Float,
    var life: Float,
    val maxLife: Float,
    val tickDamage: Float,
    var tickTimer: Float = 0f
)

data class HazardWarning(
    val x: Float,
    var timer: Float,
    val maxTimer: Float,
    val radius: Float,
    val damage: Float
)

data class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var life: Float,
    val maxLife: Float,
    val size: Float,
    val color: Color
)

data class AfterImage(
    val x: Float,
    val y: Float,
    val facingRight: Boolean,
    var life: Float,
    val color: Color,
    val actionState: FighterActionState = FighterActionState.DODGE,
    val characterId: String = "kaelen"
)

data class SlashArc(
    val x: Float,
    val y: Float,
    val facingRight: Boolean,
    val radius: Float,
    val color: Color,
    var life: Float,
    val maxLife: Float
)

data class ExplosionRing(
    val x: Float,
    val y: Float,
    val maxRadius: Float,
    val color: Color,
    var life: Float,
    val maxLife: Float
)

data class LightningArc(
    val startX: Float,
    val startY: Float,
    val endX: Float,
    val endY: Float,
    val color: Color,
    var life: Float,
    val maxLife: Float,
    val seed: Int
)

data class FloatingText(
    var x: Float,
    var y: Float,
    val text: String,
    val color: Color,
    var life: Float,
    val isLarge: Boolean = false
)

data class CombatInputState(
    val moveX: Float = 0f,
    val jumpPressed: Boolean = false,
    val normalPressed: Boolean = false,
    val specialPressed: Boolean = false,
    val secondaryPressed: Boolean = false,
    val ultimatePressed: Boolean = false,
    val blockHeld: Boolean = false,
    val dodgePressed: Boolean = false,
    val transformPressed: Boolean = false
)

data class SquadCompanionSpec(
    val character: com.example.data.CharacterTemplate,
    val stats: com.example.data.ComputedPlayerStats,
    val bijuu: com.example.data.BijuuBeast? = null,
    val allyRank: Int = 1
)
