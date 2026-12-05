package com.example.ui.arena

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.engine.FighterActionState
import com.example.engine.FighterState
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private enum class ShinobiOutfitStyle {
    TRACKSUIT,
    UCHIHA_TUNIC,
    KUNOICHI_QIPAO,
    JONIN_VEST,
    JUMPSUIT,
    AKATSUKI_CLOAK,
    SAMURAI_ARMOR,
    HOKAGE_CLOAK,
    SANNIN_HAORI,
    KAZEKAGE_ROBE
}

private enum class ShinobiWeaponStyle {
    NONE,
    KUSANAGI_BLADE,
    KUNAI,
    RAIJIN_KUNAI,
    SAMEHADA_SWORD,
    GUNBAI_FAN,
    RECEIVER_ROD
}

private enum class HeadbandStyle {
    KONOHA_BLUE,
    NONE,
    KUNOICHI_RED,
    KAKASHI_TILTED,
    ROGUE_SLASHED,
    JIRAIYA_HORNED,
    GAARA_KANJI
}

private data class ShinobiVisualProfile(
    val outfit: ShinobiOutfitStyle,
    val weapon: ShinobiWeaponStyle = ShinobiWeaponStyle.NONE,
    val headband: HeadbandStyle = HeadbandStyle.KONOHA_BLUE,
    val skinColor: Color = Color(0xFFF4C9A8),
    val primaryColor: Color,
    val secondaryColor: Color,
    val accentColor: Color,
    val pantsColor: Color,
    val hairColor: Color,
    val eyeColor: Color = Color(0xFF1D2D44),
    val hasFaceMask: Boolean = false,
    val hasWhiskers: Boolean = false,
    val hasGourd: Boolean = false,
    val hasScroll: Boolean = false,
    val hasEyeRings: Boolean = false,
    val hasThickBrows: Boolean = false
)

