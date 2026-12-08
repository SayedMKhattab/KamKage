package com.example.ui.arena

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.data.ArenaBiome
import com.example.data.CustomSpriteRepository
import com.example.data.EnemyBehaviorType
import com.example.engine.CombatEngine
import com.example.engine.FighterActionState
import com.example.engine.FighterState
import com.example.engine.LightningArc
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun BattleArenaCanvas(
    engine: CombatEngine,
    biome: ArenaBiome,
    frameTick: Long,
    customSpriteRepository: CustomSpriteRepository? = null,
    modifier: Modifier = Modifier
) {
    val graphics = rememberArenaGraphicBundle(customSpriteRepository)
    val textPaint = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        @Suppress("UNUSED_VARIABLE")
        val tick = frameTick

        val w = size.width
        val h = size.height
        val groundScreenY = h * 0.78f

        val shakeX = if (engine.screenShake > 0f) (Random.nextFloat() - 0.5f) * engine.screenShake else 0f
        val shakeY = if (engine.screenShake > 0f) (Random.nextFloat() - 0.5f) * engine.screenShake else 0f

        val worldOffsetX = (w * 0.5f) - engine.cameraX + shakeX
        val worldOffsetY = groundScreenY + shakeY

        // 1. Detailed Anime Battle Environment + Atmospheric Lighting
        drawDetailedAnimeEnvironment(
            biome = biome,
            graphics = graphics,
            cameraX = engine.cameraX,
            arenaWidth = engine.arenaWidth,
            worldOffsetX = worldOffsetX,
            animTime = engine.player.animTime,
            w = w,
            h = h,
            groundY = groundScreenY
        )

        // Ultimate cinematic dark vignette + speed rays
        if (engine.ultimateFlashTimer > 0f) {
            drawUltimateBackdrop(engine.ultimateFlashTimer, engine.player.x + worldOffsetX, engine.player.y + worldOffsetY - 60f, w, h)
        }

        // 2. Boss Meteor Seal Hazards & Amaterasu Black Flame Burn Zones
        engine.hazards.forEach { hz ->
            val sx = hz.x + worldOffsetX
            val progress = 1f - (hz.timer / hz.maxTimer).coerceIn(0f, 1f)
            drawOval(
                color = Color(0xFFFF0054).copy(alpha = 0.25f + progress * 0.45f),
                topLeft = Offset(sx - hz.radius, worldOffsetY - 14f),
                size = Size(hz.radius * 2f, 28f)
            )
            drawOval(
                color = Color(0xFFFFD166),
                topLeft = Offset(sx - hz.radius * progress, worldOffsetY - 14f * progress),
                size = Size(hz.radius * 2f * progress, 28f * progress),
                style = Stroke(width = 3f)
            )
            val meteorY = worldOffsetY - (1f - progress) * 440f - 25f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, Color(0xFFFF4D00), Color(0xFFFF0054), Color.Transparent),
                    center = Offset(sx, meteorY),
                    radius = 56f
                ),
                center = Offset(sx, meteorY),
                radius = 56f
            )
        }

        engine.burnZones.forEach { bz ->
            val sx = bz.x + worldOffsetX
            val sy = bz.y + worldOffsetY
            val lifeAlpha = (bz.life / bz.maxLife).coerceIn(0.25f, 1f)
            drawOval(
                color = Color.Black.copy(alpha = 0.78f * lifeAlpha),
                topLeft = Offset(sx - bz.radius, sy - 14f),
                size = Size(bz.radius * 2f, 28f)
            )
            drawOval(
                color = Color(0xFFE63946).copy(alpha = 0.65f * lifeAlpha),
                topLeft = Offset(sx - bz.radius * 0.9f, sy - 12f),
                size = Size(bz.radius * 1.8f, 24f),
                style = Stroke(width = 3.5f)
            )
            for (k in -2..2) {
                val fx = sx + k * (bz.radius * 0.35f)
                val fh = 32f + abs(sin(bz.life * 15f + k)) * 26f
                drawOval(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFE63946).copy(alpha = 0.85f * lifeAlpha), Color.Black)
                    ),
                    topLeft = Offset(fx - 10f, sy - fh),
                    size = Size(20f, fh)
                )
            }
        }

        // Compute responsive character render height so fighters look bold and crisp across phones & tablets
        val baseFighterH = (h * 0.25f).coerceIn(158f, 270f)
        val bossFighterH = (h * 0.295f).coerceIn(186f, 316f)

        // 3. Dodge Afterimages
        engine.afterImages.forEach { img ->
            val alpha = (img.life / 0.3f).coerceIn(0f, 1f) * 0.45f
            val customSprite = graphics.customSpriteFor(img.characterId, img.actionState)
            val sprite = customSprite ?: graphics.spriteForCharacter(img.characterId, img.actionState)
            if (sprite != null) {
                val comp = spriteHeightCompensation(img.characterId, isCustom = customSprite != null)
                val normScale = (baseFighterH / sprite.height.coerceAtLeast(1)) * comp
                drawSpriteFrame(
                    bitmap = sprite,
                    sx = img.x + worldOffsetX,
                    sy = img.y + worldOffsetY,
                    facingRight = img.facingRight,
                    scaleFactor = normScale,
                    alpha = alpha,
                    tintColor = img.color,
                    rotationDeg = 0f
                )
            } else {
                val ghostFighter = FighterState(
                    isPlayer = true,
                    name = "",
                    characterId = img.characterId,
                    x = img.x,
                    y = img.y,
                    facingRight = img.facingRight,
                    hp = 10f,
                    maxHp = 10f,
                    chakra = 0f,
                    maxChakra = 10f,
                    attack = 0f,
                    defense = 0f,
                    moveSpeed = 300f,
                    bodyColor = img.color,
                    accentColor = img.color,
                    actionState = img.actionState,
                    animTime = 0.3f - img.life,
                    stateTimer = 0.08f,
                    stateDuration = 0.25f
                )
                drawDetailedAnimeShinobi(
                    f = ghostFighter,
                    offsetX = worldOffsetX,
                    offsetY = worldOffsetY,
                    alpha = alpha,
                    scaleMult = (baseFighterH / 118f) * 0.92f
                )
            }
        }

        // 4. Shadow Clones
        engine.clones.forEach { clone ->
            val cloneFighter = FighterState(
                isPlayer = true,
                name = "Shadow Clone",
                characterId = clone.characterId,
                x = clone.x,
                y = clone.y,
                facingRight = clone.facingRight,
                hp = 10f,
                maxHp = 10f,
                chakra = 0f,
                maxChakra = 10f,
                attack = clone.damage,
                defense = 0f,
                moveSpeed = 300f,
                bodyColor = Color(0xFFFF7A00),
                accentColor = Color(0xFF4CC9F0),
                actionState = FighterActionState.ATTACK_1,
                animTime = clone.maxLife - clone.life
            )
            drawPlayableCharacter(cloneFighter, graphics, worldOffsetX, worldOffsetY, baseFighterH, bossFighterH, alpha = 0.78f)
        }

        // 5. Fighters: All Enemies, Squad Allies, Co-op Ally (if present), and Player 1
        if (engine.isPvpMode) {
            drawPlayableCharacter(engine.enemy, graphics, worldOffsetX, worldOffsetY, baseFighterH, bossFighterH)
        } else {
            engine.enemies.forEach { eFighter ->
                drawEnemyFighter(eFighter, graphics, worldOffsetX, worldOffsetY, baseFighterH, bossFighterH)
                if (engine.enemies.size > 1 && eFighter.hp > 0f) {
                    drawMiniHpBar(
                        f = eFighter,
                        offsetX = worldOffsetX,
                        offsetY = worldOffsetY,
                        heightPx = if (eFighter.isBoss) bossFighterH else baseFighterH,
                        barColor = if (eFighter.isBoss) Color(0xFFFF1744) else Color(0xFFE63946)
                    )
                }
            }
        }
        engine.squadAllies.forEach { saFighter ->
            drawPlayableCharacter(saFighter, graphics, worldOffsetX, worldOffsetY, baseFighterH * 0.92f, bossFighterH * 0.92f)
            if (saFighter.hp > 0f) {
                drawMiniHpBar(
                    f = saFighter,
                    offsetX = worldOffsetX,
                    offsetY = worldOffsetY,
                    heightPx = baseFighterH * 0.92f,
                    barColor = Color(0xFF4CC9F0)
                )
            }
        }
        engine.ally?.let { allyFighter ->
            drawPlayableCharacter(allyFighter, graphics, worldOffsetX, worldOffsetY, baseFighterH, bossFighterH)
        }
        drawPlayableCharacter(engine.player, graphics, worldOffsetX, worldOffsetY, baseFighterH, bossFighterH)

        // 6. Chakra Slash Arcs & Fire/Impact Slashes
        engine.slashArcs.forEach { arc ->
            val alpha = (arc.life / arc.maxLife).coerceIn(0f, 1f)
            val cx = arc.x + worldOffsetX
            val cy = arc.y + worldOffsetY
            val startAngle = if (arc.facingRight) -70f else 110f
            // Outer fire/chakra glow arc
            drawArc(
                color = arc.color.copy(alpha = alpha * 0.45f),
                startAngle = startAngle,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx - arc.radius * 1.12f, cy - arc.radius * 1.12f),
                size = Size(arc.radius * 2.24f, arc.radius * 2.24f),
                style = Stroke(width = 24f * alpha, cap = StrokeCap.Round)
            )
            // Razor white-hot blade arc
            drawArc(
                color = Color.White.copy(alpha = alpha * 0.92f),
                startAngle = startAngle + 8f,
                sweepAngle = 124f,
                useCenter = false,
                topLeft = Offset(cx - arc.radius, cy - arc.radius),
                size = Size(arc.radius * 2f, arc.radius * 2f),
                style = Stroke(width = 8f * alpha, cap = StrokeCap.Round)
            )
        }

        // 6. Fire / Chakra Projectiles
        engine.projectiles.forEach { p ->
            val px = p.x + worldOffsetX
            val py = p.y + worldOffsetY
            val dir = if (p.vx >= 0f) 1f else -1f
            // Flame/chakra tail
            val tailPath = Path().apply {
                moveTo(px, py - p.radius * 0.85f)
                lineTo(px - dir * p.radius * 2.7f, py + sin(p.life * 32f) * 6f)
                lineTo(px, py + p.radius * 0.85f)
                close()
            }
            drawPath(
                path = tailPath,
                brush = Brush.horizontalGradient(
                    colors = if (dir > 0f) listOf(Color.Transparent, p.color.copy(alpha = 0.85f))
                    else listOf(p.color.copy(alpha = 0.85f), Color.Transparent),
                    startX = px - dir * p.radius * 2.7f,
                    endX = px
                )
            )
            // Outer fireball aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, p.coreColor, p.color, Color.Transparent),
                    center = Offset(px, py),
                    radius = p.radius * 2.15f
                ),
                center = Offset(px, py),
                radius = p.radius * 2.15f
            )
            // Spinning shuriken / chakra cross core
            val rot = p.life * 14f
            for (k in 0 until 2) {
                val a = rot + k * (PI.toFloat() / 2f)
                drawLine(
                    color = Color.White.copy(alpha = 0.9f),
                    start = Offset(px + cos(a) * p.radius * 0.7f, py + sin(a) * p.radius * 0.7f),
                    end = Offset(px - cos(a) * p.radius * 0.7f, py - sin(a) * p.radius * 0.7f),
                    strokeWidth = 3.5f,
                    cap = StrokeCap.Round
                )
            }
        }

        // 7. Explosion Shockwave Rings & Impact Flashes
        engine.explosionRings.forEach { ex ->
            val progress = 1f - (ex.life / ex.maxLife).coerceIn(0f, 1f)
            val alpha = (ex.life / ex.maxLife).coerceIn(0f, 1f)
            val cx = ex.x + worldOffsetX
            val cy = ex.y + worldOffsetY
            val rad = ex.maxRadius * (0.25f + 0.75f * progress)

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = alpha * 0.65f), ex.color.copy(alpha = alpha * 0.45f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = rad
                ),
                center = Offset(cx, cy),
                radius = rad
            )
            drawCircle(
                color = ex.color.copy(alpha = alpha * 0.9f),
                center = Offset(cx, cy),
                radius = rad,
                style = Stroke(width = 6f * alpha)
            )
            // Cross impact flash
            if (progress < 0.45f) {
                val star = rad * 0.75f
                drawLine(Color.White.copy(alpha = alpha), Offset(cx - star, cy - star * 0.35f), Offset(cx + star, cy + star * 0.35f), strokeWidth = 4f * alpha)
                drawLine(Color.White.copy(alpha = alpha), Offset(cx - star * 0.35f, cy + star), Offset(cx + star * 0.35f, cy - star), strokeWidth = 4f * alpha)
            }
        }

        // 8. Jagged Anime Lightning Bolts
        engine.lightningArcs.forEach { bolt ->
            drawLightningBolt(bolt, worldOffsetX, worldOffsetY)
        }

        // 9. Embers & Chakra Particles
        engine.particles.forEach { pt ->
            val alpha = (pt.life / pt.maxLife).coerceIn(0f, 1f)
            drawCircle(
                color = pt.color.copy(alpha = alpha),
                center = Offset(pt.x + worldOffsetX, pt.y + worldOffsetY),
                radius = pt.size * alpha
            )
        }

        // 10. Floating Combat Numbers
        engine.floatingTexts.forEach { ft ->
            val alpha = ((ft.life / 0.85f).coerceIn(0f, 1f) * 255).toInt()
            textPaint.color = ft.color.toArgb()
            textPaint.alpha = alpha
            textPaint.textSize = if (ft.isLarge) 42f else 32f
            drawContext.canvas.nativeCanvas.drawText(
                ft.text,
                ft.x + worldOffsetX,
                ft.y + worldOffsetY,
                textPaint
            )
        }
    }
}

