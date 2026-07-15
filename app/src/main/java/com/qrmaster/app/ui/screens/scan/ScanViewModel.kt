package com.qrmaster.app.ui.screens.scan

import android.app.Activity
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qrmaster.app.ads.AdManager
import com.qrmaster.app.data.model.QRHistoryItem
import com.qrmaster.app.data.model.QRType
import com.qrmaster.app.data.repository.QRHistoryRepository
import com.qrmaster.app.util.QRCodeGenerator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ScanViewModel @Inject constructor(
    private val repository: QRHistoryRepository,
    private val adManager: AdManager
) : ViewModel() {

    var hasScannedResult by mutableStateOf(false)
        private set

    var scannedContent by mutableStateOf("")
        private set

    var scannedType by mutableStateOf<QRType?>(null)
        private set

    var scannedTypeLabel by mutableStateOf<String?>(null)
        private set

    var clipboardContent by mutableStateOf<String?>(null)
        private set

    var hasClipboardContent by mutableStateOf(false)
        private set

    fun onBarcodeScanned(context: Context, content: String, type: String) {
        scannedContent = content
        val qrType = QRCodeGenerator.detectQRType(content)
        scannedType = qrType
        scannedTypeLabel = type
        hasScannedResult = true

        // Haptic feedback
        vibrateForScan(context)

        // Save to history
        viewModelScope.launch {
            repository.insert(
                QRHistoryItem(
                    content = content,
                    type = qrType
                )
            )
        }

        // Show interstitial ad after scan (every 2nd scan)
        if (context is Activity) {
            adManager.showInterstitialIfReady(context)
        }
    }

    fun checkClipboard(context: Context) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val clip = clipboard?.primaryClip
        if (clip != null && clip.itemCount > 0) {
            val text = clip.getItemAt(0).text?.toString()
            if (!text.isNullOrBlank() && text.length <= 2048) {
                clipboardContent = text
                hasClipboardContent = true
                return
            }
        }
        hasClipboardContent = false
        clipboardContent = null
    }

    fun useClipboardContent(context: Context) {
        clipboardContent?.let { content ->
            onBarcodeScanned(context, content, "Clipboard")
            hasClipboardContent = false
        }
    }

    fun clearResult() {
        hasScannedResult = false
        scannedContent = ""
        scannedType = null
        scannedTypeLabel = null
    }

    private fun vibrateForScan(context: Context) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator?.vibrate(
                    VibrationEffect.createWaveform(longArrayOf(0, 30, 50, 30), intArrayOf(0, 128, 0, 200), -1)
                )
            } else {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                vibrator?.vibrate(
                    VibrationEffect.createWaveform(longArrayOf(0, 30, 50, 30), intArrayOf(0, 128, 0, 200), -1)
                )
            }
        } catch (_: Exception) {}
    }
}