private fun profileForCharacter(characterId: String): ShinobiVisualProfile = when (characterId) {
    "naruto" -> ShinobiVisualProfile(
        outfit = ShinobiOutfitStyle.TRACKSUIT,
        weapon = ShinobiWeaponStyle.KUNAI,
        headband = HeadbandStyle.KONOHA_BLUE,
        primaryColor = Color(0xFFFF7A00),
        secondaryColor = Color(0xFF1A1B24),
        accentColor = Color(0xFFE63946),
        pantsColor = Color(0xFFFF7A00),
        hairColor = Color(0xFFFFD60A),
        eyeColor = Color(0xFF00B4D8),
        hasWhiskers = true
    )
    "sasuke" -> ShinobiVisualProfile(
        outfit = ShinobiOutfitStyle.UCHIHA_TUNIC,
        weapon = ShinobiWeaponStyle.KUSANAGI_BLADE,
        headband = HeadbandStyle.NONE,
        skinColor = Color(0xFFF6D5BC),
        primaryColor = Color(0xFFE2E2EE),
        secondaryColor = Color(0xFF20223E),
        accentColor = Color(0xFF7B2CBF),
        pantsColor = Color(0xFF1B1D36),
        hairColor = Color(0xFF121426),
        eyeColor = Color(0xFFE63946)
    )
    "sakura" -> ShinobiVisualProfile(
        outfit = ShinobiOutfitStyle.KUNOICHI_QIPAO,
        headband = HeadbandStyle.KUNOICHI_RED,
        skinColor = Color(0xFFF7D4BE),
        primaryColor = Color(0xFFD92B5A),
        secondaryColor = Color(0xFFE9BCCB),
        accentColor = Color(0xFF23222B),
        pantsColor = Color(0xFF1E1D26),
        hairColor = Color(0xFFFF85B3),
        eyeColor = Color(0xFF2EC4B6)
    )
    "kakashi" -> ShinobiVisualProfile(
        outfit = ShinobiOutfitStyle.JONIN_VEST,
        weapon = ShinobiWeaponStyle.KUNAI,
        headband = HeadbandStyle.KAKASHI_TILTED,
        primaryColor = Color(0xFF4F775A),
        secondaryColor = Color(0xFF1C2133),
        accentColor = Color(0xFFE63946),
        pantsColor = Color(0xFF1B2030),
        hairColor = Color(0xFFE2E7F0),
        eyeColor = Color(0xFFE63946),
        hasFaceMask = true
    )
    "rock_lee" -> ShinobiVisualProfile(
        outfit = ShinobiOutfitStyle.JUMPSUIT,
        headband = HeadbandStyle.NONE,
        primaryColor = Color(0xFF1E824C),
        secondaryColor = Color(0xFFF0932B),
        accentColor = Color(0xFFD63031),
        pantsColor = Color(0xFF197242),
        hairColor = Color(0xFF14151D),
        hasThickBrows = true
    )
    "might_guy" -> ShinobiVisualProfile(
        outfit = ShinobiOutfitStyle.JUMPSUIT,
        headband = HeadbandStyle.NONE,
        primaryColor = Color(0xFF1A7443),
        secondaryColor = Color(0xFF4F775A),
        accentColor = Color(0xFFF0932B),
        pantsColor = Color(0xFF17663B),
        hairColor = Color(0xFF15161E),
        hasThickBrows = true
    )
    "itachi" -> ShinobiVisualProfile(
        outfit = ShinobiOutfitStyle.AKATSUKI_CLOAK,
        headband = HeadbandStyle.ROGUE_SLASHED,
        skinColor = Color(0xFFF3CEB4),
        primaryColor = Color(0xFF161520),
        secondaryColor = Color(0xFFDF2935),
        accentColor = Color(0xFFE63946),
        pantsColor = Color(0xFF1B1B28),
        hairColor = Color(0xFF0E0D15),
        eyeColor = Color(0xFFFF0054)
    )
    "pain" -> ShinobiVisualProfile(
        outfit = ShinobiOutfitStyle.AKATSUKI_CLOAK,
        weapon = ShinobiWeaponStyle.RECEIVER_ROD,
        headband = HeadbandStyle.ROGUE_SLASHED,
        primaryColor = Color(0xFF161520),
        secondaryColor = Color(0xFFDF2935),
        accentColor = Color(0xFFB5179E),
        pantsColor = Color(0xFF1C1C2A),
        hairColor = Color(0xFFFF6D00),
        eyeColor = Color(0xFFC77DFF)
    )
    "deidara" -> ShinobiVisualProfile(
        outfit = ShinobiOutfitStyle.AKATSUKI_CLOAK,
        headband = HeadbandStyle.ROGUE_SLASHED,
        primaryColor = Color(0xFF161520),
        secondaryColor = Color(0xFFDF2935),
        accentColor = Color(0xFFFFBE0B),
        pantsColor = Color(0xFF1E1E2B),
        hairColor = Color(0xFFFFD60A),
        eyeColor = Color(0xFF4CC9F0)
    )
    "sasori" -> ShinobiVisualProfile(
        outfit = ShinobiOutfitStyle.AKATSUKI_CLOAK,
        headband = HeadbandStyle.NONE,
        primaryColor = Color(0xFF161520),
        secondaryColor = Color(0xFFDF2935),
        accentColor = Color(0xFFFF4D6D),
        pantsColor = Color(0xFF1A1A26),
        hairColor = Color(0xFFE63946),
        eyeColor = Color(0xFF8D5524)
    )
    "kisame" -> ShinobiVisualProfile(
        outfit = ShinobiOutfitStyle.AKATSUKI_CLOAK,
        weapon = ShinobiWeaponStyle.SAMEHADA_SWORD,
        headband = HeadbandStyle.ROGUE_SLASHED,
        skinColor = Color(0xFF88A8BD),
        primaryColor = Color(0xFF161520),
        secondaryColor = Color(0xFFDF2935),
        accentColor = Color(0xFF00B4D8),
        pantsColor = Color(0xFF1A1E2E),
        hairColor = Color(0xFF284B70),
        eyeColor = Color(0xFFFFD166)
    )
    "madara" -> ShinobiVisualProfile(
        outfit = ShinobiOutfitStyle.SAMURAI_ARMOR,
        weapon = ShinobiWeaponStyle.GUNBAI_FAN,
        headband = HeadbandStyle.NONE,
        primaryColor = Color(0xFF9E1929),
        secondaryColor = Color(0xFF1D1A2B),
        accentColor = Color(0xFF9D4EDD),
        pantsColor = Color(0xFF161421),
        hairColor = Color(0xFF101222),
        eyeColor = Color(0xFFE63946)
    )
    "minato" -> ShinobiVisualProfile(
        outfit = ShinobiOutfitStyle.HOKAGE_CLOAK,
        weapon = ShinobiWeaponStyle.RAIJIN_KUNAI,
        headband = HeadbandStyle.KONOHA_BLUE,
        primaryColor = Color(0xFFF6F4F0),
        secondaryColor = Color(0xFF4D7758),
        accentColor = Color(0xFFE63946),
        pantsColor = Color(0xFF1D243B),
        hairColor = Color(0xFFFFDF2B),
        eyeColor = Color(0xFF00B4D8)
    )
    "jiraiya" -> ShinobiVisualProfile(
        outfit = ShinobiOutfitStyle.SANNIN_HAORI,
        headband = HeadbandStyle.JIRAIYA_HORNED,
        primaryColor = Color(0xFFC1292E),
        secondaryColor = Color(0xFF5D7A5E),
        accentColor = Color(0xFF8D5524),
        pantsColor = Color(0xFF536B54),
        hairColor = Color(0xFFF2F4F8),
        eyeColor = Color(0xFF222222),
        hasScroll = true
    )
    "gaara" -> ShinobiVisualProfile(
        outfit = ShinobiOutfitStyle.KAZEKAGE_ROBE,
        headband = HeadbandStyle.GAARA_KANJI,
        skinColor = Color(0xFFF5D8C4),
        primaryColor = Color(0xFF6B1D2F),
        secondaryColor = Color(0xFFE4D8C6),
        accentColor = Color(0xFFE9C46A),
        pantsColor = Color(0xFF4D1522),
        hairColor = Color(0xFFA4243B),
        eyeColor = Color(0xFF48CAE4),
        hasGourd = true,
        hasEyeRings = true
    )
    else -> ShinobiVisualProfile(
        outfit = ShinobiOutfitStyle.TRACKSUIT,
        primaryColor = Color(0xFFFF7A00),
        secondaryColor = Color(0xFF1A1B24),
        accentColor = Color(0xFF4CC9F0),
        pantsColor = Color(0xFFFF7A00),
        hairColor = Color(0xFFFFD60A)
    )
}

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
    val s = scaleMult * (if (f.isBoss) 1.06f else 1.0f)
    val profile = profileForCharacter(f.characterId)
    val pose = solveArticulatedPose(f, dir)
    val flash = f.hitFlashTimer > 0f

    // Ground shadow
    val shadowScale = (1f + (f.y / 320f)).coerceIn(0.4f, 1f)
    drawOval(
        color = Color.Black.copy(alpha = 0.48f * alpha * shadowScale),
        topLeft = Offset(sx - 44f * s * shadowScale, offsetY - 9f),
        size = Size(88f * s * shadowScale, 18f)
    )

    if (f.isTransformed) {
        drawTransformAura(f.characterId, sx, sy, f.animTime, dir, s)
    } else if (f.actionState in setOf(FighterActionState.SPECIAL, FighterActionState.TECHNIQUE, FighterActionState.ULTIMATE)) {
        drawChakraField(sx, sy, f.animTime, f.accentColor, s)
    }

    if (f.sharinganTimer > 0f) {
        drawSharinganRing(sx + dir * 8f * s, sy - 118f * s, f.animTime)
    }

    val ink = Color(0xFF0A0810).copy(alpha = alpha)
    val skin = if (flash) Color.White else profile.skinColor.copy(alpha = alpha)
    val primary = if (flash) Color.White else profile.primaryColor.copy(alpha = alpha)
    val secondary = if (flash) Color.White else profile.secondaryColor.copy(alpha = alpha)
    val accent = if (flash) Color.White else profile.accentColor.copy(alpha = alpha)
    val pants = if (flash) Color.White else profile.pantsColor.copy(alpha = alpha)
    val hair = if (flash) Color.White else profile.hairColor.copy(alpha = alpha)

    val hip = Offset(
        sx + pose.pelvisOffsetX * dir * s,
        sy - 56f * s + pose.pelvisOffsetY * s
    )
    val torsoLen = 46f * s
    val torsoRad = degToRad(pose.torsoLeanDeg)
    val shoulder = Offset(
        hip.x + sin(torsoRad) * torsoLen * dir,
        hip.y - cos(torsoRad) * torsoLen
    )
    val headCenter = Offset(
        shoulder.x + sin(degToRad(pose.torsoLeanDeg + pose.headTiltDeg)) * 18f * s * dir,
        shoulder.y - cos(degToRad(pose.torsoLeanDeg + pose.headTiltDeg)) * 18f * s
    )

    val thighLen = 28f * s
    val shinLen = 28f * s
    val upperArmLen = 22f * s
    val forearmLen = 21f * s

    // 1. Back-facing accessories behind torso (Gaara Sand Gourd / Jiraiya Scroll / Akatsuki or Hokage Cape flutter)
    if (profile.hasGourd && !flash) {
        val gourdPos = Offset(shoulder.x - dir * 18f * s, shoulder.y + 12f * s)
        drawCircle(color = ink, center = gourdPos, radius = 19f * s)
        drawCircle(color = Color(0xFFD8BE8B).copy(alpha = alpha), center = gourdPos, radius = 16.5f * s)
        drawCircle(color = Color(0xFFB49862).copy(alpha = alpha), center = Offset(gourdPos.x - dir * 4f * s, gourdPos.y + 4f * s), radius = 11f * s)
    }
    if (profile.hasScroll && !flash) {
        val scStart = Offset(shoulder.x - dir * 24f * s, shoulder.y - 8f * s)
        val scEnd = Offset(hip.x - dir * 8f * s, hip.y + 4f * s)
        drawLine(color = ink, start = scStart, end = scEnd, strokeWidth = 17f * s, cap = StrokeCap.Round)
        drawLine(color = Color(0xFF9E5A3C).copy(alpha = alpha), start = scStart, end = scEnd, strokeWidth = 13f * s, cap = StrokeCap.Round)
    }

    // 2. Back arm & back leg (shaded slightly darker for clear 3D depth)
    val backLegShade = darken(pants, 0.78f)
    val backSleeveColor = if (profile.outfit == ShinobiOutfitStyle.KUNOICHI_QIPAO || profile.outfit == ShinobiOutfitStyle.UCHIHA_TUNIC) {
        darken(skin, 0.88f)
    } else darken(primary, 0.78f)

    val backShoulder = Offset(shoulder.x - dir * 5f * s, shoulder.y + 4f * s)
    val backElbow = jointEnd(backShoulder, pose.limbs.backUpperArmDeg + pose.torsoLeanDeg * 0.4f, upperArmLen, dir)
    val backHand = jointEnd(backElbow, pose.limbs.backUpperArmDeg + pose.limbs.backForearmDeg + pose.torsoLeanDeg * 0.4f, forearmLen, dir)
    drawArmSegment(backShoulder, backElbow, backHand, backSleeveColor, darken(skin, 0.88f), ink, s, hasGlove = profile.outfit == ShinobiOutfitStyle.KUNOICHI_QIPAO)

    val backHip = Offset(hip.x - dir * 4f * s, hip.y + 2f * s)
    val backKnee = jointEnd(backHip, pose.limbs.backThighDeg, thighLen, dir)
    val backAnkle = jointEnd(backKnee, pose.limbs.backThighDeg + pose.limbs.backShinDeg, shinLen, dir)
    drawLegSegment(backHip, backKnee, backAnkle, backLegShade, ink, s, hasOrangeWarmers = profile.outfit == ShinobiOutfitStyle.JUMPSUIT)

    // 3. Flowing long cloaks behind legs (Akatsuki / Hokage / Kazekage)
    if (profile.outfit in setOf(ShinobiOutfitStyle.AKATSUKI_CLOAK, ShinobiOutfitStyle.HOKAGE_CLOAK, ShinobiOutfitStyle.KAZEKAGE_ROBE, ShinobiOutfitStyle.SANNIN_HAORI)) {
        drawFlowingCloak(
            shoulder = shoulder, hip = hip, dir = dir, capeFlowDeg = pose.capeFlowDeg, s = s,
            cloakColor = primary, trimColor = if (profile.outfit == ShinobiOutfitStyle.HOKAGE_CLOAK) accent else secondary,
            ink = ink, isAkatsuki = profile.outfit == ShinobiOutfitStyle.AKATSUKI_CLOAK, flash = flash, alpha = alpha
        )
    }

    // 4. Front leg (full brightness)
    val frontHip = Offset(hip.x + dir * 4f * s, hip.y + 2f * s)
    val frontKnee = jointEnd(frontHip, pose.limbs.frontThighDeg, thighLen, dir)
    val frontAnkle = jointEnd(frontKnee, pose.limbs.frontThighDeg + pose.limbs.frontShinDeg, shinLen, dir)
    drawLegSegment(frontHip, frontKnee, frontAnkle, pants, ink, s, hasOrangeWarmers = profile.outfit == ShinobiOutfitStyle.JUMPSUIT)

    // 5. Torso & Outfit Armor
    drawTorsoOutfit(
        profile = profile, hip = hip, shoulder = shoulder, dir = dir, s = s,
        primary = primary, secondary = secondary, accent = accent, ink = ink, flash = flash, alpha = alpha
    )

    // 6. Head, Hair, Facial Features & Headband
    drawCharacterHead(
        f = f, profile = profile, headCenter = headCenter, dir = dir, s = s,
        skin = skin, hair = hair, accent = accent, ink = ink, flash = flash, alpha = alpha
    )

    // 7. Front Arm + Weapons / Elemental Jutsu Hand FX
    val frontShoulder = Offset(shoulder.x + dir * 5f * s, shoulder.y + 4f * s)
    val frontElbow = jointEnd(frontShoulder, pose.limbs.frontUpperArmDeg + pose.torsoLeanDeg * 0.4f, upperArmLen, dir)
    val frontHand = jointEnd(frontElbow, pose.limbs.frontUpperArmDeg + pose.limbs.frontForearmDeg + pose.torsoLeanDeg * 0.4f, forearmLen, dir)
    val frontSleeve = when (profile.outfit) {
        ShinobiOutfitStyle.KUNOICHI_QIPAO -> skin
        ShinobiOutfitStyle.UCHIHA_TUNIC -> primary
        ShinobiOutfitStyle.JONIN_VEST -> secondary
        else -> primary
    }
    drawArmSegment(frontShoulder, frontElbow, frontHand, frontSleeve, skin, ink, s, hasGlove = profile.outfit == ShinobiOutfitStyle.KUNOICHI_QIPAO)

    // Weapon in front hand during idle/combat
    drawHeldWeapon(
        weapon = profile.weapon, actionState = f.actionState,
        elbow = frontElbow, hand = frontHand, dir = dir, s = s,
        accent = accent, ink = ink, alpha = alpha
    )

    // Motion-blur attack crescent when swinging
    if (pose.swingArcProgress > 0f) {
        val swingAlpha = sin(pose.swingArcProgress * PI.toFloat()).coerceIn(0f, 1f)
        val arcColor = if (f.characterId == "sakura") Color(0xFFFF85B3) else f.accentColor
        drawArc(
            color = arcColor.copy(alpha = swingAlpha * 0.55f),
            startAngle = if (f.facingRight) -60f else 120f,
            sweepAngle = 120f,
            useCenter = false,
            topLeft = Offset(frontHand.x - 38f * s, frontHand.y - 38f * s),
            size = Size(76f * s, 76f * s),
            style = Stroke(width = 11f * s * swingAlpha, cap = StrokeCap.Round)
        )
    }

    // Special/Ultimate hand-focused chakra bursts (Rasengan / Chidori / Sand / Water / Fire)
    drawSignatureHandJutsu(f, frontHand, dir, s, alpha)

    // Stun & Defensive overlays
    if (f.stunTimer > 0f) {
        for (i in 0 until 3) {
            val a = f.animTime * 7f + i * (2f * PI.toFloat() / 3f)
            drawCircle(
                color = Color(0xFFE63946).copy(alpha = 0.9f),
                center = Offset(headCenter.x + cos(a) * 24f * s, headCenter.y - 28f * s + sin(a) * 6f * s),
                radius = 4f * s
            )
        }
    }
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