private fun DrawScope.drawDetailedAnimeEnvironment(
    biome: ArenaBiome,
    graphics: ArenaGraphicBundle,
    cameraX: Float,
    arenaWidth: Float,
    worldOffsetX: Float,
    animTime: Float,
    w: Float,
    h: Float,
    groundY: Float
) {
    val bgBitmap = when (biome) {
        ArenaBiome.BLOOD_WATCHTOWER, ArenaBiome.CURSED_BRIDGE -> graphics.watchtowerBg
        ArenaBiome.CRIMSON_SHRINE, ArenaBiome.ECLIPSE_SUMMIT -> graphics.eclipseBg
    }

    // Parallax pan across the 16:9 illustration so camera tracking feels alive without edge gaps
    val aspect = bgBitmap.width.toFloat() / bgBitmap.height.toFloat()
    val drawH = h
    val drawW = maxOf(w * 1.25f, drawH * aspect)
    val camFrac = ((cameraX - 320f) / (arenaWidth - 640f).coerceAtLeast(1f)).coerceIn(0f, 1f)
    val panX = -(drawW - w) * camFrac

    drawImage(
        image = bgBitmap,
        srcOffset = IntOffset.Zero,
        srcSize = IntSize(bgBitmap.width, bgBitmap.height),
        dstOffset = IntOffset(panX.roundToInt(), 0),
        dstSize = IntSize(drawW.roundToInt(), drawH.roundToInt())
    )

    // Biome tint & atmospheric contrast scrim
    val atmosphereTint = when (biome) {
        ArenaBiome.BLOOD_WATCHTOWER -> Color(0x2210041C)
        ArenaBiome.CURSED_BRIDGE -> Color(0x443C096C)
        ArenaBiome.CRIMSON_SHRINE -> Color(0x38590D22)
        ArenaBiome.ECLIPSE_SUMMIT -> Color(0x281B0524)
    }
    drawRect(color = atmosphereTint, size = Size(w, h))

    // Animated distant lightning flicker on Eclipse Summit & Crimson Shrine
    if (biome == ArenaBiome.ECLIPSE_SUMMIT || biome == ArenaBiome.CRIMSON_SHRINE) {
        val pulse = sin(animTime * 7.3f) * sin(animTime * 2.1f)
        if (pulse > 0.88f) {
            drawRect(
                color = Color(0xFFC77DFF).copy(alpha = (pulse - 0.88f) * 2.0f),
                size = Size(w, groundY)
            )
        }
    }

    // Animated drifting chakra mist band along the floor
    val mistShift = (animTime * 45f) % w
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.Transparent, Color(0x389D4EDD), Color(0x5512081B)),
            startY = groundY - 56f,
            endY = h
        ),
        topLeft = Offset(0f, groundY - 56f),
        size = Size(w, h - groundY + 56f)
    )

    // Floating animated atmospheric embers / spirit wisps
    val emberColor = when (biome) {
        ArenaBiome.CURSED_BRIDGE -> Color(0xFFC77DFF)
        else -> Color(0xFFFF6B6B)
    }
    for (i in 0 until 14) {
        val px = ((i * 173f + animTime * (28f + (i % 4) * 12f) + mistShift * 0.2f) % (w + 40f)) - 20f
        val py = groundY - ((animTime * (34f + (i % 5) * 9f) + i * 67f) % (h * 0.7f))
        val alpha = 0.25f + 0.35f * abs(sin(animTime * 2.5f + i))
        drawCircle(
            color = emberColor.copy(alpha = alpha),
            center = Offset(px, py),
            radius = 2.2f + (i % 3)
        )
    }

    // Subtle arena boundary energy markers
    for (boundX in listOf(30f, arenaWidth - 30f)) {
        val bx = boundX + worldOffsetX
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color.Transparent, Color(0x88E63946)),
                startY = groundY - 160f,
                endY = groundY
            ),
            topLeft = Offset(bx - 4f, groundY - 160f),
            size = Size(8f, 160f)
        )
    }
}

