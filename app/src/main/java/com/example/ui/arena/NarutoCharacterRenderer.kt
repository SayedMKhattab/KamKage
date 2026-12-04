package com.example.ui.arena

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.engine.FighterActionState
import com.example.engine.FighterState
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

fun DrawScope.drawDetailedAnimeShinobi(
    f: FighterState,
    offsetX: Float,
    offsetY: Float,
    alpha: Float = 1f,
    scaleMult: Float = 1.0f
) {
    val sx = f.x + offsetX
    val sy = f.y + offsetY
    val dir = if (f.facingRight) 1f else -1f
    val s = scaleMult

    drawOval(
        color = Color.Black.copy(alpha = 0.48f * alpha * (1f + (f.y / 320f)).coerceIn(0.4f, 1f)),
        topLeft = Offset(sx - 40f * s, offsetY - 9f),
        size = Size(80f * s, 18f)
    )

    if (f.isTransformed) {
        drawTransformAura(f.characterId, sx, sy, f.animTime, dir, s)
    }

    if (f.sharinganTimer > 0f) {
        drawSharinganRing(sx + dir * 8f * s, sy - 116f * s, f.animTime)
    }

    val flash = f.hitFlashTimer > 0f
    val bob = when (f.actionState) {
        FighterActionState.IDLE -> sin(f.animTime * 4.8f) * 3f
        FighterActionState.RUN -> abs(sin(f.animTime * 15f)) * -7f
        FighterActionState.VICTORY -> sin(f.animTime * 4f) * -4f
        FighterActionState.KO -> 32f
        else -> 0f
    }

    val lean = when (f.actionState) {
        FighterActionState.RUN -> dir * 13f
        FighterActionState.ATTACK_1, FighterActionState.ATTACK_2, FighterActionState.ATTACK_3 -> dir * 18f
        FighterActionState.SPECIAL, FighterActionState.TECHNIQUE -> dir * 15f
        FighterActionState.DODGE -> dir * 26f
        FighterActionState.HITSTUN -> -dir * 16f
        else -> 0f
    }

    val legCycle = when (f.actionState) {
        FighterActionState.RUN -> sin(f.animTime * 15f) * 22f
        FighterActionState.ATTACK_1, FighterActionState.ATTACK_2, FighterActionState.ATTACK_3 -> dir * 16f
        FighterActionState.JUMP -> -10f
        else -> 9f
    }

    val hipY = sy - 42f * s + bob
    val shoulderY = sy - 88f * s + bob
    val headY = sy - 112f * s + bob

    val skin = if (flash) Color.White else Color(0xFFF3C6A5)
    val outline = Color(0xFF0A080F).copy(alpha = alpha)

    when (f.characterId) {
        "naruto" -> drawNarutoBody(
            f, sx, sy, hipY, shoulderY, headY, dir, lean, legCycle, s, flash, alpha, skin, outline
        )
        "sasuke" -> drawSasukeBody(
            f, sx, sy, hipY, shoulderY, headY, dir, lean, legCycle, s, flash, alpha, skin, outline
        )
        "kakashi" -> drawKakashiBody(
            f, sx, sy, hipY, shoulderY, headY, dir, lean, legCycle, s, flash, alpha, skin, outline
        )
        "itachi" -> drawItachiBody(
            f, sx, sy, hipY, shoulderY, headY, dir, lean, legCycle, s, flash, alpha, skin, outline
        )
        else -> drawNarutoBody(
            f, sx, sy, hipY, shoulderY, headY, dir, lean, legCycle, s, flash, alpha, skin, outline
        )
    }

    // Stunned / Genjutsu swirl above head
    if (f.stunTimer > 0f) {
        for (i in 0 until 3) {
            val a = f.animTime * 7f + i * (2f * PI.toFloat() / 3f)
            drawCircle(
                color = Color(0xFFE63946).copy(alpha = 0.9f),
                center = Offset(sx + cos(a) * 24f, headY - 28f + sin(a) * 6f),
                radius = 4f
            )
        }
    }

    // Guard shield & Dodge ring
    if (f.actionState == FighterActionState.BLOCK) {
        drawArc(
            color = Color(0xFF4CC9F0).copy(alpha = 0.85f),
            startAngle = if (f.facingRight) -65f else 115f,
            sweepAngle = 130f,
            useCenter = false,
            topLeft = Offset(sx - 56f * s, sy - 138f * s),
            size = Size(112f * s, 128f * s),
            style = Stroke(width = 6f, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawTransformAura(
    characterId: String,
    sx: Float,
    sy: Float,
    animTime: Float,
    dir: Float,
    s: Float
) {
    when (characterId) {
        "naruto" -> {
            // Golden Kurama Nine-Tails cloak & waving chakra tails
            val pulse = 1f + 0.12f * sin(animTime * 12f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFD166).copy(alpha = 0.58f), Color(0xFFFF6B00).copy(alpha = 0.25f), Color.Transparent),
                    center = Offset(sx, sy - 76f * s),
                    radius = 104f * pulse * s
                ),
                center = Offset(sx, sy - 76f * s),
                radius = 104f * pulse * s
            )
            // 4 billowing chakra tails behind Naruto
            for (t in 0 until 4) {
                val wave = sin(animTime * 7f + t * 1.1f) * 14f
                val tailPath = Path().apply {
                    moveTo(sx - dir * 10f * s, sy - 46f * s)
                    quadraticTo(
                        sx - dir * (48f + t * 10f) * s,
                        sy - (72f + t * 14f) * s + wave,
                        sx - dir * (78f + t * 14f) * s,
                        sy - (96f + t * 18f) * s - wave * 0.6f
                    )
                }
                drawPath(
                    path = tailPath,
                    color = Color(0xFFFFAA00).copy(alpha = 0.72f),
                    style = Stroke(width = 9f * s, cap = StrokeCap.Round)
                )
            }
        }
        "sasuke", "itachi" -> {
            // Spectral Susanoo ribcage & glowing warrior aura
            val ribColor = if (characterId == "itachi") Color(0xFFE63946) else Color(0xFF9D4EDD)
            val pulse = 1f + 0.08f * sin(animTime * 9f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(ribColor.copy(alpha = 0.45f), Color.Transparent),
                    center = Offset(sx, sy - 74f * s),
                    radius = 112f * pulse * s
                ),
                center = Offset(sx, sy - 74f * s),
                radius = 112f * pulse * s
            )
            // Translucent Susanoo ribs wrapping torso
            for (r in 0 until 3) {
                val ry = sy - (44f + r * 22f) * s
                drawArc(
                    color = ribColor.copy(alpha = 0.78f),
                    startAngle = -150f,
                    sweepAngle = 120f,
                    useCenter = false,
                    topLeft = Offset(sx - 54f * s, ry - 26f * s),
                    size = Size(108f * s, 52f * s),
                    style = Stroke(width = 7f * s, cap = StrokeCap.Round)
                )
            }
        }
        else -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF4CC9F0).copy(alpha = 0.48f), Color.Transparent),
                    center = Offset(sx, sy - 72f * s),
                    radius = 96f * s
                ),
                center = Offset(sx, sy - 72f * s),
                radius = 96f * s
            )
        }
    }
}

