package com.mathpro.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import com.mathpro.app.ui.theme.MathProColors
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiParticle(
    val startXFraction: Float,
    val vx: Float,
    val vy: Float,
    val sizeDp: Float,
    val color: Color,
    val rotationSpeed: Float,
    val isCircle: Boolean
)

@Composable
fun ConfettiOverlay(
    triggerCount: Int,
    modifier: Modifier = Modifier
) {
    if (triggerCount <= 0) return

    val progress = remember(triggerCount) { Animatable(0f) }
    val particles = remember(triggerCount) {
        val palette = listOf(
            MathProColors.Primary,
            MathProColors.Secondary,
            MathProColors.Success,
            MathProColors.Coral,
            MathProColors.Sky,
            MathProColors.Orange
        )
        val rng = Random(triggerCount * 9973)
        List(44) {
            val angle = rng.nextFloat() * 3.14159f
            val speed = 0.25f + rng.nextFloat() * 0.65f
            ConfettiParticle(
                startXFraction = 0.15f + rng.nextFloat() * 0.7f,
                vx = cos(angle) * speed * 0.45f,
                vy = -0.25f - sin(angle) * speed * 0.45f,
                sizeDp = 7f + rng.nextFloat() * 8f,
                color = palette[rng.nextInt(palette.size)],
                rotationSpeed = -240f + rng.nextFloat() * 480f,
                isCircle = rng.nextBoolean()
            )
        }
    }

    LaunchedEffect(triggerCount) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1250, easing = LinearEasing)
        )
    }

    val t = progress.value
    if (t >= 1f) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val alpha = (1f - (t * t)).coerceIn(0f, 1f)
        for (p in particles) {
            val x = size.width * (p.startXFraction + p.vx * t)
            val y = size.height * (0.35f + p.vy * t + 0.95f * t * t)
            if (y < -40f || y > size.height + 40f) continue
            val pxSize = p.sizeDp * density
            if (p.isCircle) {
                drawCircle(
                    color = p.color.copy(alpha = alpha),
                    radius = pxSize * 0.5f,
                    center = Offset(x, y)
                )
            } else {
                rotate(degrees = p.rotationSpeed * t, pivot = Offset(x, y)) {
                    drawRect(
                        color = p.color.copy(alpha = alpha),
                        topLeft = Offset(x - pxSize * 0.5f, y - pxSize * 0.35f),
                        size = Size(pxSize, pxSize * 0.7f)
                    )
                }
            }
        }
    }
}