private fun DrawScope.drawUltimateBackdrop(
    timer: Float,
    centerX: Float,
    centerY: Float,
    w: Float,
    h: Float
) {
    val alpha = (timer * 1.15f).coerceAtMost(0.62f)
    drawRect(
        color = Color(0xFF0C0216).copy(alpha = alpha),
        size = Size(w, h)
    )
    // Radial anime speed-lines around caster
    for (i in 0 until 16) {
        val angle = (i * (2f * PI.toFloat() / 16f)) + timer * 2f
        val innerR = 90f
        val outerR = maxOf(w, h)
        drawLine(
            color = Color(0xFF9D4EDD).copy(alpha = alpha * 0.65f),
            start = Offset(centerX + cos(angle) * innerR, centerY + sin(angle) * innerR),
            end = Offset(centerX + cos(angle) * outerR, centerY + sin(angle) * outerR),
            strokeWidth = 3.5f
        )
    }
}

private fun spriteHeightCompensation(characterId: String, isCustom: Boolean): Float = when {
    isCustom -> 1.0f
    characterId == "kaelen" -> 1.36f
    characterId == "enemy_anbu" -> 1.72f
    else -> 1.08f
}

private fun DrawScope.drawPlayableCharacter(
    f: FighterState,
    graphics: ArenaGraphicBundle,
    offsetX: Float,
    offsetY: Float,
    baseFighterH: Float,
    bossFighterH: Float,
    alpha: Float = 1f
) {
    val targetH = if (f.isBoss) bossFighterH else baseFighterH
    val renderScale = targetH / 118f
    val customOverride = graphics.customSpriteFor(f.characterId, f.actionState)
    val spriteBitmap = customOverride
        ?: graphics.spriteForCharacter(f.characterId, f.actionState, abs(f.vx), f.moveSpeed)

    val sx = f.x + offsetX
    val sy = f.y + offsetY
    val dir = if (f.facingRight) 1f else -1f

    val bijuuBitmap = graphics.spriteForBijuu(f.bijuuId)
    if (f.hp > 0f && bijuuBitmap != null) {
        drawBijuuCompanion(
            bitmap = bijuuBitmap,
            fighterX = sx,
            fighterY = f.y,
            groundY = offsetY,
            facingRight = f.facingRight,
            animTime = f.animTime,
            targetH = targetH,
            beastColor = f.bijuuColor ?: f.accentColor,
            blastReady = f.bijuuBombCooldown < 0.55f,
            alpha = alpha * 0.96f
        )
    } else if (f.bijuuTails > 0 && f.hp > 0f) {
        drawBijuuTailsAndAura(
            sx = sx,
            sy = sy,
            animTime = f.animTime,
            facingRight = f.facingRight,
            tails = f.bijuuTails,
            beastColor = f.bijuuColor ?: f.accentColor,
            scale = renderScale * 0.95f
        )
    }

    if (spriteBitmap != null) {
        drawGroundShadow(sx, offsetY, f.y, renderScale * 0.92f)

        if (f.isTransformed) {
            drawChakraAura(sx, sy, f.animTime, f.accentColor, f.bodyColor, renderScale * 0.95f)
        } else if (f.actionState in setOf(FighterActionState.SPECIAL, FighterActionState.TECHNIQUE, FighterActionState.ULTIMATE)) {
            drawChakraAura(sx, sy, f.animTime, f.bodyColor, Color(0xFFFFD166), renderScale * 0.88f)
        }

        val (scaleX, scaleY, bobY, rotDeg) = computeMotionTransform(f, dir)
        val tint = if (f.hitFlashTimer > 0f) Color.White else null
        val heightCompensation = spriteHeightCompensation(f.characterId, isCustom = customOverride != null)
        val normScale = (targetH / spriteBitmap.height.coerceAtLeast(1)) * heightCompensation

        drawSpriteFrame(
            bitmap = spriteBitmap,
            sx = sx,
            sy = sy + bobY,
            facingRight = f.facingRight,
            scaleFactor = normScale,
            scaleXMult = scaleX,
            scaleYMult = scaleY,
            alpha = (if (f.invulnTimer > 0f && f.actionState != FighterActionState.DODGE) 0.72f else 1f) * alpha,
            tintColor = tint,
            rotationDeg = rotDeg
        )

        drawDefensiveOverlays(f, sx, sy, dir, renderScale * 0.92f)
    } else {
        drawDetailedAnimeShinobi(
            f = f,
            offsetX = offsetX,
            offsetY = offsetY,
            alpha = (if (f.invulnTimer > 0f && f.actionState != FighterActionState.DODGE) 0.72f else 1f) * alpha,
            scaleMult = renderScale * 0.92f
        )
        drawDefensiveOverlays(f, sx, sy, dir, renderScale * 0.92f)
    }
}