private fun DrawScope.drawSharinganRing(cx: Float, cy: Float, animTime: Float) {
    drawCircle(
        color = Color(0xFFE63946).copy(alpha = 0.75f),
        center = Offset(cx, cy),
        radius = 16f,
        style = Stroke(width = 2.5f)
    )
    for (i in 0 until 3) {
        val a = animTime * 5f + i * (2f * PI.toFloat() / 3f)
        drawCircle(
            color = Color(0xFFFF0054),
            center = Offset(cx + cos(a) * 16f, cy + sin(a) * 16f),
            radius = 3.2f
        )
    }
}

private fun DrawScope.drawNarutoBody(
    f: FighterState,
    sx: Float, sy: Float, hipY: Float, shoulderY: Float, headY: Float,
    dir: Float, lean: Float, legCycle: Float, s: Float,
    flash: Boolean, alpha: Float, skin: Color, outline: Color
) {
    val orange = if (flash) Color.White else if (f.isTransformed) Color(0xFFFFC300) else Color(0xFFFF7A00)
    val black = if (flash) Color.White else Color(0xFF171720)
    val headbandBlue = if (flash) Color.White else Color(0xFF23395D)
    val hairGold = if (flash) Color.White else Color(0xFFFFD60A)

    // Legs (orange pants + black shinobi sandals)
    drawLimbs(sx, sy, hipY, legCycle, s, orange.copy(alpha = alpha), black.copy(alpha = alpha))

    // Torso (Orange & black Shippuden track jacket)
    drawRoundRect(
        color = orange.copy(alpha = alpha),
        topLeft = Offset(sx - 17f * s + lean * 0.4f, shoulderY),
        size = Size(34f * s, 48f * s),
        cornerRadius = CornerRadius(9f, 9f)
    )
    // Black upper shoulder yoke + white zipper stripe
    drawRoundRect(
        color = black.copy(alpha = alpha),
        topLeft = Offset(sx - 17f * s + lean * 0.4f, shoulderY),
        size = Size(34f * s, 18f * s),
        cornerRadius = CornerRadius(8f, 8f)
    )
    drawLine(
        color = Color.White.copy(alpha = alpha * 0.85f),
        start = Offset(sx + lean * 0.4f + dir * 4f, shoulderY + 4f),
        end = Offset(sx + lean * 0.4f + dir * 4f, hipY - 4f),
        strokeWidth = 2.5f * s
    )

    // Head + spiky blond hair + Konoha headband + whisker marks
    val hx = sx + lean * 0.65f
    drawCircle(color = skin.copy(alpha = alpha), center = Offset(hx, headY), radius = 16.5f * s)

    // Spiky hair crown
    val hair = Path().apply {
        moveTo(hx - 18f * s, headY - 4f * s)
        lineTo(hx - 23f * s, headY - 19f * s)
        lineTo(hx - 9f * s, headY - 16f * s)
        lineTo(hx - 3f * s, headY - 30f * s)
        lineTo(hx + 7f * s, headY - 18f * s)
        lineTo(hx + 20f * s, headY - 24f * s)
        lineTo(hx + 16f * s, headY - 6f * s)
        close()
    }
    drawPath(hair, hairGold.copy(alpha = alpha))

    // Headband + trailing ribbons
    drawRect(
        color = headbandBlue.copy(alpha = alpha),
        topLeft = Offset(hx - 16f * s, headY - 10f * s),
        size = Size(32f * s, 6.5f * s)
    )
    drawRect(
        color = Color(0xFFD9E1EB).copy(alpha = alpha),
        topLeft = Offset(hx + dir * 2f * s - 7f * s, headY - 9.5f * s),
        size = Size(14f * s, 5.5f * s)
    )
    // Cheek whiskers
    for (w in 0 until 3) {
        val wy = headY + (w * 3f - 1f) * s
        drawLine(
            color = outline.copy(alpha = 0.6f * alpha),
            start = Offset(hx + dir * 5f * s, wy),
            end = Offset(hx + dir * 12f * s, wy + 1f),
            strokeWidth = 1.6f * s
        )
    }

    // Arm + Rasengan spiral orb on Special/Ultimate
    val armExt = if (f.actionState in setOf(
            FighterActionState.ATTACK_1, FighterActionState.ATTACK_2, FighterActionState.ATTACK_3,
            FighterActionState.SPECIAL, FighterActionState.ULTIMATE
        )
    ) 36f else 16f
    val handX = sx + lean * 0.5f + dir * armExt * s
    val handY = shoulderY + 18f * s
    drawLine(
        color = orange.copy(alpha = alpha),
        start = Offset(sx + lean * 0.5f, shoulderY + 10f * s),
        end = Offset(handX, handY),
        strokeWidth = 9f * s,
        cap = StrokeCap.Round
    )

    if (f.actionState == FighterActionState.SPECIAL || f.actionState == FighterActionState.ULTIMATE) {
        val orbRad = if (f.actionState == FighterActionState.ULTIMATE) 28f * s else 20f * s
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, Color(0xFF72EFDD), Color(0xFF0096C7), Color.Transparent),
                center = Offset(handX, handY),
                radius = orbRad
            ),
            center = Offset(handX, handY),
            radius = orbRad
        )
    }
}

