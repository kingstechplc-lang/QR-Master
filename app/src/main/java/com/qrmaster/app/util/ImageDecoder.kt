package com.qrmaster.app.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

object ImageDecoder {

    suspend fun decodeQRFromUri(context: Context, uri: Uri): List<DecodedQR> {
        return try {
            val image = InputImage.fromFilePath(context, uri)
            val scanner = BarcodeScanning.getClient()

            val barcodes = suspendCancellableCoroutine { cont ->
                scanner.process(image)
                    .addOnSuccessListener { results -> cont.resume(results) }
                    .addOnFailureListener { cont.resume(emptyList()) }
            }

            barcodes.mapNotNull { barcode ->
                val content = barcode.rawValue ?: return@mapNotNull null
                DecodedQR(
                    content = content,
                    type = QRCodeGenerator.detectQRType(content),
                    format = barcode.format,
                    valueType = barcode.valueType
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun decodeQRFromBitmap(bitmap: Bitmap): List<DecodedQR> {
        return try {
            val image = InputImage.fromBitmap(bitmap, 0)
            val scanner = BarcodeScanning.getClient()

            val barcodes = suspendCancellableCoroutine { cont ->
                scanner.process(image)
                    .addOnSuccessListener { results -> cont.resume(results) }
                    .addOnFailureListener { cont.resume(emptyList()) }
            }

            barcodes.mapNotNull { barcode ->
                val content = barcode.rawValue ?: return@mapNotNull null
                DecodedQR(
                    content = content,
                    type = QRCodeGenerator.detectQRType(content),
                    format = barcode.format,
                    valueType = barcode.valueType
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun createCompositeImage(
        bitmaps: List<Bitmap>,
        columns: Int = 2,
        spacing: Int = 16,
        backgroundColor: Int = 0xFF1A1A2E.toInt()
    ): Bitmap {
        if (bitmaps.isEmpty()) return Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)

        val rows = (bitmaps.size + columns - 1) / columns
        val cellSize = bitmaps.maxOfOrNull { maxOf(it.width, it.height) } ?: 256
        val totalWidth = columns * cellSize + (columns - 1) * spacing + spacing * 2
        val totalHeight = rows * cellSize + (rows - 1) * spacing + spacing * 2

        val composite = Bitmap.createBitmap(totalWidth, totalHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(composite)
        canvas.drawColor(backgroundColor)

        bitmaps.forEachIndexed { index, bitmap ->
            val col = index % columns
            val row = index / columns
            val x = spacing + col * (cellSize + spacing) + (cellSize - bitmap.width) / 2
            val y = spacing + row * (cellSize + spacing) + (cellSize - bitmap.height) / 2
            canvas.drawBitmap(bitmap, x.toFloat(), y.toFloat(), null)
        }

        return composite
    }
}

data class DecodedQR(
    val content: String,
    val type: com.qrmaster.app.data.model.QRType,
    val format: Int,
    val valueType: Int
)