private fun DrawScope.drawBijuuCompanion(
    bitmap: ImageBitmap,
    fighterX: Float,
    fighterY: Float,
    groundY: Float,
    facingRight: Boolean,
    animTime: Float,
    targetH: Float,
    beastColor: Color,
    blastReady: Boolean,
    alpha: Float
) {
    val dir = if (facingRight) 1f else -1f
    val bijuuH = targetH * 0.86f
    val scaleFactor = bijuuH / bitmap.height.coerceAtLeast(1)
    val bijuuX = fighterX - dir * (targetH * 0.60f)
    val floatY = sin(animTime * 3.2f) * 5f
    val bijuuSy = groundY + fighterY * 0.45f - 6f + floatY

    // Soft chakra shadow under companion
    drawOval(
        color = Color.Black.copy(alpha = 0.36f * alpha),
        topLeft = Offset(bijuuX - bijuuH * 0.42f, groundY - 8f),
        size = Size(bijuuH * 0.84f, 15f)
    )

    // Subtle glowing aura halo when attacking / ready to fire Bijuu bomb
    val glowAlpha = if (blastReady) 0.48f else 0.22f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(beastColor.copy(alpha = glowAlpha * alpha), Color.Transparent),
            center = Offset(bijuuX, bijuuSy - bijuuH * 0.45f),
            radius = bijuuH * 0.75f
        ),
        center = Offset(bijuuX, bijuuSy - bijuuH * 0.45f),
        radius = bijuuH * 0.75f
    )

    val breath = 1f + sin(animTime * 4.0f) * 0.025f
    drawSpriteFrame(
        bitmap = bitmap,
        sx = bijuuX,
        sy = bijuuSy,
        facingRight = facingRight,
        scaleFactor = scaleFactor,
        scaleXMult = breath,
        scaleYMult = 2f - breath,
        alpha = alpha,
        tintColor = null,
        rotationDeg = 0f
    )
}

