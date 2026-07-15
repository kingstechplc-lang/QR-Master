package com.qrmaster.app.share

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.core.content.FileProvider
import com.qrmaster.app.data.model.QRType
import com.qrmaster.app.util.QRCodeGenerator
import com.qrmaster.app.util.QRTypeHelper
import java.io.File
import java.io.FileOutputStream

object ShareManager {

    fun shareAsText(context: Context, content: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, content)
        }
        context.startActivity(Intent.createChooser(intent, "Share QR Content"))
    }

    fun shareAsImage(context: Context, bitmap: Bitmap, content: String) {
        val file = saveTempImage(context, bitmap, "qr_share.png")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, content)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share QR Image"))
    }

    fun shareAsEmail(context: Context, content: String, subject: String = "QR Code Content") {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:")
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, "Here's the QR code content:\n\n$content")
        }
        context.startActivity(Intent.createChooser(intent, "Share via Email"))
    }

    fun shareAsSms(context: Context, content: String) {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:")
            putExtra("sms_body", content)
        }
        context.startActivity(Intent.createChooser(intent, "Share via SMS"))
    }

    fun shareAsTwitter(context: Context, content: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, content)
            `package` = "com.twitter.android"
        }
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            shareAsText(context, content)
        }
    }

    fun shareAsWhatsApp(context: Context, content: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, content)
            `package` = "com.whatsapp"
        }
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            shareAsText(context, content)
        }
    }

    fun shareAsTelegram(context: Context, content: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, content)
            `package` = "org.telegram.messenger"
        }
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            shareAsText(context, content)
        }
    }

    fun shareAsInstagram(context: Context, bitmap: Bitmap) {
        val file = saveTempImage(context, bitmap, "qr_instagram.png")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/*"
            putExtra(Intent.EXTRA_STREAM, uri)
            `package` = "com.instagram.android"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            shareAsImage(context, bitmap, "")
        }
    }

    fun shareWifiConfig(context: Context, ssid: String, password: String) {
        val content = QRTypeHelper.formatContent(QRType.WIFI, mapOf("ssid" to ssid, "password" to password, "security" to "WPA"))
        shareAsText(context, content)
    }

    fun shareVCard(context: Context, name: String, phone: String, email: String) {
        val content = QRTypeHelper.formatContent(QRType.CONTACT, mapOf("name" to name, "phone" to phone, "email" to email))
        shareAsText(context, content)
    }

    fun copyToClipboard(context: Context, text: String): Boolean {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("QR Content", text)
        clipboard.setPrimaryClip(clip)
        return true
    }

    fun copyImageToClipboard(context: Context, bitmap: Bitmap): Boolean {
        val file = saveTempImage(context, bitmap, "qr_clipboard.png")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newUri(context.contentResolver, "QR Image", uri)
        clipboard.setPrimaryClip(clip)
        return true
    }

    private fun saveTempImage(context: Context, bitmap: Bitmap, filename: String): File {
        val file = File(context.cacheDir, filename)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        return file
    }
}
