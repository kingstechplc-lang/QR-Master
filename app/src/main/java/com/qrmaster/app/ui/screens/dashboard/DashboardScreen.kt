package com.qrmaster.app.ui.screens.dashboard

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.qrmaster.app.ui.components.*
import com.qrmaster.app.ui.theme.*
import com.qrmaster.app.ads.BannerAd

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToGenerate: () -> Unit,
    onNavigateToScan: () -> Unit,
    onNavigateToTemplates: () -> Unit = {},
    onNavigateToBatch: () -> Unit = {},
    onNavigateToImport: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    onNavigateToAnalytics: () -> Unit = {},
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val historyCount by viewModel.historyCount.collectAsState()
    val favoriteCount by viewModel.favoriteCount.collectAsState()
    var animationPlayed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        animationPlayed = true
    }

    GradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            // ─── Header ─────────────────────────────────────────────────
            fadeInScale(visible = animationPlayed) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        GradientText(
                            text = "QR Master",
                            fontSize = 36
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Generate & Scan QR Codes",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF6E6E8A),
                            letterSpacing = 0.5.sp
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        IconBubble(
                            icon = Icons.Filled.BarChart,
                            contentDescription = "Analytics",
                            onClick = onNavigateToAnalytics,
                            color = AccentGradient3,
                            size = 42
                        )
                        IconBubble(
                            icon = Icons.Filled.Settings,
                            contentDescription = "Settings",
                            onClick = onNavigateToSettings,
                            color = Color(0xFF6E6E8A),
                            size = 42
                        )
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .shadow(16.dp, CircleShape, ambientColor = AccentGradient1.copy(alpha = 0.3f))
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(AccentGradient1, AccentGradient2)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.QrCode2,
                                contentDescription = "QR Master",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // ─── Stats Row ──────────────────────────────────────────────
            fadeInScale(visible = animationPlayed) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    StatCard(
                        title = "Generated",
                        value = historyCount.toString(),
                        icon = Icons.Filled.QrCode2,
                        color = AccentGradient1,
                        glowColor = GlowPurple,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Favorites",
                        value = favoriteCount.toString(),
                        icon = Icons.Filled.Favorite,
                        color = AccentGradient2,
                        glowColor = GlowPink,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // ─── Quick Actions ──────────────────────────────────────────
            slideInFromBottom(visible = animationPlayed) {
                SectionHeader(title = "Quick Actions")
            }

            Spacer(modifier = Modifier.height(14.dp))

            fadeInScale(visible = animationPlayed) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    QuickActionCard(
                        title = "Generate",
                        subtitle = "Create QR codes",
                        icon = Icons.Filled.QrCode2,
                        gradient = Brush.linearGradient(
                            listOf(AccentGradient1, Color(0xFF9B8AFF))
                        ),
                        onClick = onNavigateToGenerate,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionCard(
                        title = "Scan",
                        subtitle = "Scan any QR code",
                        icon = Icons.Filled.QrCodeScanner,
                        gradient = Brush.linearGradient(
                            listOf(AccentGradient2, Color(0xFFFF7E8E))
                        ),
                        onClick = onNavigateToScan,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            slideInFromRight(visible = animationPlayed) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    QuickActionCard(
                        title = "Templates",
                        subtitle = "Pre-built QR codes",
                        icon = Icons.Filled.AutoAwesome,
                        gradient = Brush.linearGradient(
                            listOf(AccentGradient3, Color(0xFF00B8D4))
                        ),
                        onClick = onNavigateToTemplates,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionCard(
                        title = "Batch",
                        subtitle = "Generate multiple",
                        icon = Icons.Filled.DynamicFeed,
                        gradient = Brush.linearGradient(
                            listOf(AccentGradient5, AccentGradient6)
                        ),
                        onClick = onNavigateToBatch,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            fadeInScale(visible = animationPlayed) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    QuickActionCard(
                        title = "Import",
                        subtitle = "Scan from image",
                        icon = Icons.Filled.FileUpload,
                        gradient = Brush.linearGradient(
                            listOf(AccentGradient4, Color(0xFF00C853))
                        ),
                        onClick = onNavigateToImport,
                        modifier = Modifier.weight(1f)
                    )
                    // Empty space for symmetry
                    Box(modifier = Modifier.weight(1f))
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // ─── Features ───────────────────────────────────────────────
            slideInFromBottom(visible = animationPlayed) {
                SectionHeader(title = "Features")
            }

            Spacer(modifier = Modifier.height(14.dp))

            val features = listOf(
                Triple("Text & URLs", "Generate QR for any text or link", Icons.Outlined.TextFields),
                Triple("WiFi Sharing", "Share WiFi credentials easily", Icons.Outlined.Wifi),
                Triple("Contact Cards", "Create vCard QR codes", Icons.Outlined.Person),
                Triple("Batch Generate", "Create multiple QR codes at once", Icons.Outlined.DynamicFeed),
                Triple("Gallery Import", "Decode QR from images", Icons.Outlined.PhotoLibrary),
                Triple("QR Templates", "Pre-built templates for common uses", Icons.Outlined.AutoAwesome),
                Triple("Custom Colors", "Personalize your QR codes", Icons.Outlined.Palette),
                Triple("Logo Embedding", "Add logos to QR codes", Icons.Outlined.Brush),
                Triple("Instant Scan", "Fast & accurate scanning", Icons.Outlined.FlashOn),
                Triple("History", "Track all generated codes", Icons.Outlined.History),
            )

            features.forEachIndexed { index, (title, subtitle, icon) ->
                staggeredFadeIn(visible = animationPlayed, index = index) {
                    FeatureItem(
                        title = title,
                        subtitle = subtitle,
                        icon = icon,
                        index = index
                    )
                }
                if (index < features.lastIndex) {
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            // Banner Ad
            Spacer(modifier = Modifier.height(20.dp))
            BannerAd()

            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    glowColor: Color = Color.Transparent,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        showGlow = true,
        glowColor = color
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = color,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            AnimatedCounter(
                targetValue = value.toIntOrNull() ?: 0
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF6E6E8A),
                letterSpacing = 0.3.sp
            )
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    gradient: Brush,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .shadow(12.dp, CircleShape, ambientColor = AccentGradient1.copy(alpha = 0.2f))
                    .clip(CircleShape)
                    .background(gradient),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 16.sp,
                letterSpacing = 0.2.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF6E6E8A),
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun FeatureItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    index: Int = 0
) {
    val colors = listOf(
        AccentGradient1, AccentGradient2, AccentGradient3,
        AccentGradient4, AccentGradient5, AccentGradient1,
        AccentGradient2, AccentGradient3, AccentGradient4, AccentGradient5
    )
    val itemColor = colors[index % colors.size]

    GlassCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(itemColor.copy(alpha = 0.2f), itemColor.copy(alpha = 0.05f))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = itemColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    fontSize = 15.sp,
                    letterSpacing = 0.2.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF6E6E8A),
                    fontSize = 12.sp
                )
            }
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = Color(0xFF3A3A55),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
