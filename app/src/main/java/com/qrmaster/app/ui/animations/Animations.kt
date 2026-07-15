package com.qrmaster.app.ui.animations

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer

// ─── Fade + Scale In ───────────────────────────────────────────────────────
@Composable
fun fadeInScale(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable AnimatedVisibilityScope.() -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(animationSpec = tween(400, easing = FastOutSlowInEasing)) +
            scaleIn(
                initialScale = 0.85f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            ),
        exit = fadeOut(animationSpec = tween(200)) +
            scaleOut(targetScale = 0.85f, animationSpec = tween(200)),
        content = content
    )
}

// ─── Slide In From Bottom ──────────────────────────────────────────────────
@Composable
fun slideInFromBottom(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable AnimatedVisibilityScope.() -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = slideInVertically(
            initialOffsetY = { it / 3 },
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        ) + fadeIn(tween(400)),
        exit = slideOutVertically(
            targetOffsetY = { it / 3 },
            animationSpec = tween(300)
        ) + fadeOut(tween(200)),
        content = content
    )
}

// ─── Slide In From Right ───────────────────────────────────────────────────
@Composable
fun slideInFromRight(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable AnimatedVisibilityScope.() -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = slideInHorizontally(
            initialOffsetX = { it / 3 },
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        ) + fadeIn(tween(400)),
        exit = slideOutHorizontally(
            targetOffsetX = { it / 3 },
            animationSpec = tween(300)
        ) + fadeOut(tween(200)),
        content = content
    )
}

// ─── Staggered Fade In (for lists) ─────────────────────────────────────────
@Composable
fun staggeredFadeIn(
    visible: Boolean,
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable AnimatedVisibilityScope.() -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(
            animationSpec = tween(
                durationMillis = 400,
                delayMillis = index * 80,
                easing = FastOutSlowInEasing
            )
        ) + slideInVertically(
            initialOffsetY = { it / 4 },
            animationSpec = tween(
                durationMillis = 400,
                delayMillis = index * 80,
                easing = FastOutSlowInEasing
            )
        ),
        content = content
    )
}

// ─── Pulsating Glow ────────────────────────────────────────────────────────
@Composable
fun pulsatingAnimation(
    trigger: Boolean = true,
    content: @Composable (Modifier) -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    content(
        Modifier.graphicsLayer {
            scaleX = if (trigger) scale else 1f
            scaleY = if (trigger) scale else 1f
            this.alpha = if (trigger) alpha else 1f
        }
    )
}

// ─── Shimmer Effect ────────────────────────────────────────────────────────
@Composable
fun shimmerEffect(): Float {
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmerAlpha"
    )
    return alpha
}

// ─── Rotating Animation ────────────────────────────────────────────────────
@Composable
fun rotatingAnimation(
    enabled: Boolean = true,
    speed: Int = 2000,
    content: @Composable (Modifier) -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "rotate")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(speed, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    content(
        Modifier.graphicsLayer {
            rotationZ = if (enabled) rotation else 0f
        }
    )
}

// ─── Spring Bounce ─────────────────────────────────────────────────────────
@Composable
fun springBounce(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable AnimatedVisibilityScope.() -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = scaleIn(
            initialScale = 0.3f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        ) + fadeIn(tween(200)),
        exit = scaleOut(
            targetScale = 0.3f,
            animationSpec = tween(200)
        ) + fadeOut(tween(150)),
        content = content
    )
}

// ─── Floating Bounce ───────────────────────────────────────────────────────
@Composable
fun floatingBounce(content: @Composable (Modifier) -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "float")
    val floatY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -12f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatY"
    )

    content(
        Modifier.graphicsLayer {
            translationY = floatY
        }
    )
}

// ─── Breathing Glow ────────────────────────────────────────────────────────
@Composable
fun breathingGlow(content: @Composable (Modifier) -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "breathe")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    content(
        Modifier.graphicsLayer {
            alpha = glowAlpha
        }
    )
}

// ─── Shake Animation ───────────────────────────────────────────────────────
@Composable
fun shakeAnimation(
    trigger: Boolean,
    content: @Composable (Modifier) -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "shake")
    val shakeX by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 500
                0f at 0
                -8f at 50
                8f at 100
                -6f at 150
                6f at 200
                -4f at 250
                4f at 300
                -2f at 350
                2f at 400
                0f at 500
            }
        ),
        label = "shakeX"
    )

    content(
        Modifier.graphicsLayer {
            translationX = if (trigger) shakeX else 0f
        }
    )
}

// ─── Typewriter Effect ─────────────────────────────────────────────────────
@Composable
fun typewriterText(
    text: String,
    speed: Long = 50L,
    modifier: Modifier = Modifier
): String {
    var displayedText by remember { mutableStateOf("") }

    LaunchedEffect(text) {
        displayedText = ""
        text.forEach { char ->
            displayedText += char
            kotlinx.coroutines.delay(speed)
        }
    }

    return displayedText
}

// ─── Elastic Scale ─────────────────────────────────────────────────────────
@Composable
fun elasticScale(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable AnimatedVisibilityScope.() -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = scaleIn(
            initialScale = 0f,
            animationSpec = spring(
                dampingRatio = 0.4f,
                stiffness = Spring.StiffnessLow
            )
        ) + fadeIn(tween(200)),
        exit = scaleOut(
            targetScale = 0f,
            animationSpec = tween(200)
        ) + fadeOut(tween(150)),
        content = content
    )
}
