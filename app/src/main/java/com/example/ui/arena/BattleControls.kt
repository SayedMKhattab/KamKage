package com.example.ui.arena

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.ui.GameStrings
import com.example.ui.theme.KemColors
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun VirtualJoystick(
    onMoveX: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val outerSize = 132.dp
    val knobSize = 54.dp
    val maxRadiusPx = with(LocalDensity.current) { 39.dp.toPx() }
    val centerPx = with(LocalDensity.current) { (outerSize / 2).toPx() }

    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .size(outerSize)
            .testTag("virtual_joystick")
            .clip(CircleShape)
            .background(Color(0x66120D1D))
            .border(2.dp, KemColors.ChakraPurple.copy(alpha = 0.55f), CircleShape)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val updateFromPos: (Float, Float) -> Unit = { px, py ->
                        val dx = px - centerPx
                        val dy = py - centerPx
                        val dist = hypot(dx, dy)
                        if (dist > maxRadiusPx && dist > 0f) {
                            offsetX = (dx / dist) * maxRadiusPx
                            offsetY = (dy / dist) * maxRadiusPx
                        } else {
                            offsetX = dx
                            offsetY = dy
                        }
                        onMoveX((offsetX / maxRadiusPx).coerceIn(-1f, 1f))
                    }
                    updateFromPos(down.position.x, down.position.y)
                    down.consume()

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change == null || !change.pressed) {
                            offsetX = 0f
                            offsetY = 0f
                            onMoveX(0f)
                            break
                        }
                        updateFromPos(change.position.x, change.position.y)
                        change.consume()
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                .size(knobSize)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(KemColors.CrimsonRed, Color(0xFF5A1025))
                    )
                )
                .border(1.5.dp, Color.White.copy(alpha = 0.65f), CircleShape)
        )
    }
}

@Composable
fun CombatActionCluster(
    canSpecial: Boolean,
    canSecondary: Boolean,
    canUltimate: Boolean,
    canTransform: Boolean,
    isTransformed: Boolean,
    specialLabel: String = "JUTSU",
    techniqueLabel: String = "TECH",
    specialCooldownSec: Float = 0f,
    secondaryCooldownSec: Float = 0f,
    ultimateCooldownSec: Float = 0f,
    language: AppLanguage = AppLanguage.EN,
    onAttack: () -> Unit,
    onSpecial: () -> Unit,
    onSecondary: () -> Unit,
    onUltimate: () -> Unit,
    onJump: () -> Unit,
    onDodge: () -> Unit,
    onBlockChanged: (Boolean) -> Unit,
    onTransform: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = GameStrings.forLanguage(language)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (canTransform) {
                    TapCircleButton(
                        label = if (isTransformed) strings.activeLabel else strings.awakenLabel,
                        size = 52.dp,
                        accent = KemColors.ChakraPurple,
                        enabled = !isTransformed,
                        testTag = "awaken_button",
                        onClick = onTransform
                    )
                }
                HoldCircleButton(
                    label = strings.blockLabel,
                    size = 54.dp,
                    accent = KemColors.ChakraCyan,
                    testTag = "block_button",
                    onHoldChanged = onBlockChanged
                )
                TapCircleButton(
                    label = strings.dodgeLabel,
                    size = 54.dp,
                    accent = Color(0xFF4CC9F0),
                    enabled = true,
                    testTag = "dodge_button",
                    onClick = onDodge
                )
                TapCircleButton(
                    label = strings.jumpLabel,
                    size = 56.dp,
                    accent = Color(0xFFB8B0C8),
                    enabled = true,
                    testTag = "jump_button",
                    onClick = onJump
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                TapCircleButton(
                    label = if (ultimateCooldownSec > 0.1f) "${"%.1f".format(ultimateCooldownSec)}s" else strings.ultLabel,
                    subLabel = "75 ${strings.ckShort}",
                    size = 58.dp,
                    accent = KemColors.GoldCoin,
                    enabled = canUltimate,
                    testTag = "ultimate_button",
                    onClick = onUltimate
                )
                TapCircleButton(
                    label = if (secondaryCooldownSec > 0.1f) "${"%.1f".format(secondaryCooldownSec)}s" else techniqueLabel.take(7),
                    subLabel = strings.techSub,
                    size = 62.dp,
                    accent = KemColors.ChakraCyan,
                    enabled = canSecondary,
                    testTag = "secondary_button",
                    onClick = onSecondary
                )
                TapCircleButton(
                    label = if (specialCooldownSec > 0.1f) "${"%.1f".format(specialCooldownSec)}s" else specialLabel.take(7),
                    subLabel = strings.jutsuSub,
                    size = 66.dp,
                    accent = KemColors.ChakraPurple,
                    enabled = canSpecial,
                    testTag = "special_button",
                    onClick = onSpecial
                )
                Spacer(Modifier.width(2.dp))
                TapCircleButton(
                    label = strings.atkLabel,
                    subLabel = strings.comboSub,
                    size = 80.dp,
                    accent = KemColors.CrimsonRed,
                    enabled = true,
                    testTag = "attack_button",
                    onClick = onAttack
                )
            }
        }
    }
}

@Composable
private fun TapCircleButton(
    label: String,
    subLabel: String? = null,
    size: Dp,
    accent: Color,
    enabled: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val activeColor = if (enabled) accent else Color(0xFF3E3A4B)
    Box(
        modifier = Modifier
            .size(size)
            .testTag(testTag)
            .clip(CircleShape)
            .background(
                if (pressed && enabled) activeColor.copy(alpha = 0.65f)
                else Color(0xAA161124)
            )
            .border(2.dp, activeColor.copy(alpha = if (enabled) 0.9f else 0.35f), CircleShape)
            .pointerInput(enabled) {
                detectTapGestures(
                    onPress = {
                        if (enabled) {
                            pressed = true
                            onClick()
                            tryAwaitRelease()
                            pressed = false
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                color = if (enabled) Color.White else Color.Gray,
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (size >= 70.dp) 15.sp else 10.sp
            )
            if (subLabel != null) {
                Text(
                    text = subLabel,
                    color = if (enabled) activeColor else Color.DarkGray,
                    fontWeight = FontWeight.Bold,
                    fontSize = 8.sp
                )
            }
        }
    }
}

@Composable
private fun HoldCircleButton(
    label: String,
    size: Dp,
    accent: Color,
    testTag: String,
    onHoldChanged: (Boolean) -> Unit
) {
    var held by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .size(size)
            .testTag(testTag)
            .clip(CircleShape)
            .background(if (held) accent.copy(alpha = 0.55f) else Color(0xAA161124))
            .border(2.dp, accent, CircleShape)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        held = true
                        onHoldChanged(true)
                        tryAwaitRelease()
                        held = false
                        onHoldChanged(false)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 10.sp
        )
    }
}