private fun DrawScope.drawLegSegment(
    hip: Offset, knee: Offset, ankle: Offset,
    pants: Color, ink: Color, s: Float, hasOrangeWarmers: Boolean
) {
    // Ink outline
    drawLine(ink, hip, knee, strokeWidth = 14.5f * s, cap = StrokeCap.Round)
    drawLine(ink, knee, ankle, strokeWidth = 13f * s, cap = StrokeCap.Round)
    // Colored pants
    drawLine(pants, hip, knee, strokeWidth = 10.5f * s, cap = StrokeCap.Round)
    val shinColor = if (hasOrangeWarmers) Color(0xFFF0932B).copy(alpha = pants.alpha) else pants
    drawLine(shinColor, knee, ankle, strokeWidth = 9.5f * s, cap = StrokeCap.Round)
    // White shinobi bandage strip on knee/thigh
    val bandPos = Offset((knee.x + ankle.x) * 0.5f, (knee.y + ankle.y) * 0.5f)
    if (!hasOrangeWarmers) {
        drawCircle(color = Color(0xFFEAECEF).copy(alpha = pants.alpha), center = bandPos, radius = 4.2f * s)
    }
    // Shinobi sandal foot
    drawCircle(color = ink, center = ankle, radius = 6.2f * s)
    drawCircle(color = Color(0xFF1A1B26).copy(alpha = pants.alpha), center = ankle, radius = 4.6f * s)
}