private fun DrawScope.drawSasukeBody(
    f: FighterState,
    sx: Float, sy: Float, hipY: Float, shoulderY: Float, headY: Float,
    dir: Float, lean: Float, legCycle: Float, s: Float,
    flash: Boolean, alpha: Float, skin: Color, outline: Color
) {
    val tunic = if (flash) Color.White else Color(0xFFEAEAF4)
    val darkBlue = if (flash) Color.White else Color(0xFF1B1E3D)
    val ropePurple = if (flash) Color.White else Color(0xFF7B2CBF)
    val hairDark = if (flash) Color.White else Color(0xFF111324)

    drawLimbs(sx, sy, hipY, legCycle, s, darkBlue.copy(alpha = alpha), Color(0xFF14111D).copy(alpha = alpha))

    // High-collar Uchiha tunic + blue waist cloth + purple shimenawa rope
    drawRoundRect(
        color = tunic.copy(alpha = alpha),
        topLeft = Offset(sx - 16f * s + lean * 0.4f, shoulderY),
        size = Size(32f * s, 40f * s),
        cornerRadius = CornerRadius(8f, 8f)
    )
    // High popped collar
    drawRect(
        color = tunic.copy(alpha = alpha),
        topLeft = Offset(sx - 14f * s + lean * 0.4f, shoulderY - 9f * s),
        size = Size(28f * s, 11f * s)
    )
    // Waist apron & thick purple rope belt
    drawRect(
        color = darkBlue.copy(alpha = alpha),
        topLeft = Offset(sx - 17f * s + lean * 0.4f, hipY - 10f * s),
        size = Size(34f * s, 20f * s)
    )
    drawLine(
        color = ropePurple.copy(alpha = alpha),
        start = Offset(sx - 18f * s + lean * 0.4f, hipY - 8f * s),
        end = Offset(sx + 18f * s + lean * 0.4f, hipY - 8f * s),
        strokeWidth = 6.5f * s,
        cap = StrokeCap.Round
    )

    // Head + spiky raven Uchiha hair
    val hx = sx + lean * 0.65f
    drawCircle(color = skin.copy(alpha = alpha), center = Offset(hx, headY), radius = 16f * s)
    val hair = Path().apply {
        moveTo(hx - 17f * s, headY - 2f * s)
        lineTo(hx - 24f * s, headY - 16f * s)
        lineTo(hx - 10f * s, headY - 25f * s)
        lineTo(hx + 2f * s, headY - 22f * s)
        lineTo(hx + 16f * s, headY - 28f * s)
        lineTo(hx + 14f * s, headY - 6f * s)
        lineTo(hx + dir * 13f * s, headY + 3f * s) // framing bang
        close()
    }
    drawPath(hair, hairDark.copy(alpha = alpha))

    // Crimson Sharingan eye
    drawCircle(
        color = Color(0xFFE63946).copy(alpha = alpha),
        center = Offset(hx + dir * 7f * s, headY - 1f * s),
        radius = 3.2f * s
    )

    // Arm + Kusanagi sword OR crackling Chidori
    val armExt = if (f.actionState in setOf(
            FighterActionState.ATTACK_1, FighterActionState.ATTACK_2, FighterActionState.ATTACK_3,
            FighterActionState.SPECIAL, FighterActionState.ULTIMATE
        )
    ) 38f else 16f
    val handX = sx + lean * 0.5f + dir * armExt * s
    val handY = shoulderY + 17f * s
    drawLine(
        color = skin.copy(alpha = alpha),
        start = Offset(sx + lean * 0.5f, shoulderY + 10f * s),
        end = Offset(handX, handY),
        strokeWidth = 8.5f * s,
        cap = StrokeCap.Round
    )
    if (f.actionState == FighterActionState.SPECIAL || f.actionState == FighterActionState.ULTIMATE) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, Color(0xFF4CC9F0), Color(0xFF3F37C9), Color.Transparent),
                center = Offset(handX, handY),
                radius = 26f * s
            ),
            center = Offset(handX, handY),
            radius = 26f * s
        )
    } else if (f.actionState in setOf(FighterActionState.ATTACK_1, FighterActionState.ATTACK_2, FighterActionState.ATTACK_3)) {
        // Kusanagi Chokuto blade
        drawLine(
            color = Color(0xFFE5E9F0).copy(alpha = alpha),
            start = Offset(handX, handY),
            end = Offset(handX + dir * 42f * s, handY - 12f * s),
            strokeWidth = 3.8f * s,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawKakashiBody(
    f: FighterState,
    sx: Float, sy: Float, hipY: Float, shoulderY: Float, headY: Float,
    dir: Float, lean: Float, legCycle: Float, s: Float,
    flash: Boolean, alpha: Float, skin: Color, outline: Color
) {
    val navy = if (flash) Color.White else Color(0xFF1F2438)
    val joninGreen = if (flash) Color.White else Color(0xFF3A6B4C)
    val hairSilver = if (flash) Color.White else Color(0xFFD8DEE9)

    drawLimbs(sx, sy, hipY, legCycle, s, navy.copy(alpha = alpha), Color(0xFF10121A).copy(alpha = alpha))

    // Navy suit + green Jonin tactical flak vest
    drawRoundRect(
        color = navy.copy(alpha = alpha),
        topLeft = Offset(sx - 16f * s + lean * 0.4f, shoulderY),
        size = Size(32f * s, 48f * s),
        cornerRadius = CornerRadius(8f, 8f)
    )
    drawRoundRect(
        color = joninGreen.copy(alpha = alpha),
        topLeft = Offset(sx - 17f * s + lean * 0.4f, shoulderY + 2f * s),
        size = Size(34f * s, 34f * s),
        cornerRadius = CornerRadius(7f, 7f)
    )
    // Red Uzushio swirl on vest shoulder
    drawCircle(
        color = Color(0xFFE63946).copy(alpha = alpha),
        center = Offset(sx - dir * 8f * s + lean * 0.4f, shoulderY + 12f * s),
        radius = 4f * s
    )

    // Head + dark shinobi face mask + swept silver hair + tilted headband
    val hx = sx + lean * 0.65f
    drawCircle(color = skin.copy(alpha = alpha), center = Offset(hx, headY), radius = 16f * s)
    // Face mask covering lower half
    drawArc(
        color = navy.copy(alpha = alpha),
        startAngle = 0f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(hx - 16f * s, headY - 12f * s),
        size = Size(32f * s, 28f * s)
    )
    // Swept gravity-defying silver spikes
    val hair = Path().apply {
        moveTo(hx - 16f * s, headY - 5f * s)
        lineTo(hx - 24f * s, headY - 22f * s)
        lineTo(hx - 6f * s, headY - 28f * s)
        lineTo(hx + 8f * s, headY - 32f * s)
        lineTo(hx + 18f * s, headY - 20f * s)
        lineTo(hx + 14f * s, headY - 6f * s)
        close()
    }
    drawPath(hair, hairSilver.copy(alpha = alpha))

    // Tilted Konoha headband over scarred eye
    drawRect(
        color = Color(0xFF23395D).copy(alpha = alpha),
        topLeft = Offset(hx - 16f * s, headY - 9f * s),
        size = Size(32f * s, 7f * s)
    )
    if (f.actionState in setOf(FighterActionState.SPECIAL, FighterActionState.TECHNIQUE, FighterActionState.ULTIMATE) || f.isTransformed) {
        drawCircle(
            color = Color(0xFFFF0054).copy(alpha = alpha),
            center = Offset(hx + dir * 7f * s, headY - 2f * s),
            radius = 3.2f * s
        )
    }

    // Arm + Raikiri Lightning Blade
    val armExt = if (f.actionState in setOf(FighterActionState.ATTACK_1, FighterActionState.ATTACK_2, FighterActionState.ATTACK_3, FighterActionState.SPECIAL, FighterActionState.ULTIMATE)) 38f else 15f
    val handX = sx + lean * 0.5f + dir * armExt * s
    val handY = shoulderY + 17f * s
    drawLine(
        color = navy.copy(alpha = alpha),
        start = Offset(sx + lean * 0.5f, shoulderY + 10f * s),
        end = Offset(handX, handY),
        strokeWidth = 8.5f * s,
        cap = StrokeCap.Round
    )
    if (f.actionState == FighterActionState.SPECIAL || f.actionState == FighterActionState.ULTIMATE) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, Color(0xFF48CAE4), Color.Transparent),
                center = Offset(handX, handY),
                radius = 25f * s
            ),
            center = Offset(handX, handY),
            radius = 25f * s
        )
    }
}

