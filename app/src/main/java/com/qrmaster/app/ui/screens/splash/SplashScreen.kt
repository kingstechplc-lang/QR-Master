package com.qrmaster.app.ui.screens.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qrmaster.app.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun SplashScreen(
    onSplashComplete: () -> Unit
) {
    var phase by remember { mutableIntStateOf(0) }

    val logoScale by animateFloatAsState(
        targetValue = if (phase >= 1) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "logoScale"
    )

    val logoRotation by animateFloatAsState(
        targetValue = if (phase >= 1) 0f else -180f,
        animationSpec = tween(1000, easing = FastOutSlowInEasing),
        label = "logoRotation"
    )

    val titleAlpha by animateFloatAsState(
        targetValue = if (phase >= 2) 1f else 0f,
        animationSpec = tween(600),
        label = "titleAlpha"
    )

    val titleY by animateFloatAsState(
        targetValue = if (phase >= 2) 0f else 40f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "titleY"
    )

    val subtitleAlpha by animateFloatAsState(
        targetValue = if (phase >= 3) 1f else 0f,
        animationSpec = tween(500),
        label = "subtitleAlpha"
    )

    val progressWidth by animateFloatAsState(
        targetValue = if (phase >= 4) 1f else 0.3f,
        animationSpec = tween(1000, easing = FastOutSlowInEasing),
        label = "progressWidth"
    )

    // Glow pulse
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val glowScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowScale"
    )
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    // Particles
    val particles = remember {
        List(20) { i ->
            ParticleData(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                size = Random.nextFloat() * 4f + 2f,
                speed = Random.nextFloat() * 0.5f + 0.3f,
                color = when (i % 5) {
                    0 -> AccentGradient1
                    1 -> AccentGradient2
                    2 -> AccentGradient3
                    3 -> AccentGradient4
                    else -> AccentGradient5
                }
            )
        }
    }

    val particleProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particleProgress"
    )

    LaunchedEffect(Unit) {
        delay(400)
        phase = 1
        delay(600)
        phase = 2
        delay(500)
        phase = 3
        delay(700)
        phase = 4
        delay(1400)
        onSplashComplete()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(GradientDeep, GradientStart, GradientMid),
                    startY = 0f,
                    endY = 1400f
                )
            )
    ) {
        // Subtle radial glow background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            AccentGradient1.copy(alpha = 0.06f),
                            Color.Transparent
                        ),
                        radius = 500f,
                        center = Offset(0.5f, 0.4f)
                    )
                )
        )

        // Floating particles
        if (phase >= 1) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                particles.forEach { p ->
                    val x = p.x * w
                    val baseY = p.y * h
                    val yOffset = -particleProgress * h * p.speed * 0.5f
                    val y = (baseY + yOffset) % h
                    val alpha = (1f - particleProgress * 0.3f).coerceIn(0.1f, 0.8f)

                    drawCircle(
                        color = p.color.copy(alpha = alpha),
                        radius = p.size,
                        center = Offset(x, y)
                    )
                }
            }
        }

        // Central glow behind logo
        if (phase >= 1) {
            Box(
                modifier = Modifier
                    .size(240.dp)
                    .align(Alignment.Center)
                    .graphicsLayer {
                        scaleX = glowScale
                        scaleY = glowScale
                        alpha = glowAlpha
                    }
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    AccentGradient1.copy(alpha = 0.3f),
                                    AccentGradient2.copy(alpha = 0.1f),
                                    Color.Transparent
                                ),
                                radius = 200f
                            ),
                            radius = 200f
                        )
                    }
            )
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Logo
            Box(
                modifier = Modifier
                    .scale(logoScale)
                    .graphicsLayer { rotationZ = logoRotation }
                    .size(130.dp)
                    .shadow(
                        elevation = 32.dp,
                        shape = CircleShape,
                        ambientColor = AccentGradient1.copy(alpha = 0.4f),
                        spotColor = AccentGradient1.copy(alpha = 0.4f)
                    )
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                AccentGradient1,
                                AccentGradient2
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.QrCode2,
                    contentDescription = "QR Master",
                    tint = Color.White,
                    modifier = Modifier.size(64.dp)
                )
            }

            Spacer(modifier = Modifier.height(36.dp))

            // Title
            Text(
                text = "QR Master",
                fontSize = 44.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                letterSpacing = (-0.5).sp,
                modifier = Modifier
                    .alpha(titleAlpha)
                    .offset(y = titleY.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Subtitle
            Text(
                text = "Generate & Scan QR Codes",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF6E6E8A),
                letterSpacing = 1.sp,
                modifier = Modifier.alpha(subtitleAlpha)
            )

            Spacer(modifier = Modifier.height(56.dp))

            // Progress bar
            Box(
                modifier = Modifier
                    .width(220.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFF1E1E38))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(fraction = progressWidth)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(AccentGradient1, AccentGradient2, AccentGradient3)
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (phase >= 4) {
                Text(
                    text = "Loading...",
                    fontSize = 12.sp,
                    color = Color(0xFF4A4A66),
                    letterSpacing = 1.sp
                )
            }
        }

        // Version
        Text(
            text = "v2.0.0",
            fontSize = 11.sp,
            color = Color(0xFF333348),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp)
        )
    }
}

private data class ParticleData(
    val x: Float,
    val y: Float,
    val size: Float,
    val speed: Float,
    val color: Color
)
