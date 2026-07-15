package com.qrmaster.app.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import androidx.compose.ui.graphics.asImageBitmap
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import com.qrmaster.app.data.model.QRGenerateConfig
import com.qrmaster.app.data.model.QRType
import java.io.File
import java.io.FileOutputStream

object QRCodeGenerator {

    fun generateBitmap(config: QRGenerateConfig): Bitmap {
        val hints = HashMap<EncodeHintType, Any>().apply {
            put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H)
            put(EncodeHintType.MARGIN, 1)
            put(EncodeHintType.QR_VERSION, -1)
        }

        val writer = QRCodeWriter()
        val bitMatrix: BitMatrix = writer.encode(
            config.content,
            BarcodeFormat.QR_CODE,
            config.size,
            config.size,
            hints
        )

        val width = bitMatrix.width
        val height = bitMatrix.height
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)

        for (x in 0 until width) {
            for (y in 0 until height) {
                bitmap.setPixel(
                    x, y,
                    if (bitMatrix[x, y]) config.foregroundColor.toInt()
                    else config.backgroundColor.toInt()
                )
            }
        }

        return addRoundedCorners(bitmap, config.cornerRadius)
    }

    fun generateGradientBitmap(config: QRGenerateConfig): Bitmap {
        val hints = HashMap<EncodeHintType, Any>().apply {
            put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H)
            put(EncodeHintType.MARGIN, 1)
        }

        val writer = QRCodeWriter()
        val bitMatrix = writer.encode(
            config.content,
            BarcodeFormat.QR_CODE,
            config.size,
            config.size,
            hints
        )

        val width = bitMatrix.width
        val height = bitMatrix.height
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Background
        canvas.drawColor(config.backgroundColor.toInt())

        // Gradient paint for QR modules
        val paint = Paint().apply {
            shader = LinearGradient(
                0f, 0f,
                width.toFloat(), height.toFloat(),
                0xFF6C63FF.toInt(),
                0xFFE94560.toInt(),
                Shader.TileMode.CLAMP
            )
            isAntiAlias = true
        }

        val moduleSize = width / 25f
        for (x in 0 until width) {
            for (y in 0 until height) {
                if (bitMatrix[x, y]) {
                    bitmap.setPixel(x, y, Color.TRANSPARENT)
                }
            }
        }

        // Draw colored modules
        val tempBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val tempCanvas = Canvas(tempBitmap)
        for (x in 0 until 25) {
            for (y in 0 until 25) {
                if (bitMatrix[x * (width / 25), y * (height / 25)]) {
                    tempCanvas.drawRect(
                        x * moduleSize,
                        y * moduleSize,
                        (x + 1) * moduleSize,
                        (y + 1) * moduleSize,
                        paint
                    )
                }
            }
        }

        val result = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val resultCanvas = Canvas(result)
        resultCanvas.drawBitmap(bitmap, 0f, 0f, null)
        resultCanvas.drawBitmap(tempBitmap, 0f, 0f, null)

        return addRoundedCorners(result, config.cornerRadius)
    }

    private fun addRoundedCorners(bitmap: Bitmap, radius: Float): Bitmap {
        if (radius <= 0f) return bitmap

        val size = bitmap.width
        val cornerRadiusPx = size * radius
        val output = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)

        val paint = Paint().apply {
            isAntiAlias = true
            shader = android.graphics.BitmapShader(
                bitmap,
                Shader.TileMode.CLAMP,
                Shader.TileMode.CLAMP
            )
        }

        canvas.drawRoundRect(
            0f, 0f,
            size.toFloat(), size.toFloat(),
            cornerRadiusPx, cornerRadiusPx,
            paint
        )

        return output
    }

    fun saveBitmap(context: Context, bitmap: Bitmap, filename: String): File {
        val file = File(context.cacheDir, "$filename.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        return file
    }

    fun detectQRType(content: String): QRType {
        return when {
            content.startsWith("WIFI:", ignoreCase = true) -> QRType.WIFI
            content.startsWith("BEGIN:VCARD", ignoreCase = true) -> QRType.CONTACT
            content.startsWith("mailto:", ignoreCase = true) ||
                content.matches(Regex("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) -> QRType.EMAIL
            content.startsWith("tel:", ignoreCase = true) ||
                content.matches(Regex("^\\+?[0-9\\s\\-()]{7,}$")) -> QRType.PHONE
            content.startsWith("sms:", ignoreCase = true) ||
                content.startsWith("smsto:", ignoreCase = true) -> QRType.SMS
            content.startsWith("geo:", ignoreCase = true) -> QRType.LOCATION
            content.startsWith("BEGIN:VEVENT", ignoreCase = true) -> QRType.EVENT
            content.startsWith("http://", ignoreCase = true) ||
                content.startsWith("https://", ignoreCase = true) -> QRType.URL
            else -> QRType.TEXT
        }
    }
}
