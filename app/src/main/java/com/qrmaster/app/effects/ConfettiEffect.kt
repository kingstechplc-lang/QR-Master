package com.qrmaster.app.effects

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

data class ConfettiParticle(
    val x: Float,
    val y: Float,
    val color: Color,
    val size: Float,
    val rotation: Float,
    val velocityX: Float,
    val velocityY: Float,
    val shape: ConfettiShape,
    val rotationSpeed: Float,
    val fadeSpeed: Float
)

enum class ConfettiShape { CIRCLE, SQUARE, TRIANGLE, STAR }

@Composable
fun ConfettiEffect(
    active: Boolean,
    modifier: Modifier = Modifier,
    particleCount: Int = 80
) {
    if (!active) return

    val particles = remember {
        mutableStateListOf<ConfettiParticle>().apply {
            repeat(particleCount) {
                add(createRandomParticle())
            }
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "confetti")
    val animProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "confettiProgress"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        particles.forEach { particle ->
            val progress = animProgress
            val currentX = particle.x + particle.velocityX * progress * 200f
            val currentY = particle.y + particle.velocityY * progress * 200f + progress * progress * 300f
            val alpha = (1f - progress).coerceIn(0f, 1f)
            val rotation = particle.rotation + particle.rotationSpeed * progress * 360f

            if (currentY < height + 50f && alpha > 0.05f) {
                drawConfettiParticle(
                    particle = particle,
                    x = currentX % width,
                    y = currentY,
                    rotation = rotation,
                    alpha = alpha
                )
            }
        }
    }
}

private fun DrawScope.drawConfettiParticle(
    particle: ConfettiParticle,
    x: Float,
    y: Float,
    rotation: Float,
    alpha: Float
) {
    val color = particle.color.copy(alpha = alpha)

    when (particle.shape) {
        ConfettiShape.CIRCLE -> {
            drawCircle(
                color = color,
                radius = particle.size,
                center = Offset(x, y)
            )
        }
        ConfettiShape.SQUARE -> {
            rotate(rotation, Offset(x, y)) {
                drawRect(
                    color = color,
                    topLeft = Offset(x - particle.size, y - particle.size),
                    size = androidx.compose.ui.geometry.Size(particle.size * 2, particle.size * 2)
                )
            }
        }
        ConfettiShape.TRIANGLE -> {
            rotate(rotation, Offset(x, y)) {
                val path = Path().apply {
                    moveTo(x, y - particle.size)
                    lineTo(x - particle.size, y + particle.size)
                    lineTo(x + particle.size, y + particle.size)
                    close()
                }
                drawPath(path, color)
            }
        }
        ConfettiShape.STAR -> {
            rotate(rotation, Offset(x, y)) {
                val path = Path().apply {
                    val outerR = particle.size
                    val innerR = particle.size * 0.4f
                    for (i in 0 until 10) {
                        val angle = Math.toRadians((i * 36 - 90).toDouble())
                        val r = if (i % 2 == 0) outerR else innerR
                        val px = x + (r * cos(angle)).toFloat()
                        val py = y + (r * sin(angle)).toFloat()
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                drawPath(path, color)
            }
        }
    }
}

private fun createRandomParticle(): ConfettiParticle {
    val colors = listOf(
        Color(0xFF6C63FF), Color(0xFFE94560), Color(0xFF00D2FF),
        Color(0xFF4CAF50), Color(0xFFFF9800), Color(0xFFFFEB3B),
        Color(0xFF9C27B0), Color(0xFFFF5722), Color(0xFF00BCD4)
    )

    return ConfettiParticle(
        x = Random.nextFloat() * 1200f,
        y = -Random.nextFloat() * 200f - 50f,
        color = colors.random(),
        size = Random.nextFloat() * 8f + 4f,
        rotation = Random.nextFloat() * 360f,
        velocityX = (Random.nextFloat() - 0.5f) * 2f,
        velocityY = Random.nextFloat() * 1.5f + 0.5f,
        shape = ConfettiShape.entries.random(),
        rotationSpeed = (Random.nextFloat() - 0.5f) * 4f,
        fadeSpeed = Random.nextFloat() * 0.3f + 0.1f
    )
}
