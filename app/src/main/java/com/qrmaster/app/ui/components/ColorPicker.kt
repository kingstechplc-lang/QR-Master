package com.qrmaster.app.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.qrmaster.app.ui.theme.*
import kotlin.math.*

@Composable
fun ColorPickerDialog(
    visible: Boolean,
    initialColor: Color = Color(0xFF6C63FF),
    title: String = "Pick Color",
    onColorSelected: (Color) -> Unit,
    onDismiss: () -> Unit
) {
    if (!visible) return

    var hue by remember { mutableFloatStateOf(colorToHue(initialColor)) }
    var saturation by remember { mutableFloatStateOf(colorToSaturation(initialColor)) }
    var value by remember { mutableFloatStateOf(colorToValue(initialColor)) }
    var hexInput by remember { mutableStateOf(colorToHex(initialColor)) }

    val currentColor = Color.hsv(hue, saturation, value)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .shadow(24.dp, RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        fontSize = 20.sp,
                        color = Color.White,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close",
                            tint = Color(0xFF6E6E8A)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Color preview + hex
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Large color preview
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .shadow(12.dp, CircleShape, ambientColor = currentColor.copy(alpha = 0.3f))
                            .clip(CircleShape)
                            .background(currentColor)
                            .border(3.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Preview",
                            fontSize = 12.sp,
                            color = Color(0xFF6E6E8A)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = colorToHex(currentColor),
                            fontSize = 18.sp,
                            color = Color.White,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "R:${currentColor.red.toInt()} G:${currentColor.green.toInt()} B:${currentColor.blue.toInt()}",
                            fontSize = 11.sp,
                            color = Color(0xFF6E6E8A),
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                        )
                    }

                    // Quick presets
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            Color.Black, Color.White, Color.Red,
                            Color.Green, Color.Blue, Color.Yellow
                        ).chunked(3).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                row.forEach { preset ->
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(preset)
                                            .border(
                                                width = 1.dp,
                                                color = if (currentColor == preset) AccentGradient1 else Color(0xFF333348),
                                                shape = CircleShape
                                            )
                                            .clickable {
                                                hue = colorToHue(preset)
                                                saturation = colorToSaturation(preset)
                                                value = colorToValue(preset)
                                            }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // SV Saturation-Value square
                Text("Saturation / Brightness", fontSize = 12.sp, color = Color(0xFF6E6E8A))
                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                val w = size.width.toFloat()
                                val h = size.height.toFloat()
                                saturation = (offset.x / w).coerceIn(0f, 1f)
                                value = (1f - offset.y / h).coerceIn(0f, 1f)
                            }
                        }
                        .pointerInput(Unit) {
                            awaitPointerEventScope {
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull()
                                    if (change != null && change.pressed) {
                                        val w = size.width.toFloat()
                                        val h = size.height.toFloat()
                                        saturation = (change.position.x / w).coerceIn(0f, 1f)
                                        value = (1f - change.position.y / h).coerceIn(0f, 1f)
                                        change.consume()
                                    }
                                }
                            }
                        }
                ) {
                    // SV gradient canvas
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawSVSquare(hue, size)
                    }

                    // Selection indicator
                    val indicatorX = saturation * size.width
                    val indicatorY = (1f - value) * size.height

                    Box(
                        modifier = Modifier
                            .offset(
                                x = (indicatorX / density).dp - 12.dp,
                                y = (indicatorY / density).dp - 12.dp
                            )
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color.Transparent)
                            .border(3.dp, Color.White, CircleShape)
                            .shadow(4.dp, CircleShape)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Hue slider
                Text("Hue", fontSize = 12.sp, color = Color(0xFF6E6E8A))
                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                hue = (offset.x / size.width * 360f).coerceIn(0f, 360f)
                            }
                        }
                        .pointerInput(Unit) {
                            awaitPointerEventScope {
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull()
                                    if (change != null && change.pressed) {
                                        hue = (change.position.x / size.width * 360f).coerceIn(0f, 360f)
                                        change.consume()
                                    }
                                }
                            }
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawHueSlider()
                    }

                    // Hue indicator
                    val hueX = (hue / 360f) * size.width
                    Box(
                        modifier = Modifier
                            .offset(
                                x = (hueX / density).dp - 10.dp,
                                y = 2.dp
                            )
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(3.dp, Color.hsv(hue, 1f, 1f), CircleShape)
                            .shadow(4.dp, CircleShape)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFF6E6E8A)
                        ),
                        border = BorderStroke(1.dp, Color(0xFF333348))
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = {
                            onColorSelected(currentColor)
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentGradient1
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Select", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ═══ CANVAS HELPERS ═══════════════════════════════════════════════════════

private fun DrawScope.drawSVSquare(hue: Float, size: androidx.compose.ui.geometry.Size) {
    // Draw saturation-value gradient
    val steps = 20
    val cellW = size.width / steps
    val cellH = size.height / steps

    for (x in 0 until steps) {
        for (y in 0 until steps) {
            val s = x.toFloat() / steps
            val v = 1f - y.toFloat() / steps
            val color = Color.hsv(hue, s, v)
            drawRect(
                color = color,
                topLeft = Offset(x * cellW, y * cellH),
                size = androidx.compose.ui.geometry.Size(cellW + 1, cellH + 1)
            )
        }
    }
}

private fun DrawScope.drawHueSlider() {
    val colors = listOf(
        0f, 30f, 60f, 90f, 120f, 150f, 180f, 210f, 240f, 270f, 300f, 330f, 360f
    ).map { Color.hsv(it, 1f, 1f) }

    drawRect(
        brush = Brush.horizontalGradient(colors),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(18.dp.toPx())
    )
}

// ═══ COLOR CONVERSION UTILITIES ═══════════════════════════════════════════

fun colorToHue(color: Color): Float {
    val r = color.red
    val g = color.green
    val b = color.blue
    val max = maxOf(r, g, b)
    val min = minOf(r, g, b)
    val delta = max - min

    if (delta == 0f) return 0f

    val hue = when (max) {
        r -> 60f * (((g - b) / delta) % 6)
        g -> 60f * (((b - r) / delta) + 2)
        b -> 60f * (((r - g) / delta) + 4)
        else -> 0f
    }

    return if (hue < 0) hue + 360f else hue
}

fun colorToSaturation(color: Color): Float {
    val max = maxOf(color.red, color.green, color.blue)
    val min = minOf(color.red, color.green, color.blue)
    if (max == 0f) return 0f
    return (max - min) / max
}

fun colorToValue(color: Color): Float {
    return maxOf(color.red, color.green, color.blue)
}

fun colorToHex(color: Color): String {
    val r = (color.red * 255).toInt()
    val g = (color.green * 255).toInt()
    val b = (color.blue * 255).toInt()
    return "#%02X%02X%02X".format(r, g, b)
}

fun hexToColor(hex: String): Color {
    val cleanHex = hex.removePrefix("#")
    return try {
        val r = cleanHex.substring(0, 2).toInt(16) / 255f
        val g = cleanHex.substring(2, 4).toInt(16) / 255f
        val b = cleanHex.substring(4, 6).toInt(16) / 255f
        Color(r, g, b)
    } catch (e: Exception) {
        Color.Black
    }
}