private fun DrawScope.drawEnemyFighter(
    f: FighterState,
    graphics: ArenaGraphicBundle,
    offsetX: Float,
    offsetY: Float,
    baseFighterH: Float,
    bossFighterH: Float
) {
    val sx = f.x + offsetX
    val sy = f.y + offsetY
    val dir = if (f.facingRight) 1f else -1f
    val targetH = if (f.isBoss) bossFighterH else baseFighterH
    val renderScale = targetH / 118f

    val customOverride = graphics.customSpriteFor(f.characterId, f.actionState)
    val enemyBitmap = customOverride
        ?: graphics.spriteForCharacter(f.characterId, f.actionState, abs(f.vx), f.moveSpeed)
        ?: if (f.behaviorType == EnemyBehaviorType.ANBU_RUSHER) graphics.anbuSprites.spriteFor(f.actionState) else null

    if (enemyBitmap != null) {
        drawGroundShadow(sx, offsetY, f.y, renderScale * (if (f.isBoss) 1.05f else 0.92f))
        if (f.bossPhase == 2) {
            drawChakraAura(sx, sy, f.animTime, Color(0xFFFF0054), f.accentColor, renderScale * 1.0f)
        } else if (f.actionState in setOf(FighterActionState.SPECIAL, FighterActionState.ULTIMATE)) {
            drawChakraAura(sx, sy, f.animTime, f.bodyColor, f.accentColor, renderScale * 0.85f)
        }
        val (scaleX, scaleY, bobY, rotDeg) = computeMotionTransform(f, dir)
        val tint = if (f.hitFlashTimer > 0f) Color.White else null
        val heightCompensation = spriteHeightCompensation(
            characterId = if (customOverride == null && graphics.spriteForCharacter(f.characterId, f.actionState) == null) "enemy_anbu" else f.characterId,
            isCustom = customOverride != null
        )
        val normScale = (targetH / enemyBitmap.height.coerceAtLeast(1)) * heightCompensation

        drawSpriteFrame(
            bitmap = enemyBitmap,
            sx = sx,
            sy = sy + bobY,
            facingRight = f.facingRight,
            scaleFactor = normScale,
            scaleXMult = scaleX,
            scaleYMult = scaleY,
            alpha = 1f,
            tintColor = tint,
            rotationDeg = rotDeg
        )
        drawDefensiveOverlays(f, sx, sy, dir, renderScale * (if (f.isBoss) 1.02f else 0.92f))
        return
    }

    if (f.characterId != "enemy_anbu") {
        if (f.bossPhase == 2) {
            drawChakraAura(sx, sy, f.animTime, Color(0xFFFF0054), f.accentColor, renderScale * 1.0f)
        }
        drawDetailedAnimeShinobi(
            f = f,
            offsetX = offsetX,
            offsetY = offsetY,
            alpha = 1f,
            scaleMult = renderScale * (if (f.isBoss) 0.95f else 0.92f)
        )
        drawDefensiveOverlays(f, sx, sy, dir, renderScale * (if (f.isBoss) 1.02f else 0.92f))
        return
    }

    drawProceduralNinja(f, offsetX, offsetY, renderScale)
}

