package com.qrmaster.app.effects

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qrmaster.app.ui.theme.*
import kotlinx.coroutines.delay

enum class InAppNotificationType {
    SUCCESS, ERROR, INFO, ACHIEVEMENT
}

data class InAppNotificationData(
    val title: String,
    val message: String,
    val type: InAppNotificationType = InAppNotificationType.INFO
)

@Composable
fun InAppNotification(
    notification: InAppNotificationData?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (notification == null) return

    val icon = when (notification.type) {
        InAppNotificationType.SUCCESS -> Icons.Filled.CheckCircle
        InAppNotificationType.ERROR -> Icons.Filled.Error
        InAppNotificationType.INFO -> Icons.Filled.Info
        InAppNotificationType.ACHIEVEMENT -> Icons.Filled.EmojiEvents
    }

    val color = when (notification.type) {
        InAppNotificationType.SUCCESS -> SuccessColor
        InAppNotificationType.ERROR -> ErrorColor
        InAppNotificationType.INFO -> InfoColor
        InAppNotificationType.ACHIEVEMENT -> Color(0xFFFFD700)
    }

    val slideIn by transition.animateDp(
        transitionSpec = {
            if (targetState) {
                spring(dampingRatio = Spring.DampingRatioMediumBouncy)
            } else {
                tween(300)
            }
        },
        label = "slideIn"
    ) { visible ->
        if (visible) 0.dp else (-300).dp
    }

    val visible = notification != null

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(tween(400, easing = FastOutSlowInEasing)) { -it } + fadeIn(tween(300)),
        exit = slideOutVertically(tween(300)) { -it } + fadeOut(tween(200)),
        modifier = modifier
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .shadow(8.dp, RoundedCornerShape(16.dp))
                .clickable(onClick = onDismiss),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(color.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = notification.title,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 14.sp
                    )
                    Text(
                        text = notification.message,
                        fontSize = 12.sp,
                        color = Color(0xFF888899)
                    )
                }

                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Dismiss",
                    tint = Color(0xFF555566),
                    modifier = Modifier
                        .size(18.dp)
                        .clickable(onClick = onDismiss)
                )
            }
        }
    }
}

@Composable
fun rememberInAppNotification(): InAppNotificationState {
    val state = remember { InAppNotificationState() }
    LaunchedEffect(state.currentNotification) {
        state.currentNotification?.let {
            delay(3000)
            state.dismiss()
        }
    }
    return state
}

class InAppNotificationState {
    var currentNotification by mutableStateOf<InAppNotificationData?>(null)
        private set

    fun show(title: String, message: String, type: InAppNotificationType = InAppNotificationType.INFO) {
        currentNotification = InAppNotificationData(title, message, type)
    }

    fun showSuccess(title: String = "Success", message: String) {
        show(title, message, InAppNotificationType.SUCCESS)
    }

    fun showError(title: String = "Error", message: String) {
        show(title, message, InAppNotificationType.ERROR)
    }

    fun showAchievement(title: String = "Achievement!", message: String) {
        show(title, message, InAppNotificationType.ACHIEVEMENT)
    }

    fun dismiss() {
        currentNotification = null
    }
}
