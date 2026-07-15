package com.qrmaster.app.notification

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.qrmaster.app.MainActivity

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val messages = listOf(
            "Time to create some QR codes! \uD83D\uDCF1",
            "QR Master misses you! Come scan something \uD83D\uDD0D",
            "Did you know? You can embed logos in QR codes! \u2728",
            "Pro tip: Try batch generating multiple QR codes at once \uD83D\uDCE6",
            "Your WiFi guests are waiting! Share your QR code \uD83D\uDCF6",
            "Create a business card QR code in seconds \uD83D\uDCCB",
            "Scan any image from your gallery for QR codes \uD83D\uDDBC\uFE0F"
        )

        val message = messages.random()

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, NotificationHelper.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("QR Master")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .build()

        val manager = context.getSystemService(NotificationManager::class.java)
        manager.notify(System.currentTimeMillis().toInt(), notification)
    }
}
