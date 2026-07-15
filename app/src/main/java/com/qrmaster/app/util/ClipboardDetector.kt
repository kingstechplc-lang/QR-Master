package com.qrmaster.app.util

import android.content.ClipboardManager
import android.content.Context
import com.qrmaster.app.data.model.QRType

object ClipboardDetector {

    fun getClipboardContent(context: Context): String? {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val clip = clipboard?.primaryClip
        if (clip != null && clip.itemCount > 0) {
            val text = clip.getItemAt(0).text?.toString()
            if (!text.isNullOrBlank()) {
                return text
            }
        }
        return null
    }

    fun detectType(content: String): QRType {
        return QRCodeGenerator.detectQRType(content)
    }

    fun isQRContent(content: String): Boolean {
        val type = QRCodeGenerator.detectQRType(content)
        return type != QRType.TEXT || content.length in 1..2048
    }
}
