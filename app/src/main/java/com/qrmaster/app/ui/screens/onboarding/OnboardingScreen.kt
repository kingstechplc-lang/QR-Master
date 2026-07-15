package com.qrmaster.app.ui.screens.onboarding

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qrmaster.app.ui.theme.*
import kotlinx.coroutines.launch

data class OnboardingPage(
    val icon: ImageVector,
    val title: String,
    val description: String,
    val gradient: Brush,
    val emoji: String
)

val onboardingPages = listOf(
    OnboardingPage(
        icon = Icons.Filled.QrCode2,
        title = "Create QR Codes",
        description = "Generate beautiful QR codes for text, URLs, WiFi, contacts, and more with custom colors and logos.",
        gradient = Brush.linearGradient(listOf(AccentGradient1, Color(0xFF8B5CF6))),
        emoji = "\uD83C\uDFA8"
    ),
    OnboardingPage(
        icon = Icons.Filled.QrCodeScanner,
        title = "Scan Instantly",
        description = "Point your camera at any QR code for instant, accurate scanning with ML Kit technology.",
        gradient = Brush.linearGradient(listOf(AccentGradient2, Color(0xFFFF6B6B))),
        emoji = "\uD83D\uDCF1"
    ),
    OnboardingPage(
        icon = Icons.Filled.AutoAwesome,
        title = "Smart Templates",
        description = "Start with 12+ pre-built templates for WiFi, business cards, events, and more.",
        gradient = Brush.linearGradient(listOf(Color(0xFF00BCD4), Color(0xFF009688))),
        emoji = "\u2728"
    ),
    OnboardingPage(
        icon = Icons.Filled.DynamicFeed,
        title = "Batch & Export",
        description = "Generate multiple QR codes at once, import from gallery, and export your history.",
        gradient = Brush.linearGradient(listOf(Color(0xFFFF9800), Color(0xFFFF5722))),
        emoji = "\uD83D\uDCE6"
    )
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    onComplete: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { onboardingPages.size })
    val scope = rememberCoroutineScope()
    val currentPage by remember { derivedStateOf { pagerState.currentPage } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(GradientStart, GradientMid, GradientEnd)
                )
            )
    ) {
        // Skip button
        if (currentPage < onboardingPages.lastIndex) {
            TextButton(
                onClick = onComplete,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp, 48.dp, 16.dp, 0.dp)
            ) {
                Text(
                    text = "Skip",
                    color = Color(0xFF888899),
                    fontSize = 14.sp
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Pager
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                beyondBoundsPageCount = 1
            ) { page ->
                OnboardingPageContent(
                    page = onboardingPages[page],
                    isActive = page == currentPage
                )
            }

            // Bottom section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Page indicators
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    onboardingPages.forEachIndexed { index, _ ->
                        val isSelected = index == currentPage
                        val width by animateDpAsState(
                            targetValue = if (isSelected) 32.dp else 8.dp,
                            animationSpec = tween(300),
                            label = "indicator"
                        )

                        Box(
                            modifier = Modifier
                                .width(width)
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) AccentGradient1
                                    else Color(0xFF3A3A5E)
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Next / Get Started button
                GradientButton(
                    text = if (currentPage == onboardingPages.lastIndex) "Get Started" else "Next",
                    onClick = {
                        if (currentPage == onboardingPages.lastIndex) {
                            onComplete()
                        } else {
                            scope.launch {
                                pagerState.animateScrollToPage(currentPage + 1)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Dots
                if (currentPage == onboardingPages.lastIndex) {
                    Text(
                        text = "Tap Get Started to begin",
                        color = Color(0xFF666677),
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingPageContent(
    page: OnboardingPage,
    isActive: Boolean
) {
    val infiniteTransition = rememberInfiniteTransition(label = "float")
    val floatY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -15f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatY"
    )

    val scale by animateFloatAsState(
        targetValue = if (isActive) 1f else 0.8f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Icon with gradient background
        Box(
            modifier = Modifier
                .scale(scale)
                .graphicsLayer { translationY = if (isActive) floatY else 0f }
                .size(200.dp)
                .shadow(32.dp, CircleShape)
                .clip(CircleShape)
                .background(page.gradient),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = page.emoji, fontSize = 48.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Icon(
                    imageVector = page.icon,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        // Title
        Text(
            text = page.title,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center,
            modifier = Modifier.alpha(if (isActive) 1f else 0.5f)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Description
        Text(
            text = page.description,
            fontSize = 16.sp,
            color = Color(0xFF888899),
            textAlign = TextAlign.Center,
            lineHeight = 24.sp,
            modifier = Modifier.alpha(if (isActive) 1f else 0.5f)
        )
    }
}