private fun computeMotionTransform(f: FighterState, dir: Float): MotionTransform {
    return when (f.actionState) {
        FighterActionState.IDLE -> {
            val breath = sin(f.animTime * 4.5f) * 0.025f
            MotionTransform(1f - breath * 0.4f, 1f + breath, 0f, 0f)
        }
        FighterActionState.RUN -> {
            val bounce = abs(sin(f.animTime * 15f)) * -7f
            MotionTransform(1.03f, 0.97f, bounce, dir * 5f)
        }
        FighterActionState.JUMP -> {
            MotionTransform(0.96f, 1.04f, 0f, dir * -4f)
        }
        FighterActionState.ATTACK_1, FighterActionState.ATTACK_2, FighterActionState.ATTACK_3 -> {
            val lunge = sin((f.stateTimer / f.stateDuration.coerceAtLeast(0.01f)) * PI.toFloat())
            MotionTransform(1f + lunge * 0.08f, 1f - lunge * 0.04f, 0f, dir * lunge * 6f)
        }
        FighterActionState.SPECIAL, FighterActionState.ULTIMATE -> {
            MotionTransform(1.06f, 0.98f, -4f, dir * 4f)
        }
        FighterActionState.HITSTUN -> {
            MotionTransform(0.95f, 1.04f, 0f, -dir * 9f)
        }
        FighterActionState.VICTORY -> {
            val pulse = abs(sin(f.animTime * 5f)) * 0.03f
            MotionTransform(1f + pulse, 1f + pulse, 0f, 0f)
        }
        else -> MotionTransform(1f, 1f, 0f, 0f)
    }
}

private data class MotionTransform(
    val scaleX: Float,
    val scaleY: Float,
    val bobY: Float,
    val rotDeg: Float
)

private fun DrawScope.drawSpriteFrame(
    bitmap: ImageBitmap,
    sx: Float,
    sy: Float,
    facingRight: Boolean,
    scaleFactor: Float,
    scaleXMult: Float = 1f,
    scaleYMult: Float = 1f,
    alpha: Float = 1f,
    tintColor: Color? = null,
    rotationDeg: Float = 0f
) {
    val drawW = bitmap.width * scaleFactor
    val drawH = bitmap.height * scaleFactor
    val flipX = if (facingRight) 1f else -1f
    val dstLeft = (sx - drawW * 0.5f).roundToInt()
    val dstTop = (sy - drawH + 4f).roundToInt()

    withTransform({
        scale(
            scaleX = flipX * scaleXMult,
            scaleY = scaleYMult,
            pivot = Offset(sx, sy)
        )
        if (rotationDeg != 0f) {
            rotate(degrees = rotationDeg * flipX, pivot = Offset(sx, sy - drawH * 0.45f))
        }
    }) {
        drawImage(
            image = bitmap,
            srcOffset = IntOffset.Zero,
            srcSize = IntSize(bitmap.width, bitmap.height),
            dstOffset = IntOffset(dstLeft, dstTop),
            dstSize = IntSize(drawW.roundToInt(), drawH.roundToInt()),
            alpha = alpha,
            colorFilter = tintColor?.let { ColorFilter.tint(it, BlendMode.SrcAtop) },
            filterQuality = FilterQuality.High
        )
    }
}

private fun DrawScope.drawGroundShadow(sx: Float, offsetY: Float, y: Float, scale: Float) {
    val shadowScale = (1f + (y / 320f)).coerceIn(0.4f, 1f)
    drawOval(
        color = Color.Black.copy(alpha = 0.50f * shadowScale),
        topLeft = Offset(sx - 44f * shadowScale * scale, offsetY - 9f),
        size = Size(88f * shadowScale * scale, 18f)
    )
}

private fun DrawScope.drawChakraAura(
    sx: Float,
    sy: Float,
    animTime: Float,
    primaryColor: Color,
    secondaryColor: Color,
    scale: Float
) {
    val pulse = 1f + 0.14f * sin(animTime * 11f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(primaryColor.copy(alpha = 0.52f), secondaryColor.copy(alpha = 0.18f), Color.Transparent),
            center = Offset(sx, sy - 74f * scale),
            radius = 96f * pulse * scale
        ),
        center = Offset(sx, sy - 74f * scale),
        radius = 96f * pulse * scale
    )
    // Orbiting chakra ring wisps
    for (i in 0 until 3) {
        val a = animTime * 6f + i * (2f * PI.toFloat() / 3f)
        val ox = sx + cos(a) * 48f * scale
        val oy = sy - 66f * scale + sin(a) * 18f
        drawCircle(
            color = secondaryColor.copy(alpha = 0.78f),
            center = Offset(ox, oy),
            radius = 5f * scale
        )
    }
}

