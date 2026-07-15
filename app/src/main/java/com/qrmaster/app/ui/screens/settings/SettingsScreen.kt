package com.qrmaster.app.ui.screens.settings

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qrmaster.app.notification.NotificationHelper
import com.qrmaster.app.ui.components.*
import com.qrmaster.app.ui.theme.*

@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    var notificationsEnabled by remember { mutableStateOf(true) }
    var dailyReminder by remember { mutableStateOf(true) }
    var showAboutDialog by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationsEnabled = granted
        if (granted) {
            NotificationHelper.createNotificationChannel(context)
        }
    }

    GradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            Text(
                text = "Settings",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "Customize your experience",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF888899)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Notifications Section
            GlassCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Notifications",
                        fontWeight = FontWeight.SemiBold,
                        color = AccentGradient1
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    SettingsToggle(
                        icon = Icons.Filled.Notifications,
                        title = "Enable Notifications",
                        subtitle = "Receive reminders and updates",
                        checked = notificationsEnabled,
                        onCheckedChange = { enabled ->
                            if (enabled) {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    notificationsEnabled = true
                                    NotificationHelper.createNotificationChannel(context)
                                }
                            } else {
                                notificationsEnabled = false
                            }
                        }
                    )

                    HorizontalDivider(color = Color(0xFF2A2A3E))

                    SettingsToggle(
                        icon = Icons.Filled.Alarm,
                        title = "Daily Reminder",
                        subtitle = "Remind me to use QR Master daily",
                        checked = dailyReminder,
                        onCheckedChange = { enabled ->
                            dailyReminder = enabled
                            if (enabled) {
                                NotificationHelper.scheduleReminder(context, 10, 0)
                            } else {
                                NotificationHelper.cancelReminder(context)
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Appearance
            GlassCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Appearance",
                        fontWeight = FontWeight.SemiBold,
                        color = AccentGradient1
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    SettingsItem(
                        icon = Icons.Filled.DarkMode,
                        title = "Dark Mode",
                        subtitle = "Always on",
                        trailing = {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SuccessColor.copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text("ON", color = SuccessColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // About
            GlassCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "About",
                        fontWeight = FontWeight.SemiBold,
                        color = AccentGradient1
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    SettingsItem(
                        icon = Icons.Filled.Info,
                        title = "About QR Master",
                        subtitle = "Version 2.0.0",
                        onClick = { showAboutDialog = true }
                    )

                    HorizontalDivider(color = Color(0xFF2A2A3E))

                    SettingsItem(
                        icon = Icons.Filled.Star,
                        title = "Rate QR Master",
                        subtitle = "Help us improve",
                        onClick = { /* Open Play Store */ }
                    )

                    HorizontalDivider(color = Color(0xFF2A2A3E))

                    SettingsItem(
                        icon = Icons.Filled.Share,
                        title = "Share QR Master",
                        subtitle = "Tell your friends",
                        onClick = {
                            val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(android.content.Intent.EXTRA_TEXT, "Check out QR Master - the best QR code generator & scanner app! https://play.google.com/store/apps/details?id=com.qrmaster.app")
                            }
                            context.startActivity(android.content.Intent.createChooser(intent, "Share"))
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = {
                Text("QR Master", color = Color.White, fontWeight = FontWeight.Bold)
            },
            text = {
                Column {
                    Text("Version 2.0.0", color = AccentGradient1)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "A powerful QR code generator and scanner with modern Material Design 3 UI.",
                        color = Color(0xFFCCCCCC)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Features:", color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text("• 9 QR code types\n• Batch generation\n• Gallery import\n• Logo embedding\n• QR templates\n• History & favorites\n• Export (JSON/CSV/Text)\n• Custom colors & gradients\n• Animated UI\n• Notifications",
                        color = Color(0xFFCCCCCC),
                        lineHeight = 20.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("OK", color = AccentGradient1)
                }
            },
            containerColor = DarkSurface
        )
    }
}

@Composable
private fun SettingsToggle(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = AccentGradient1,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = Color.White, fontWeight = FontWeight.Medium)
            Text(text = subtitle, fontSize = 12.sp, color = Color(0xFF888899))
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = AccentGradient1,
                checkedTrackColor = AccentGradient1.copy(alpha = 0.3f)
            )
        )
    }
}

@Composable
private fun SettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = AccentGradient1,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = Color.White, fontWeight = FontWeight.Medium)
            Text(text = subtitle, fontSize = 12.sp, color = Color(0xFF888899))
        }
        trailing?.invoke() ?: Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = Color(0xFF555566)
        )
    }
}
