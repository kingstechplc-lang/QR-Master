package com.qrmaster.app.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            // Reschedule daily reminder at 10:00 AM
            NotificationHelper.scheduleReminder(context, 10, 0)
        }
    }
}