private fun DrawScope.drawArmSegment(
    shoulder: Offset, elbow: Offset, hand: Offset,
    sleeve: Color, skin: Color, ink: Color, s: Float, hasGlove: Boolean
) {
    drawLine(ink, shoulder, elbow, strokeWidth = 11.5f * s, cap = StrokeCap.Round)
    drawLine(ink, elbow, hand, strokeWidth = 10.2f * s, cap = StrokeCap.Round)
    drawLine(sleeve, shoulder, elbow, strokeWidth = 8.2f * s, cap = StrokeCap.Round)
    drawLine(sleeve, elbow, hand, strokeWidth = 7.2f * s, cap = StrokeCap.Round)
    val fistColor = if (hasGlove) Color(0xFF1D1E26).copy(alpha = sleeve.alpha) else skin
    drawCircle(color = ink, center = hand, radius = 5.5f * s)
    drawCircle(color = fistColor, center = hand, radius = 4f * s)
}

private fun DrawScope.drawFlowingCloak(
    shoulder: Offset, hip: Offset, dir: Float, capeFlowDeg: Float, s: Float,
    cloakColor: Color, trimColor: Color, ink: Color,
    isAkatsuki: Boolean, flash: Boolean, alpha: Float
) {
    val sway = sin(degToRad(capeFlowDeg)) * 26f * s
    val hemY = hip.y + 42f * s
    val backX = hip.x - dir * (28f * s + abs(sway))
    val frontX = hip.x + dir * 20f * s
    val cloakPath = Path().apply {
        moveTo(shoulder.x - dir * 15f * s, shoulder.y - 2f * s)
        lineTo(shoulder.x + dir * 14f * s, shoulder.y)
        lineTo(frontX, hemY)
        lineTo(backX, hemY - 4f * s)
        close()
    }
    drawPath(cloakPath, cloakColor)
    drawPath(cloakPath, ink, style = Stroke(width = 3.2f * s, join = StrokeJoin.Round))

    // High crimson collar or red flame hem
    if (isAkatsuki && !flash) {
        drawLine(
            color = trimColor,
            start = Offset(shoulder.x + dir * 6f * s, shoulder.y + 4f * s),
            end = Offset(hip.x + dir * 8f * s, hemY - 2f * s),
            strokeWidth = 2.6f * s
        )
        // Iconic Red Cloud emblem
        val cloudCenter = Offset((hip.x + backX) * 0.55f, hip.y + 14f * s)
        drawCircle(color = Color.White.copy(alpha = alpha * 0.85f), center = cloudCenter, radius = 7.2f * s)
        drawCircle(color = trimColor, center = cloudCenter, radius = 5.8f * s)
        drawCircle(color = trimColor, center = Offset(cloudCenter.x + dir * 5.2f * s, cloudCenter.y + 1.5f * s), radius = 4.4f * s)
    } else if (!flash) {
        // Red Hokage flame motif along hem
        drawLine(
            color = trimColor,
            start = Offset(backX + dir * 4f * s, hemY - 7f * s),
            end = Offset(frontX - dir * 4f * s, hemY - 4f * s),
            strokeWidth = 5f * s,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawTorsoOutfit(
    profile: ShinobiVisualProfile, hip: Offset, shoulder: Offset, dir: Float, s: Float,
    primary: Color, secondary: Color, accent: Color, ink: Color, flash: Boolean, alpha: Float
) {
    val midX = (hip.x + shoulder.x) * 0.5f
    val torsoW = 28f * s
    val torsoPath = Path().apply {
        moveTo(shoulder.x - torsoW * 0.54f, shoulder.y)
        lineTo(shoulder.x + torsoW * 0.54f, shoulder.y)
        lineTo(hip.x + torsoW * 0.44f, hip.y + 5f * s)
        lineTo(hip.x - torsoW * 0.44f, hip.y + 5f * s)
        close()
    }
    drawPath(torsoPath, primary)
    drawPath(torsoPath, ink, style = Stroke(width = 3.2f * s, join = StrokeJoin.Round))

    when (profile.outfit) {
        ShinobiOutfitStyle.TRACKSUIT -> {
            // Black Shippuden upper chest yoke & center white zipper
            val yoke = Path().apply {
                moveTo(shoulder.x - torsoW * 0.54f, shoulder.y)
                lineTo(shoulder.x + torsoW * 0.54f, shoulder.y)
                lineTo(midX + torsoW * 0.48f, (shoulder.y + hip.y) * 0.52f)
                lineTo(midX - torsoW * 0.48f, (shoulder.y + hip.y) * 0.52f)
                close()
            }
            drawPath(yoke, secondary)
            drawLine(
                color = Color.White.copy(alpha = alpha * 0.9f),
                start = Offset(shoulder.x + dir * 4f * s, shoulder.y + 3f * s),
                end = Offset(hip.x + dir * 4f * s, hip.y + 2f * s),
                strokeWidth = 2.4f * s
            )
        }
        ShinobiOutfitStyle.UCHIHA_TUNIC -> {
            // High white popped collar & purple shimenawa rope belt
            drawLine(primary, Offset(shoulder.x - 10f * s, shoulder.y), Offset(shoulder.x - 10f * s, shoulder.y - 10f * s), strokeWidth = 6f * s)
            drawLine(secondary, hip, Offset(hip.x, hip.y + 12f * s), strokeWidth = 24f * s)
            drawLine(accent, Offset(hip.x - 15f * s, hip.y - 2f * s), Offset(hip.x + 15f * s, hip.y - 2f * s), strokeWidth = 6.5f * s, cap = StrokeCap.Round)
        }
        ShinobiOutfitStyle.JONIN_VEST -> {
            // Two chest scroll pockets & red Uzumaki swirl
            drawCircle(color = accent, center = Offset(shoulder.x - dir * 8f * s, shoulder.y + 10f * s), radius = 3.5f * s)
            drawLine(secondary, Offset(hip.x - 12f * s, hip.y), Offset(hip.x + 12f * s, hip.y), strokeWidth = 6f * s)
        }
        ShinobiOutfitStyle.SAMURAI_ARMOR -> {
            // Layered crimson Uchiha samurai chest plates
            for (plate in 0..2) {
                val py = shoulder.y + (9f + plate * 11f) * s
                drawLine(ink, Offset(midX - 15f * s, py), Offset(midX + 15f * s, py), strokeWidth = 2.5f * s)
            }
        }
        ShinobiOutfitStyle.AKATSUKI_CLOAK -> {
            // High crimson-lined collar around neck
            drawLine(ink, Offset(shoulder.x - 13f * s, shoulder.y - 6f * s), Offset(shoulder.x + 13f * s, shoulder.y - 6f * s), strokeWidth = 10f * s, cap = StrokeCap.Round)
            drawLine(secondary, Offset(shoulder.x - 11f * s, shoulder.y - 6f * s), Offset(shoulder.x + 11f * s, shoulder.y - 6f * s), strokeWidth = 6.5f * s, cap = StrokeCap.Round)
        }
        ShinobiOutfitStyle.KAZEKAGE_ROBE -> {
            // White diagonal gourd sash
            drawLine(secondary, Offset(shoulder.x - dir * 10f * s, shoulder.y + 2f * s), Offset(hip.x + dir * 10f * s, hip.y), strokeWidth = 5f * s, cap = StrokeCap.Round)
        }
        ShinobiOutfitStyle.KUNOICHI_QIPAO -> {
            // Light pink short skirt & waist sash
            drawLine(secondary, Offset(hip.x - 13f * s, hip.y + 4f * s), Offset(hip.x + 13f * s, hip.y + 4f * s), strokeWidth = 12f * s, cap = StrokeCap.Round)
        }
        else -> {
            drawLine(accent, Offset(hip.x - 13f * s, hip.y), Offset(hip.x + 13f * s, hip.y), strokeWidth = 5f * s, cap = StrokeCap.Round)
        }
    }
}

private fun DrawScope.drawCharacterHead(
    f: FighterState, profile: ShinobiVisualProfile,
    headCenter: Offset, dir: Float, s: Float,
    skin: Color, hair: Color, accent: Color, ink: Color, flash: Boolean, alpha: Float
) {
    val hx = headCenter.x
    val hy = headCenter.y
    val hr = 16.5f * s

    // Head base + black comic outline
    drawCircle(color = ink, center = headCenter, radius = hr + 2.2f * s)
    drawCircle(color = skin, center = headCenter, radius = hr)

    // Kakashi lower face mask
    if (profile.hasFaceMask && !flash) {
        drawArc(
            color = profile.secondaryColor.copy(alpha = alpha),
            startAngle = 0f, sweepAngle = 180f, useCenter = true,
            topLeft = Offset(hx - hr, hy - hr * 0.45f),
            size = Size(hr * 2f, hr * 1.45f)
        )
    }

    // Hair silhouette per style
    drawCharacterHair(f.characterId, hx, hy, hr, dir, s, hair, ink)

    // Headband
    when (profile.headband) {
        HeadbandStyle.KONOHA_BLUE, HeadbandStyle.ROGUE_SLASHED -> {
            val bandColor = Color(0xFF23395D).copy(alpha = alpha)
            drawLine(ink, Offset(hx - hr, hy - 7f * s), Offset(hx + hr, hy - 7f * s), strokeWidth = 8.5f * s)
            drawLine(bandColor, Offset(hx - hr + 1f, hy - 7f * s), Offset(hx + hr - 1f, hy - 7f * s), strokeWidth = 6f * s)
            drawRect(
                color = Color(0xFFD9E1EB).copy(alpha = alpha),
                topLeft = Offset(hx + dir * 2f * s - 6.5f * s, hy - 10f * s),
                size = Size(13f * s, 5.5f * s)
            )
            if (profile.headband == HeadbandStyle.ROGUE_SLASHED) {
                drawLine(ink, Offset(hx + dir * 2f * s - 5f * s, hy - 7.2f * s), Offset(hx + dir * 2f * s + 5f * s, hy - 7.2f * s), strokeWidth = 1.8f * s)
            }
        }
        HeadbandStyle.KAKASHI_TILTED -> {
            drawLine(ink, Offset(hx - hr, hy - 9f * s), Offset(hx + hr, hy - 5f * s), strokeWidth = 8.5f * s)
            drawLine(Color(0xFF23395D).copy(alpha = alpha), Offset(hx - hr, hy - 9f * s), Offset(hx + hr, hy - 5f * s), strokeWidth = 6f * s)
        }
        HeadbandStyle.KUNOICHI_RED -> {
            drawLine(Color(0xFFE63946).copy(alpha = alpha), Offset(hx - hr, hy - 9f * s), Offset(hx + hr, hy - 9f * s), strokeWidth = 5.5f * s)
        }
        HeadbandStyle.JIRAIYA_HORNED -> {
            drawRect(color = Color(0xFFD9E1EB).copy(alpha = alpha), topLeft = Offset(hx + dir * 2f * s - 7f * s, hy - 12f * s), size = Size(14f * s, 8f * s))
            drawCircle(color = accent, center = Offset(hx + dir * 2f * s, hy - 8f * s), radius = 2.5f * s)
        }
        HeadbandStyle.GAARA_KANJI -> {
            drawCircle(color = Color(0xFFC1121F).copy(alpha = alpha), center = Offset(hx + dir * 5f * s, hy - 9f * s), radius = 2.6f * s)
        }
        HeadbandStyle.NONE -> Unit
    }

    // Expressive eyes & distinctive cheek marks
    if (!flash) {
        val eyeX = hx + dir * 7.5f * s
        val eyeY = hy - 1f * s
        if (profile.hasEyeRings) {
            drawCircle(color = Color(0xFF1A161D), center = Offset(eyeX, eyeY), radius = 4.8f * s)
        }
        drawCircle(color = Color.White, center = Offset(eyeX, eyeY), radius = 3.5f * s)
        drawCircle(color = profile.eyeColor.copy(alpha = alpha), center = Offset(eyeX + dir * 0.8f * s, eyeY), radius = 2.2f * s)

        if (profile.hasThickBrows) {
            drawLine(ink, Offset(eyeX - 4f * s, eyeY - 4.5f * s), Offset(eyeX + 4.5f * s, eyeY - 5f * s), strokeWidth = 3.2f * s, cap = StrokeCap.Round)
        }
        if (profile.hasWhiskers) {
            for (w in 0..2) {
                val wy = hy + (w * 2.8f + 1f) * s
                drawLine(ink.copy(alpha = 0.65f * alpha), Offset(hx + dir * 3f * s, wy), Offset(hx + dir * 10f * s, wy + 0.8f * s), strokeWidth = 1.4f * s)
            }
        }
    }
}

private fun DrawScope.drawCharacterHair(
    id: String, hx: Float, hy: Float, hr: Float, dir: Float, s: Float, hair: Color, ink: Color
) {
    val crown = Path().apply {
        when (id) {
            "rock_lee", "might_guy" -> {
                // Glossy rounded bowl cut
                moveTo(hx - hr, hy - 2f * s)
                cubicTo(hx - hr * 1.15f, hy - hr * 1.55f, hx + hr * 1.15f, hy - hr * 1.55f, hx + hr, hy - 2f * s)
                lineTo(hx + hr * 0.6f, hy - 6f * s)
                lineTo(hx - hr * 0.6f, hy - 6f * s)
                close()
            }
            "madara", "jiraiya" -> {
                // Massive wild cascading lion-mane spikes
                moveTo(hx - dir * 14f * s, hy - 4f * s)
                lineTo(hx - dir * 32f * s, hy + 28f * s)
                lineTo(hx - dir * 24f * s, hy + 6f * s)
                lineTo(hx - dir * 30f * s, hy - 14f * s)
                lineTo(hx - dir * 10f * s, hy - 28f * s)
                lineTo(hx + dir * 4f * s, hy - 34f * s)
                lineTo(hx + dir * 16f * s, hy - 22f * s)
                lineTo(hx + dir * 15f * s, hy - 6f * s)
                close()
            }
            "itachi" -> {
                // Long dark hair with trailing ponytail & framing bangs
                moveTo(hx - dir * 14f * s, hy - 3f * s)
                lineTo(hx - dir * 28f * s, hy + 16f * s)
                lineTo(hx - dir * 15f * s, hy + 4f * s)
                lineTo(hx - dir * 14f * s, hy - 20f * s)
                lineTo(hx + dir * 14f * s, hy - 20f * s)
                lineTo(hx + dir * 14f * s, hy + 8f * s)
                close()
            }
            else -> {
                // Dynamic spiky anime hair
                moveTo(hx - hr * 1.05f, hy - 4f * s)
                lineTo(hx - hr * 1.45f, hy - hr * 1.15f)
                lineTo(hx - hr * 0.55f, hy - hr * 1.05f)
                lineTo(hx - hr * 0.1f, hy - hr * 1.85f)
                lineTo(hx + hr * 0.55f, hy - hr * 1.15f)
                lineTo(hx + hr * 1.32f, hy - hr * 1.4f)
                lineTo(hx + hr * 0.95f, hy - 4f * s)
                close()
            }
        }
    }
    drawPath(crown, hair)
    drawPath(crown, ink, style = Stroke(width = 2.6f * s, join = StrokeJoin.Round))
}

private fun DrawScope.drawHeldWeapon(
    weapon: ShinobiWeaponStyle, actionState: FighterActionState,
    elbow: Offset, hand: Offset, dir: Float, s: Float,
    accent: Color, ink: Color, alpha: Float
) {
    val isSwinging = actionState in setOf(FighterActionState.ATTACK_1, FighterActionState.ATTACK_2, FighterActionState.ATTACK_3)
    when (weapon) {
        ShinobiWeaponStyle.KUSANAGI_BLADE -> {
            val angle = if (actionState == FighterActionState.ATTACK_2) -1.1f else if (isSwinging) 0.2f else -0.45f
            val tip = Offset(hand.x + dir * cos(angle) * 44f * s, hand.y + sin(angle) * 44f * s)
            drawLine(ink, hand, tip, strokeWidth = 6f * s, cap = StrokeCap.Round)
            drawLine(Color(0xFFE9EEF5).copy(alpha = alpha), hand, tip, strokeWidth = 3.5f * s, cap = StrokeCap.Round)
        }
        ShinobiWeaponStyle.KUNAI, ShinobiWeaponStyle.RAIJIN_KUNAI -> if (isSwinging || weapon == ShinobiWeaponStyle.RAIJIN_KUNAI) {
            val tip = Offset(hand.x + dir * 20f * s, hand.y - 4f * s)
            drawLine(ink, hand, tip, strokeWidth = 5f * s, cap = StrokeCap.Round)
            drawLine(
                if (weapon == ShinobiWeaponStyle.RAIJIN_KUNAI) Color(0xFFFFD60A).copy(alpha = alpha) else Color(0xFFD9E1EB).copy(alpha = alpha),
                hand, tip, strokeWidth = 2.8f * s, cap = StrokeCap.Round
            )
        }
        ShinobiWeaponStyle.SAMEHADA_SWORD -> {
            val tip = Offset(hand.x + dir * 48f * s, hand.y - (if (isSwinging) 8f else 28f) * s)
            drawLine(ink, hand, tip, strokeWidth = 15f * s, cap = StrokeCap.Round)
            drawLine(Color(0xFF425E7C).copy(alpha = alpha), hand, tip, strokeWidth = 11f * s, cap = StrokeCap.Round)
        }
        ShinobiWeaponStyle.GUNBAI_FAN -> {
            val tip = Offset(hand.x + dir * 32f * s, hand.y - 16f * s)
            drawLine(ink, hand, tip, strokeWidth = 4.5f * s, cap = StrokeCap.Round)
            drawCircle(color = ink, center = tip, radius = 15f * s)
            drawCircle(color = Color(0xFFE0D2B8).copy(alpha = alpha), center = tip, radius = 13f * s)
            drawCircle(color = accent, center = tip, radius = 4f * s)
        }
        ShinobiWeaponStyle.RECEIVER_ROD -> if (isSwinging || actionState == FighterActionState.SPECIAL) {
            val tip = Offset(hand.x + dir * 34f * s, hand.y - 4f * s)
            drawLine(ink, hand, tip, strokeWidth = 5.5f * s, cap = StrokeCap.Round)
            drawLine(Color(0xFF2B2838).copy(alpha = alpha), hand, tip, strokeWidth = 3f * s, cap = StrokeCap.Round)
        }
        ShinobiWeaponStyle.NONE -> Unit
    }
}

private fun DrawScope.drawSignatureHandJutsu(
    f: FighterState, hand: Offset, dir: Float, s: Float, alpha: Float
) {
    if (f.actionState !in setOf(FighterActionState.SPECIAL, FighterActionState.TECHNIQUE, FighterActionState.ULTIMATE)) return
    val isUlt = f.actionState == FighterActionState.ULTIMATE
    val rad = (if (isUlt) 28f else 20f) * s
    when (f.characterId) {
        "naruto", "minato", "jiraiya" -> {
            val core = if (f.characterId == "minato") Color(0xFFFFEA00) else Color(0xFF72EFDD)
            drawCircle(
                brush = Brush.radialGradient(listOf(Color.White, core, Color(0xFF0096C7), Color.Transparent), hand, rad),
                center = hand, radius = rad
            )
        }
        "sasuke", "kakashi" -> {
            drawCircle(
                brush = Brush.radialGradient(listOf(Color.White, Color(0xFF4CC9F0), Color(0xFF3F37C9), Color.Transparent), hand, rad),
                center = hand, radius = rad
            )
        }
        "itachi", "madara" -> {
            drawCircle(
                brush = Brush.radialGradient(listOf(Color.Black, Color(0xFFE63946), Color.Transparent), hand, rad),
                center = hand, radius = rad
            )
        }
        "gaara" -> {
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFFFFF3B0), Color(0xFFE9C46A), Color.Transparent), hand, rad),
                center = hand, radius = rad
            )
        }
        else -> {
            drawCircle(
                brush = Brush.radialGradient(listOf(Color.White, f.accentColor.copy(alpha = 0.85f * alpha), Color.Transparent), hand, rad),
                center = hand, radius = rad
            )
        }
    }
}

