package com.qrmaster.app.ui.theme

import android.app.Activity
import androidx.compose.animation.core.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Brand colors — richer, more vibrant
val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)
val Purple40 = Color(0xFF7C6AFF)
val PurpleGrey40 = Color(0xFF625B71)
val Pink40 = Color(0xFF7D5260)

// Deep gradient palette
val GradientStart = Color(0xFF0D0D1A)
val GradientMid = Color(0xFF141428)
val GradientEnd = Color(0xFF1A1A3E)
val GradientDeep = Color(0xFF0A0A18)

// Accent gradients — punchy, high-contrast
val AccentGradient1 = Color(0xFF7C6AFF)    // Electric purple
val AccentGradient2 = Color(0xFFFF4D6A)    // Hot pink
val AccentGradient3 = Color(0xFF00E5FF)    // Cyan
val AccentGradient4 = Color(0xFF00E676)    // Neon green
val AccentGradient5 = Color(0xFFFFAB40)    // Warm amber
val AccentGradient6 = Color(0xFFFF6D00)    // Deep orange

// Surface tokens — layered depth
val DarkSurface = Color(0xFF16162A)
val DarkSurfaceVariant = Color(0xFF1E1E38)
val CardDark = Color(0xFF1C1C34)
val CardDarkElevated = Color(0xFF222244)
val CardDarkHover = Color(0xFF28284A)

// Glass tokens
val GlassBackground = Color(0x1AFFFFFF)    // 10% white
val GlassBorder = Color(0x33FFFFFF)        // 20% white
val GlassHighlight = Color(0x0DFFFFFF)     // 5% white

// Semantic colors
val SuccessColor = Color(0xFF00E676)
val WarningColor = Color(0xFFFFAB40)
val ErrorColor = Color(0xFFFF4D6A)
val InfoColor = Color(0xFF00E5FF)

// Glow colors
val GlowPurple = Color(0x407C6AFF)
val GlowPink = Color(0x40FF4D6A)
val GlowCyan = Color(0x4000E5FF)

private val DarkColorScheme = darkColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40,
    background = GradientStart,
    surface = DarkSurface,
    surfaceVariant = DarkSurfaceVariant,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White,
    onSurfaceVariant = Color(0xFFCAC4D0),
    error = ErrorColor,
)

@Composable
fun QRMasterTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = DarkColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = GradientStart.toArgb()
            window.navigationBarColor = GradientStart.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
