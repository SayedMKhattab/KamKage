package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun VillageBackdrop(
    scrimAlpha: Float = 0.20f,
    showHorizonSilhouettes: Boolean = true,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "konoha_ambient")
    val windPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wind"
    )
    val petalPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 2f * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "petals"
    )

    Box(modifier = modifier.fillMaxSize()) {
        // Primary Hidden Leaf Village identity artwork
        Image(
            painter = painterResource(id = R.drawable.bg_konoha_village),
            contentDescription = "Hidden Leaf Village Konohagakure",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle atmospheric layer: drifting clouds, warm sunbeams, distant Shinobi/Tailed Beast/Akatsuki/Ten-Tails/Summon horizon hints, & falling sakura leaves
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft golden sunlight beams from top-right sky
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x36FFF1B8),
                        Color(0x14FFD166),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.82f, h * 0.12f),
                    radius = w * 0.55f
                ),
                size = Size(w, h)
            )

            // Subtle drifting clouds across upper sky
            for (i in 0 until 4) {
                val cx = ((windPhase * (w + 320f) + i * (w * 0.32f)) % (w + 320f)) - 160f
                val cy = h * (0.09f + (i % 2) * 0.07f)
                val cloudW = 140f + (i % 3) * 45f
                drawOval(
                    color = Color.White.copy(alpha = 0.14f),
                    topLeft = Offset(cx, cy),
                    size = Size(cloudW, 28f)
                )
                drawOval(
                    color = Color.White.copy(alpha = 0.10f),
                    topLeft = Offset(cx + cloudW * 0.25f, cy - 10f),
                    size = Size(cloudW * 0.6f, 24f)
                )
            }

            // Layered peaceful horizon silhouettes behind the village ridge (Shinobi, Akatsuki, Tailed Beast, Ten-Tails, Summon hints)
            if (showHorizonSilhouettes) {
                val mistTint = Color(0xFF1A1E38).copy(alpha = 0.17f)
                // Left ridge: Giant Summon Toad / Nin-hero lookout silhouette
                val leftX = w * 0.11f
                val ridgeY = h * 0.44f
                drawCircle(color = mistTint, center = Offset(leftX, ridgeY), radius = 16f)
                drawCircle(color = mistTint, center = Offset(leftX - 18f, ridgeY + 8f), radius = 12f)

                // Center-right ridge: Tailed Beast / Kurama fox-ear silhouette & Ten-Tails crest aura
                val beastX = w * 0.87f
                val beastY = h * 0.36f
                val foxPath = Path().apply {
                    moveTo(beastX - 22f, beastY + 18f)
                    lineTo(beastX - 16f, beastY - 14f)
                    lineTo(beastX - 4f, beastY + 2f)
                    lineTo(beastX + 6f, beastY - 16f)
                    lineTo(beastX + 18f, beastY + 18f)
                    close()
                }
                drawPath(foxPath, color = Color(0x22FF7A00))

                // Subtle Akatsuki red-cloud mist symbol high-far-right
                drawCircle(
                    color = Color(0x18E63946),
                    center = Offset(w * 0.72f, h * 0.21f),
                    radius = 14f
                )
                drawCircle(
                    color = Color(0x18E63946),
                    center = Offset(w * 0.736f, h * 0.214f),
                    radius = 10f
                )
            }

            // Gentle drifting sakura petals / Konoha leaves
            for (i in 0 until 16) {
                val speed = 0.7f + (i % 4) * 0.28f
                val px = ((windPhase * speed * (w + 180f) + i * 137f) % (w + 120f)) - 60f
                val py = ((windPhase * (0.45f + (i % 3) * 0.18f) * h + i * 89f + sin(petalPhase + i) * 26f) % (h * 0.92f))
                val angle = (petalPhase * 38f + i * 42f) % 360f
                val isLeaf = i % 4 == 0
                val petalCol = if (isLeaf) Color(0x9980ED99) else Color(0xBBFFB3C6)
                rotate(degrees = angle, pivot = Offset(px, py)) {
                    drawOval(
                        color = petalCol,
                        topLeft = Offset(px - 5f, py - 2.6f),
                        size = Size(10f, 5.2f)
                    )
                }
            }

            // Subtle wind breeze ribbons
            for (i in 0 until 3) {
                val rx = ((windPhase * 1.4f * (w + 400f) + i * 390f) % (w + 300f)) - 200f
                val ry = h * (0.28f + i * 0.21f) + cos(petalPhase + i) * 10f
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, Color.White.copy(alpha = 0.14f), Color.Transparent),
                        startX = rx,
                        endX = rx + 180f
                    ),
                    start = Offset(rx, ry),
                    end = Offset(rx + 180f, ry - 4f),
                    strokeWidth = 2f
                )
            }
        }

        // Gentle atmospheric edge scrim for readability without covering the village
        if (scrimAlpha > 0f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0A0912).copy(alpha = scrimAlpha * 0.85f),
                            Color(0xFF0A0912).copy(alpha = scrimAlpha * 0.55f),
                            Color(0xFF0A0912).copy(alpha = (scrimAlpha * 1.15f).coerceAtMost(0.82f))
                        )
                    )
                )
            }
        }

        content()
    }
}