private fun DrawScope.drawItachiBody(
    f: FighterState,
    sx: Float, sy: Float, hipY: Float, shoulderY: Float, headY: Float,
    dir: Float, lean: Float, legCycle: Float, s: Float,
    flash: Boolean, alpha: Float, skin: Color, outline: Color
) {
    val cloakBlack = if (flash) Color.White else Color(0xFF14101A)
    val crimson = if (flash) Color.White else Color(0xFFE63946)
    val hairBlack = if (flash) Color.White else Color(0xFF0B0910)

    drawLimbs(sx, sy, hipY, legCycle, s, cloakBlack.copy(alpha = alpha), Color(0xFF0A080D).copy(alpha = alpha))

    // Akatsuki long flowing cloak + crimson inner high collar
    val cloak = Path().apply {
        moveTo(sx - 18f * s + lean * 0.4f, shoulderY)
        lineTo(sx + 18f * s + lean * 0.4f, shoulderY)
        lineTo(sx + 25f * s - dir * 6f * s, sy - 10f * s)
        lineTo(sx - 25f * s - dir * 6f * s, sy - 10f * s)
        close()
    }
    drawPath(cloak, cloakBlack.copy(alpha = alpha))
    // High red-trimmed Akatsuki collar
    drawRect(
        color = crimson.copy(alpha = alpha),
        topLeft = Offset(sx - 15f * s + lean * 0.4f, shoulderY - 9f * s),
        size = Size(30f * s, 10f * s)
    )
    // Iconic Red Cloud emblem on cloak
    drawCircle(
        color = crimson.copy(alpha = alpha),
        center = Offset(sx - dir * 4f * s, shoulderY + 26f * s),
        radius = 7f * s
    )
    drawCircle(
        color = crimson.copy(alpha = alpha),
        center = Offset(sx + dir * 4f * s, shoulderY + 29f * s),
        radius = 5.5f * s
    )

    // Head + tied dark hair + framing bangs + crossed rogue headband + Mangekyo eyes
    val hx = sx + lean * 0.65f
    drawCircle(color = skin.copy(alpha = alpha), center = Offset(hx, headY), radius = 16f * s)
    // Ponytail trailing behind
    drawLine(
        color = hairBlack.copy(alpha = alpha),
        start = Offset(hx - dir * 13f * s, headY - 2f * s),
        end = Offset(hx - dir * 27f * s, headY + 14f * s),
        strokeWidth = 7f * s,
        cap = StrokeCap.Round
    )
    val hair = Path().apply {
        moveTo(hx - 16f * s, headY - 3f * s)
        lineTo(hx - 12f * s, headY - 19f * s)
        lineTo(hx + 12f * s, headY - 19f * s)
        lineTo(hx + 16f * s, headY - 2f * s)
        lineTo(hx + dir * 11f * s, headY + 8f * s)
        close()
    }
    drawPath(hair, hairBlack.copy(alpha = alpha))

    // Rogue headband with slash scratch
    drawRect(
        color = Color(0xFF23395D).copy(alpha = alpha),
        topLeft = Offset(hx - 16f * s, headY - 9f * s),
        size = Size(32f * s, 6f * s)
    )
    drawLine(
        color = Color(0xFFE0E1DD).copy(alpha = alpha),
        start = Offset(hx + dir * 2f * s - 5f * s, headY - 6f * s),
        end = Offset(hx + dir * 2f * s + 5f * s, headY - 6f * s),
        strokeWidth = 2f * s
    )

    // Mangekyo Sharingan eye
    drawCircle(
        color = Color(0xFFFF0054).copy(alpha = alpha),
        center = Offset(hx + dir * 7f * s, headY - 1f * s),
        radius = 3.4f * s
    )

    // Arm extended from Akatsuki cloak
    val armExt = if (f.actionState in setOf(FighterActionState.ATTACK_1, FighterActionState.ATTACK_2, FighterActionState.ATTACK_3, FighterActionState.SPECIAL, FighterActionState.TECHNIQUE, FighterActionState.ULTIMATE)) 34f else 13f
    val handX = sx + lean * 0.5f + dir * armExt * s
    val handY = shoulderY + 18f * s
    drawLine(
        color = cloakBlack.copy(alpha = alpha),
        start = Offset(sx + lean * 0.5f, shoulderY + 12f * s),
        end = Offset(handX, handY),
        strokeWidth = 9f * s,
        cap = StrokeCap.Round
    )
    if (f.actionState == FighterActionState.SPECIAL || f.actionState == FighterActionState.TECHNIQUE) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.Black, Color(0xFFE63946), Color.Transparent),
                center = Offset(handX, handY),
                radius = 20f * s
            ),
            center = Offset(handX, handY),
            radius = 20f * s
        )
    }
}

private fun DrawScope.drawLimbs(
    sx: Float, sy: Float, hipY: Float, legCycle: Float, s: Float,
    pantsColor: Color, sandalColor: Color
) {
    drawLine(
        color = pantsColor,
        start = Offset(sx - 6f * s, hipY),
        end = Offset(sx - legCycle * s, sy - 4f * s),
        strokeWidth = 11f * s,
        cap = StrokeCap.Round
    )
    drawLine(
        color = pantsColor,
        start = Offset(sx + 6f * s, hipY),
        end = Offset(sx + legCycle * s, sy - 4f * s),
        strokeWidth = 11f * s,
        cap = StrokeCap.Round
    )
    drawCircle(color = sandalColor, center = Offset(sx - legCycle * s, sy - 3f * s), radius = 5.5f * s)
    drawCircle(color = sandalColor, center = Offset(sx + legCycle * s, sy - 3f * s), radius = 5.5f * s)
}
