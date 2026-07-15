package com.qrmaster.app.util

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

object HapticFeedback {

    fun lightTap(context: Context) {
        vibrate(context, VibrationEffect.createOneShot(10, VibrationEffect.DEFAULT_AMPLITUDE))
    }

    fun mediumTap(context: Context) {
        vibrate(context, VibrationEffect.createOneShot(20, 128))
    }

    fun heavyTap(context: Context) {
        vibrate(context, VibrationEffect.createOneShot(40, 200))
    }

    fun success(context: Context) {
        val effect = VibrationEffect.createWaveform(
            longArrayOf(0, 30, 50, 30),
            intArrayOf(0, 128, 0, 200),
            -1
        )
        vibrate(context, effect)
    }

    fun error(context: Context) {
        val effect = VibrationEffect.createWaveform(
            longArrayOf(0, 50, 100, 50),
            intArrayOf(0, 200, 0, 128),
            -1
        )
        vibrate(context, effect)
    }

    fun notification(context: Context) {
        val effect = VibrationEffect.createWaveform(
            longArrayOf(0, 20, 40, 20),
            intArrayOf(0, 80, 0, 128),
            -1
        )
        vibrate(context, effect)
    }

    private fun vibrate(context: Context, effect: VibrationEffect) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator?.vibrate(effect)
        } else {
            @Suppress("DEPRECATION")
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            vibrator?.vibrate(effect)
        }
    }
}
