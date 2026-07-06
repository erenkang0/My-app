package com.erenkang.momentum.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.erenkang.momentum.ui.theme.HabitColors
import kotlin.random.Random

private class Particle(
    val color: Color,
    val vx: Float,
    val vy: Float,
    val size: Float,
    val rotation: Float,
    val spin: Float,
)

/**
 * A one-shot confetti burst for the "everything done today" hero moment.
 * Increment [burstKey] to fire; 0 renders nothing. The canvas never
 * consumes touch input, so the UI below stays fully interactive.
 */
@Composable
fun ConfettiOverlay(burstKey: Int, modifier: Modifier = Modifier) {
    if (burstKey == 0) return

    val particles = remember(burstKey) {
        List(110) {
            Particle(
                color = HabitColors[Random.nextInt(HabitColors.size)],
                vx = Random.nextFloat() * 1.6f - 0.8f,
                vy = -(Random.nextFloat() * 0.9f + 0.25f),
                size = Random.nextFloat() * 16f + 10f,
                rotation = Random.nextFloat() * 360f,
                spin = Random.nextFloat() * 1080f - 540f,
            )
        }
    }
    val progress = remember(burstKey) { Animatable(0f) }
    LaunchedEffect(burstKey) {
        progress.animateTo(1f, tween(durationMillis = 2400, easing = LinearEasing))
    }

    val t = progress.value
    if (t >= 1f) return

    Canvas(modifier = modifier) {
        val gravity = 1.7f
        val alpha = ((1f - t) * 3f).coerceIn(0f, 1f)
        particles.forEach { p ->
            val x = size.width * 0.5f + p.vx * t * size.width
            val y = size.height * 0.3f + (p.vy * t + gravity * t * t / 2f) * size.height
            if (y < size.height + 40f) {
                rotate(degrees = p.rotation + p.spin * t, pivot = Offset(x, y)) {
                    drawRoundRect(
                        color = p.color.copy(alpha = alpha),
                        topLeft = Offset(x - p.size / 2f, y - p.size * 0.3f),
                        size = Size(p.size, p.size * 0.6f),
                        cornerRadius = CornerRadius(2.dp.toPx()),
                    )
                }
            }
        }
    }
}
