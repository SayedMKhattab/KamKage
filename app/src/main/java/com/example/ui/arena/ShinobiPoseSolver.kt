package com.example.ui.arena

import androidx.compose.ui.geometry.Offset
import com.example.engine.FighterActionState
import com.example.engine.FighterState
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

internal data class LimbAngles(
    val frontThighDeg: Float,
    val frontShinDeg: Float,
    val backThighDeg: Float,
    val backShinDeg: Float,
    val frontUpperArmDeg: Float,
    val frontForearmDeg: Float,
    val backUpperArmDeg: Float,
    val backForearmDeg: Float
)

internal data class ArticulatedPose(
    val torsoLeanDeg: Float,
    val pelvisOffsetX: Float,
    val pelvisOffsetY: Float,
    val headTiltDeg: Float,
    val capeFlowDeg: Float,
    val swingArcProgress: Float,
    val limbs: LimbAngles
)

internal fun solveArticulatedPose(f: FighterState, dir: Float): ArticulatedPose {
    val dur = f.stateDuration.coerceAtLeast(0.05f)
    val p = (1f - (f.stateTimer / dur)).coerceIn(0f, 1f)
    val t = f.animTime

    return when (f.actionState) {
        FighterActionState.IDLE -> {
            val breath = sin(t * 4.4f)
            val isTaijutsu = f.characterId == "rock_lee" || f.characterId == "might_guy" || f.characterId == "sakura"
            ArticulatedPose(
                torsoLeanDeg = if (isTaijutsu) 10f else 6f + breath * 1.5f,
                pelvisOffsetX = 0f,
                pelvisOffsetY = breath * 2.2f,
                headTiltDeg = -breath * 1.8f,
                capeFlowDeg = -8f + sin(t * 3.1f) * 5f,
                swingArcProgress = 0f,
                limbs = if (isTaijutsu) {
                    LimbAngles(
                        frontThighDeg = -22f, frontShinDeg = 34f,
                        backThighDeg = 24f, backShinDeg = 18f,
                        frontUpperArmDeg = -42f + breath * 4f, frontForearmDeg = -68f,
                        backUpperArmDeg = -26f - breath * 3f, backForearmDeg = -74f
                    )
                } else {
                    LimbAngles(
                        frontThighDeg = -18f, frontShinDeg = 26f,
                        backThighDeg = 20f, backShinDeg = 16f,
                        frontUpperArmDeg = 18f + breath * 3f, frontForearmDeg = -36f,
                        backUpperArmDeg = -24f - breath * 2.5f, backForearmDeg = -24f
                    )
                }
            )
        }

        FighterActionState.RUN -> {
            val cycle = t * 14.5f
            val s1 = sin(cycle)
            val s2 = sin(cycle + PI.toFloat())
            val bounce = abs(cos(cycle)) * -6.5f
            val isNarutoRun = f.characterId !in setOf("rock_lee", "might_guy")
            val fThigh = s1 * 48f
            val fShin = (if (s1 > 0f) 14f + s1 * 24f else 68f + abs(s1) * 18f)
            val bThigh = s2 * 48f
            val bShin = (if (s2 > 0f) 14f + s2 * 24f else 68f + abs(s2) * 18f)

            ArticulatedPose(
                torsoLeanDeg = if (isNarutoRun) 34f else 24f,
                pelvisOffsetX = 4f,
                pelvisOffsetY = bounce,
                headTiltDeg = if (isNarutoRun) -20f else -12f,
                capeFlowDeg = -34f + sin(t * 16f) * 9f,
                swingArcProgress = 0f,
                limbs = if (isNarutoRun) {
                    // Authentic shinobi sprint: arms swept back trailing behind torso
                    LimbAngles(
                        frontThighDeg = fThigh, frontShinDeg = fShin,
                        backThighDeg = bThigh, backShinDeg = bShin,
                        frontUpperArmDeg = 68f + s1 * 6f, frontForearmDeg = 16f,
                        backUpperArmDeg = 62f + s2 * 6f, backForearmDeg = 14f
                    )
                } else {
                    // Explosive boxer/taijutsu sprint
                    LimbAngles(
                        frontThighDeg = fThigh, frontShinDeg = fShin,
                        backThighDeg = bThigh, backShinDeg = bShin,
                        frontUpperArmDeg = s2 * 44f - 12f, frontForearmDeg = -75f,
                        backUpperArmDeg = s1 * 44f - 12f, backForearmDeg = -75f
                    )
                }
            )
        }

        FighterActionState.JUMP -> {
            val rising = f.vy < 0f
            ArticulatedPose(
                torsoLeanDeg = if (rising) 14f else 20f,
                pelvisOffsetX = 0f,
                pelvisOffsetY = -4f,
                headTiltDeg = if (rising) -10f else 8f,
                capeFlowDeg = if (rising) 22f else -36f,
                swingArcProgress = 0f,
                limbs = if (rising) {
                    LimbAngles(
                        frontThighDeg = -58f, frontShinDeg = 92f,
                        backThighDeg = 18f, backShinDeg = 54f,
                        frontUpperArmDeg = -110f, frontForearmDeg = -35f,
                        backUpperArmDeg = 45f, backForearmDeg = 22f
                    )
                } else {
                    LimbAngles(
                        frontThighDeg = -32f, frontShinDeg = 46f,
                        backThighDeg = 28f, backShinDeg = 40f,
                        frontUpperArmDeg = -48f, frontForearmDeg = -45f,
                        backUpperArmDeg = 56f, backForearmDeg = 25f
                    )
                }
            )
        }

        FighterActionState.ATTACK_1 -> {
            // 3-phase strike: quick wind-up (0..0.18), explosive forward punch/slash (0.18..0.55), crisp retract (0.55..1)
            val snap = when {
                p < 0.18f -> -(p / 0.18f) * 0.4f
                p < 0.55f -> sin(((p - 0.18f) / 0.37f) * (PI.toFloat() * 0.5f))
                else -> 1f - ((p - 0.55f) / 0.45f) * 0.65f
            }
            ArticulatedPose(
                torsoLeanDeg = 10f + snap * 22f,
                pelvisOffsetX = snap * 9f,
                pelvisOffsetY = abs(snap) * 3f,
                headTiltDeg = -snap * 8f,
                capeFlowDeg = -22f - snap * 18f,
                swingArcProgress = if (p in 0.18f..0.62f) ((p - 0.18f) / 0.44f) else 0f,
                limbs = LimbAngles(
                    frontThighDeg = -28f - snap * 24f, frontShinDeg = 42f + snap * 20f,
                    backThighDeg = 28f + snap * 22f, backShinDeg = 12f,
                    frontUpperArmDeg = -20f - snap * 75f, frontForearmDeg = -60f + snap * 55f,
                    backUpperArmDeg = 32f + snap * 24f, backForearmDeg = -45f
                )
            )
        }

        FighterActionState.ATTACK_2 -> {
            // Upward rising slash / high roundhouse kick!
            val snap = sin((p * PI.toFloat()).coerceIn(0f, PI.toFloat()))
            val isKickSpecialist = f.characterId in setOf("rock_lee", "might_guy", "naruto", "sakura")
            ArticulatedPose(
                torsoLeanDeg = if (isKickSpecialist) -14f * snap else 6f + snap * 16f,
                pelvisOffsetX = snap * 8f,
                pelvisOffsetY = -snap * 7f,
                headTiltDeg = snap * 6f,
                capeFlowDeg = -18f - snap * 22f,
                swingArcProgress = if (p in 0.15f..0.7f) ((p - 0.15f) / 0.55f) else 0f,
                limbs = if (isKickSpecialist) {
                    LimbAngles(
                        frontThighDeg = -105f * snap - 12f, frontShinDeg = 12f,
                        backThighDeg = 14f, backShinDeg = 18f,
                        frontUpperArmDeg = -40f, frontForearmDeg = -60f,
                        backUpperArmDeg = 48f, backForearmDeg = 24f
                    )
                } else {
                    LimbAngles(
                        frontThighDeg = -34f, frontShinDeg = 46f,
                        backThighDeg = 32f, backShinDeg = 16f,
                        frontUpperArmDeg = -132f * snap - 10f, frontForearmDeg = -10f,
                        backUpperArmDeg = 28f, backForearmDeg = -38f
                    )
                }
            )
        }

        FighterActionState.ATTACK_3 -> {
            // Heavy aerial/lunging finisher overhead cleave / devastating slam
            val windup = (p / 0.28f).coerceIn(0f, 1f)
            val strike = ((p - 0.28f) / 0.40f).coerceIn(0f, 1f)
            val armAngle = if (p < 0.28f) -155f * windup else -155f + 130f * strike
            val lean = if (p < 0.28f) -8f * windup else -8f + 42f * strike
            ArticulatedPose(
                torsoLeanDeg = lean,
                pelvisOffsetX = if (p < 0.28f) -3f else 12f * strike,
                pelvisOffsetY = if (p < 0.28f) -8f * windup else 5f * strike,
                headTiltDeg = -lean * 0.4f,
                capeFlowDeg = -28f - strike * 22f,
                swingArcProgress = if (p in 0.25f..0.75f) ((p - 0.25f) / 0.5f) else 0f,
                limbs = LimbAngles(
                    frontThighDeg = -38f - strike * 22f, frontShinDeg = 54f,
                    backThighDeg = 32f + strike * 20f, backShinDeg = 16f,
                    frontUpperArmDeg = armAngle, frontForearmDeg = -18f,
                    backUpperArmDeg = armAngle + 14f, backForearmDeg = -22f
                )
            )
        }

        FighterActionState.SPECIAL, FighterActionState.TECHNIQUE -> {
            val charge = (p / 0.35f).coerceIn(0f, 1f)
            val release = ((p - 0.35f) / 0.65f).coerceIn(0f, 1f)
            val drive = sin(release * PI.toFloat() * 0.65f)
            ArticulatedPose(
                torsoLeanDeg = 16f + drive * 20f,
                pelvisOffsetX = drive * 11f,
                pelvisOffsetY = 4f - charge * 2f,
                headTiltDeg = -10f,
                capeFlowDeg = -35f - drive * 18f,
                swingArcProgress = release,
                limbs = LimbAngles(
                    frontThighDeg = -40f, frontShinDeg = 58f,
                    backThighDeg = 38f, backShinDeg = 14f,
                    frontUpperArmDeg = if (p < 0.35f) 18f else -86f * drive - 12f,
                    frontForearmDeg = if (p < 0.35f) -78f else -8f,
                    backUpperArmDeg = -42f, backForearmDeg = -58f
                )
            )
        }

        FighterActionState.ULTIMATE, FighterActionState.TRANSFORM -> {
            val rise = sin(p * PI.toFloat())
            ArticulatedPose(
                torsoLeanDeg = -6f + rise * 12f,
                pelvisOffsetX = 0f,
                pelvisOffsetY = -12f * rise,
                headTiltDeg = -12f * rise,
                capeFlowDeg = -45f + sin(t * 22f) * 14f,
                swingArcProgress = p,
                limbs = LimbAngles(
                    frontThighDeg = -24f, frontShinDeg = 38f,
                    backThighDeg = 22f, backShinDeg = 28f,
                    frontUpperArmDeg = -125f * rise - 20f, frontForearmDeg = -18f,
                    backUpperArmDeg = -110f * rise - 15f, backForearmDeg = -24f
                )
            )
        }

        FighterActionState.BLOCK -> ArticulatedPose(
            torsoLeanDeg = -4f,
            pelvisOffsetX = -3f,
            pelvisOffsetY = 4f,
            headTiltDeg = 6f,
            capeFlowDeg = -10f,
            swingArcProgress = 0f,
            limbs = LimbAngles(
                frontThighDeg = -26f, frontShinDeg = 42f,
                backThighDeg = 26f, backShinDeg = 22f,
                frontUpperArmDeg = -56f, frontForearmDeg = -96f,
                backUpperArmDeg = -48f, backForearmDeg = -92f
            )
        )

        FighterActionState.DODGE -> ArticulatedPose(
            torsoLeanDeg = 42f,
            pelvisOffsetX = 6f,
            pelvisOffsetY = 8f,
            headTiltDeg = -22f,
            capeFlowDeg = -46f,
            swingArcProgress = 0f,
            limbs = LimbAngles(
                frontThighDeg = -52f, frontShinDeg = 74f,
                backThighDeg = 46f, backShinDeg = 36f,
                frontUpperArmDeg = 55f, frontForearmDeg = 18f,
                backUpperArmDeg = 65f, backForearmDeg = 18f
            )
        )

        FighterActionState.HITSTUN -> ArticulatedPose(
            torsoLeanDeg = -26f,
            pelvisOffsetX = -6f,
            pelvisOffsetY = 2f,
            headTiltDeg = -18f,
            capeFlowDeg = 24f,
            swingArcProgress = 0f,
            limbs = LimbAngles(
                frontThighDeg = -10f, frontShinDeg = 28f,
                backThighDeg = 22f, backShinDeg = 34f,
                frontUpperArmDeg = 28f, frontForearmDeg = -22f,
                backUpperArmDeg = -32f, backForearmDeg = -18f
            )
        )

        FighterActionState.VICTORY -> {
            val pulse = sin(t * 4.5f)
            ArticulatedPose(
                torsoLeanDeg = -4f,
                pelvisOffsetX = 0f,
                pelvisOffsetY = -1f + pulse * 1.5f,
                headTiltDeg = -6f,
                capeFlowDeg = -16f + pulse * 8f,
                swingArcProgress = 0f,
                limbs = LimbAngles(
                    frontThighDeg = -12f, frontShinDeg = 14f,
                    backThighDeg = 14f, backShinDeg = 10f,
                    frontUpperArmDeg = -138f + pulse * 4f, frontForearmDeg = -12f,
                    backUpperArmDeg = 18f, backForearmDeg = -26f
                )
            )
        }

        FighterActionState.KO -> ArticulatedPose(
            torsoLeanDeg = -76f,
            pelvisOffsetX = -14f,
            pelvisOffsetY = 30f,
            headTiltDeg = -18f,
            capeFlowDeg = 12f,
            swingArcProgress = 0f,
            limbs = LimbAngles(
                frontThighDeg = 12f, frontShinDeg = 24f,
                backThighDeg = 32f, backShinDeg = 18f,
                frontUpperArmDeg = 44f, frontForearmDeg = 12f,
                backUpperArmDeg = -28f, backForearmDeg = 18f
            )
        )
    }
}

internal fun degToRad(deg: Float): Float = (deg * (PI / 180.0)).toFloat()

internal fun jointEnd(start: Offset, angleDeg: Float, length: Float, dir: Float): Offset {
    // 0 deg = straight down (+Y); positive angle swings forward (+X*dir) or backward (-X*dir)?
    // Let's standardize cleanly: 0 deg = straight down (+Y). NEGATIVE deg rotates FORWARD (+X * dir), POSITIVE deg rotates BACKWARD (-X * dir)!
    val rad = degToRad(angleDeg)
    return Offset(
        x = start.x - sin(rad) * length * dir,
        y = start.y + cos(rad) * length
    )
}