private fun DrawScope.drawBijuuTailsAndAura(
    sx: Float,
    sy: Float,
    animTime: Float,
    facingRight: Boolean,
    tails: Int,
    beastColor: Color,
    scale: Float
) {
    val backDir = if (facingRight) -1f else 1f
    val rootX = sx + backDir * 8f * scale
    val rootY = sy - 38f * scale

    // Radiant beast cloak glow
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(beastColor.copy(alpha = 0.45f), Color.Transparent),
            center = Offset(sx, sy - 58f * scale),
            radius = 94f * scale
        ),
        center = Offset(sx, sy - 58f * scale),
        radius = 94f * scale
    )

    val count = tails.coerceIn(1, 9)
    val startSpread = -0.78f
    val endSpread = 0.55f
    for (i in 0 until count) {
        val frac = if (count == 1) 0.5f else i.toFloat() / (count - 1).toFloat()
        val baseAngle = startSpread + (endSpread - startSpread) * frac
        val sway = sin(animTime * 6.5f + i * 0.85f) * 14f * scale
        val tailLen = (68f + (i % 2) * 14f) * scale
        val midX = rootX + backDir * cos(baseAngle) * (tailLen * 0.52f)
        val midY = rootY + sin(baseAngle) * (tailLen * 0.52f) + sway * 0.5f - 14f * scale
        val tipX = rootX + backDir * cos(baseAngle) * tailLen + backDir * 10f * scale
        val tipY = rootY + sin(baseAngle) * tailLen + sway - 22f * scale

        val tailPath = Path().apply {
            moveTo(rootX, rootY)
            quadraticTo(midX, midY, tipX, tipY)
        }
        drawPath(
            path = tailPath,
            color = beastColor.copy(alpha = 0.52f),
            style = Stroke(width = 13f * scale, cap = StrokeCap.Round)
        )
        drawPath(
            path = tailPath,
            color = Color(0xFFFFF3B0).copy(alpha = 0.85f),
            style = Stroke(width = 4.5f * scale, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawMiniHpBar(
    f: FighterState,
    offsetX: Float,
    offsetY: Float,
    heightPx: Float,
    barColor: Color
) {
    val sx = f.x + offsetX
    val topY = f.y + offsetY - heightPx - 14f
    val barW = 74f
    val barH = 8f
    val frac = (f.hp / f.maxHp.coerceAtLeast(1f)).coerceIn(0f, 1f)
    drawRoundRect(
        color = Color(0xCC0D0A14),
        topLeft = Offset(sx - barW / 2f - 1.5f, topY - 1.5f),
        size = Size(barW + 3f, barH + 3f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
        color = barColor,
        topLeft = Offset(sx - barW / 2f, topY),
        size = Size(barW * frac, barH),
        cornerRadius = CornerRadius(3f, 3f)
    )
}

private fun DrawScope.drawDefensiveOverlays(
    f: FighterState,
    sx: Float,
    sy: Float,
    dir: Float,
    scale: Float
) {
    if (f.actionState == FighterActionState.BLOCK) {
        drawArc(
            color = Color(0xFF4CC9F0).copy(alpha = 0.85f),
            startAngle = if (f.facingRight) -65f else 115f,
            sweepAngle = 130f,
            useCenter = false,
            topLeft = Offset(sx - 56f * scale, sy - 135f * scale),
            size = Size(112f * scale, 125f * scale),
            style = Stroke(width = 6f, cap = StrokeCap.Round)
        )
    }

    if (f.actionState == FighterActionState.DODGE) {
        val ringAngle = (f.animTime * 18f) % (2f * PI.toFloat())
        drawCircle(
            color = Color(0xFF4CC9F0).copy(alpha = 0.65f),
            center = Offset(sx + cos(ringAngle) * 16f, sy - 70f * scale),
            radius = 34f,
            style = Stroke(width = 3.5f)
        )
    }

    if (f.isBoss && f.actionState in setOf(FighterActionState.SPECIAL, FighterActionState.ULTIMATE)) {
        drawCircle(
            color = Color(0xFFFF0054).copy(alpha = 0.55f),
            center = Offset(sx + dir * 10f, sy - 155f),
            radius = 22f,
            style = Stroke(width = 3f)
        )
    }
}

private fun DrawScope.drawLightningBolt(
    bolt: LightningArc,
    offsetX: Float,
    offsetY: Float
) {
    val alpha = (bolt.life / bolt.maxLife).coerceIn(0f, 1f)
    val rng = Random(bolt.seed + (bolt.life * 60f).toInt())
    val segments = 6
    val x0 = bolt.startX + offsetX
    val y0 = bolt.startY + offsetY
    val x1 = bolt.endX + offsetX
    val y1 = bolt.endY + offsetY

    val path = Path().apply {
        moveTo(x0, y0)
        for (i in 1 until segments) {
            val t = i.toFloat() / segments
            val jx = (rng.nextFloat() - 0.5f) * 38f
            val jy = (rng.nextFloat() - 0.5f) * 28f
            lineTo(x0 + (x1 - x0) * t + jx, y0 + (y1 - y0) * t + jy)
        }
        lineTo(x1, y1)
    }
    drawPath(path, bolt.color.copy(alpha = alpha * 0.55f), style = Stroke(width = 9f * alpha, cap = StrokeCap.Round))
    drawPath(path, Color.White.copy(alpha = alpha), style = Stroke(width = 3f * alpha, cap = StrokeCap.Round))
}

private fun DrawScope.drawProceduralNinja(
    f: FighterState,
    offsetX: Float,
    offsetY: Float,
    baseScale: Float = 1.0f
) {
    val sx = f.x + offsetX
    val sy = f.y + offsetY
    val dir = if (f.facingRight) 1f else -1f
    val scale = (if (f.isBoss) 1.12f else 0.95f) * baseScale

    drawGroundShadow(sx, offsetY, f.y, scale)

    if (f.bossPhase == 2) {
        drawChakraAura(sx, sy, f.animTime, Color(0xFFFF0054), Color(0xFF9D4EDD), scale)
    }

    val flash = f.hitFlashTimer > 0f
    val mainSuit = if (flash) Color.White else f.bodyColor
    val trimColor = if (flash) Color.White else f.accentColor

    val bob = when (f.actionState) {
        FighterActionState.IDLE -> sin(f.animTime * 5f) * 3f
        FighterActionState.RUN -> abs(sin(f.animTime * 14f)) * -6f
        FighterActionState.KO -> 28f
        else -> 0f
    }

    val lean = when (f.actionState) {
        FighterActionState.RUN -> dir * 10f
        FighterActionState.ATTACK_1, FighterActionState.ATTACK_2, FighterActionState.ATTACK_3 -> dir * 16f
        FighterActionState.DODGE -> dir * 24f
        FighterActionState.HITSTUN -> -dir * 14f
        else -> 0f
    }

    val stride = if (f.actionState == FighterActionState.RUN) sin(f.animTime * 14f) * 18f else 8f
    val hipY = sy - 38f * scale + bob
    val shoulderY = sy - 76f * scale + bob
    val headY = sy - 96f * scale + bob

    val scarfWave = sin(f.animTime * 9f) * 8f
    val scarfPath = Path().apply {
        moveTo(sx + lean * 0.5f, shoulderY + 4f)
        lineTo(sx - dir * 34f * scale, shoulderY + 10f + scarfWave)
        lineTo(sx - dir * 48f * scale, shoulderY + 20f - scarfWave * 0.6f)
        lineTo(sx - dir * 22f * scale, shoulderY + 14f)
        close()
    }
    drawPath(scarfPath, trimColor)

    drawLine(
        color = Color(0xFF15131E),
        start = Offset(sx - 6f * scale, hipY),
        end = Offset(sx - stride * scale, sy),
        strokeWidth = 11f * scale,
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color(0xFF15131E),
        start = Offset(sx + 6f * scale, hipY),
        end = Offset(sx + stride * scale, sy),
        strokeWidth = 11f * scale,
        cap = StrokeCap.Round
    )

    drawRoundRect(
        color = mainSuit,
        topLeft = Offset(sx - 16f * scale + lean * 0.5f, shoulderY),
        size = Size(32f * scale, 42f * scale),
        cornerRadius = CornerRadius(10f, 10f)
    )
    drawLine(
        color = trimColor,
        start = Offset(sx - 12f * scale + lean * 0.5f, shoulderY + 6f),
        end = Offset(sx + 12f * scale + lean * 0.5f, hipY - 4f),
        strokeWidth = 4.5f * scale
    )

    drawCircle(
        color = Color(0xFF2B2230),
        center = Offset(sx + lean * 0.65f, headY),
        radius = 15f * scale
    )
    val hairPath = Path().apply {
        moveTo(sx + lean * 0.65f - 14f * scale, headY - 4f * scale)
        lineTo(sx + lean * 0.65f - 18f * scale, headY - 19f * scale)
        lineTo(sx + lean * 0.65f - 4f * scale, headY - 14f * scale)
        lineTo(sx + lean * 0.65f + 4f * scale, headY - 23f * scale)
        lineTo(sx + lean * 0.65f + 16f * scale, headY - 15f * scale)
        lineTo(sx + lean * 0.65f + 13f * scale, headY - 3f * scale)
        close()
    }
    drawPath(hairPath, Color(0xFF0E0B14))

    drawRect(
        color = trimColor,
        topLeft = Offset(sx + lean * 0.65f - 14f * scale, headY - 8f * scale),
        size = Size(28f * scale, 5.5f * scale)
    )
    drawCircle(
        color = Color(0xFFFF0054),
        center = Offset(sx + lean * 0.65f + dir * 7f * scale, headY),
        radius = 3.2f * scale
    )

    val armExt = when (f.actionState) {
        FighterActionState.ATTACK_1, FighterActionState.ATTACK_2, FighterActionState.ATTACK_3, FighterActionState.ULTIMATE -> 34f
        FighterActionState.SPECIAL -> 26f
        else -> 14f
    }
    val handX = sx + lean * 0.5f + dir * armExt * scale
    val handY = shoulderY + 16f * scale
    drawLine(
        color = mainSuit,
        start = Offset(sx + lean * 0.5f, shoulderY + 10f * scale),
        end = Offset(handX, handY),
        strokeWidth = 8.5f * scale,
        cap = StrokeCap.Round
    )

    val bladeLen = if (f.isBoss || f.actionState == FighterActionState.ATTACK_3) 44f else 28f
    val bladeAngle = if (f.actionState in setOf(FighterActionState.ATTACK_1, FighterActionState.ATTACK_2)) 0.35f else -0.45f
    val tipX = handX + dir * cos(bladeAngle) * bladeLen * scale
    val tipY = handY + sin(bladeAngle) * bladeLen * scale
    drawLine(
        color = Color(0xFFE5E5E5),
        start = Offset(handX, handY),
        end = Offset(tipX, tipY),
        strokeWidth = 4.2f * scale,
        cap = StrokeCap.Round
    )

    drawDefensiveOverlays(f, sx, sy, dir, scale)
}