private fun DrawScope.drawChakraField(sx: Float, sy: Float, animTime: Float, color: Color, s: Float) {
    val pulse = 1f + 0.12f * sin(animTime * 12f)
    drawCircle(
        brush = Brush.radialGradient(
            listOf(color.copy(alpha = 0.48f), Color.Transparent),
            center = Offset(sx, sy - 74f * s),
            radius = 86f * pulse * s
        ),
        center = Offset(sx, sy - 74f * s),
        radius = 86f * pulse * s
    )
}

private fun DrawScope.drawTransformAura(
    characterId: String, sx: Float, sy: Float, animTime: Float, dir: Float, s: Float
) {
    when (characterId) {
        "naruto", "minato" -> {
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
            for (t in 0 until 4) {
                val wave = sin(animTime * 7f + t * 1.1f) * 14f
                val tailPath = Path().apply {
                    moveTo(sx - dir * 10f * s, sy - 46f * s)
                    quadraticTo(
                        sx - dir * (48f + t * 10f) * s, sy - (72f + t * 14f) * s + wave,
                        sx - dir * (78f + t * 14f) * s, sy - (96f + t * 18f) * s - wave * 0.6f
                    )
                }
                drawPath(tailPath, Color(0xFFFFAA00).copy(alpha = 0.72f), style = Stroke(width = 9f * s, cap = StrokeCap.Round))
            }
        }
        "sasuke", "itachi", "madara", "kakashi" -> {
            val ribColor = if (characterId == "itachi") Color(0xFFE63946) else if (characterId == "kakashi") Color(0xFF48CAE4) else Color(0xFF9D4EDD)
            val pulse = 1f + 0.08f * sin(animTime * 9f)
            drawCircle(
                brush = Brush.radialGradient(listOf(ribColor.copy(alpha = 0.45f), Color.Transparent), Offset(sx, sy - 74f * s), 112f * pulse * s),
                center = Offset(sx, sy - 74f * s),
                radius = 112f * pulse * s
            )
            for (r in 0 until 3) {
                val ry = sy - (44f + r * 22f) * s
                drawArc(
                    color = ribColor.copy(alpha = 0.78f),
                    startAngle = -150f, sweepAngle = 120f, useCenter = false,
                    topLeft = Offset(sx - 54f * s, ry - 26f * s), size = Size(108f * s, 52f * s),
                    style = Stroke(width = 7f * s, cap = StrokeCap.Round)
                )
            }
        }
        else -> {
            val auraCol = if (characterId in setOf("rock_lee", "might_guy")) Color(0xFF52B788) else Color(0xFF4CC9F0)
            drawCircle(
                brush = Brush.radialGradient(listOf(auraCol.copy(alpha = 0.48f), Color.Transparent), Offset(sx, sy - 72f * s), 96f * s),
                center = Offset(sx, sy - 72f * s),
                radius = 96f * s
            )
        }
    }
}

private fun DrawScope.drawSharinganRing(cx: Float, cy: Float, animTime: Float) {
    drawCircle(color = Color(0xFFE63946).copy(alpha = 0.75f), center = Offset(cx, cy), radius = 16f, style = Stroke(width = 2.5f))
    for (i in 0 until 3) {
        val a = animTime * 5f + i * (2f * PI.toFloat() / 3f)
        drawCircle(color = Color(0xFFFF0054), center = Offset(cx + cos(a) * 16f, cy + sin(a) * 16f), radius = 3.2f)
    }
}

private fun darken(color: Color, factor: Float): Color = Color(
    red = (color.red * factor).coerceIn(0f, 1f),
    green = (color.green * factor).coerceIn(0f, 1f),
    blue = (color.blue * factor).coerceIn(0f, 1f),
    alpha = color.alpha
)
