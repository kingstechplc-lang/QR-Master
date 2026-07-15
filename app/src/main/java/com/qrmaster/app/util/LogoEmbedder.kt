package com.qrmaster.app.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import java.io.File
import java.io.FileOutputStream

object LogoEmbedder {

    fun embedLogo(
        qrBitmap: Bitmap,
        logo: Bitmap,
        logoScale: Float = 0.2f,
        logoPadding: Float = 0.05f
    ): Bitmap {
        val size = qrBitmap.width
        val logoSize = (size * logoScale).toInt()
        val padding = (size * logoPadding).toInt()

        val scaledLogo = Bitmap.createScaledBitmap(logo, logoSize, logoSize, true)

        val output = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)

        // Draw QR code
        canvas.drawBitmap(qrBitmap, 0f, 0f, null)

        // Draw white background for logo
        val bgPaint = Paint().apply {
            isAntiAlias = true
            color = android.graphics.Color.WHITE
            style = Paint.Style.FILL
        }
        val bgRect = RectF(
            (size - logoSize - padding * 2) / 2f,
            (size - logoSize - padding * 2) / 2f,
            (size + logoSize + padding * 2) / 2f,
            (size + logoSize + padding * 2) / 2f
        )
        canvas.drawRoundRect(bgRect, 16f, 16f, bgPaint)

        // Draw logo
        val logoLeft = (size - logoSize) / 2f
        val logoTop = (size - logoSize) / 2f
        canvas.drawBitmap(scaledLogo, logoLeft, logoTop, null)

        scaledLogo.recycle()
        return output
    }

    fun getBuiltInLogos(): List<LogoItem> = listOf(
        LogoItem("none", "No Logo", null),
        LogoItem("star", "Star", drawStar()),
        LogoItem("heart", "Heart", drawHeart()),
        LogoItem("check", "Check", drawCheck()),
        LogoItem("bolt", "Bolt", drawBolt()),
    )

    private fun drawStar(): Bitmap {
        val size = 128
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint().apply {
            isAntiAlias = true
            color = 0xFF6C63FF.toInt()
            style = Paint.Style.FILL
        }
        val path = android.graphics.Path()
        val cx = size / 2f
        val cy = size / 2f
        val outerRadius = size * 0.4f
        val innerRadius = size * 0.18f
        for (i in 0 until 10) {
            val angle = Math.toRadians((i * 36 - 90).toDouble())
            val radius = if (i % 2 == 0) outerRadius else innerRadius
            val x = cx + (radius * kotlin.math.cos(angle)).toFloat()
            val y = cy + (radius * kotlin.math.sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        canvas.drawPath(path, paint)
        return bitmap
    }

    private fun drawHeart(): Bitmap {
        val size = 128
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint().apply {
            isAntiAlias = true
            color = 0xFFE94560.toInt()
            style = Paint.Style.FILL
        }
        val path = android.graphics.Path()
        path.moveTo(size / 2f, size * 0.85f)
        path.cubicTo(
            size * 0.1f, size * 0.55f,
            size * 0.1f, size * 0.15f,
            size * 0.5f, size * 0.35f
        )
        path.cubicTo(
            size * 0.9f, size * 0.15f,
            size * 0.9f, size * 0.55f,
            size / 2f, size * 0.85f
        )
        canvas.drawPath(path, paint)
        return bitmap
    }

    private fun drawCheck(): Bitmap {
        val size = 128
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint().apply {
            isAntiAlias = true
            color = 0xFF4CAF50.toInt()
            style = Paint.Style.STROKE
            strokeWidth = 12f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val path = android.graphics.Path()
        path.moveTo(size * 0.25f, size * 0.5f)
        path.lineTo(size * 0.45f, size * 0.7f)
        path.lineTo(size * 0.75f, size * 0.3f)
        canvas.drawPath(path, paint)
        return bitmap
    }

    private fun drawBolt(): Bitmap {
        val size = 128
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint().apply {
            isAntiAlias = true
            color = 0xFFFFEB3B.toInt()
            style = Paint.Style.FILL
        }
        val path = android.graphics.Path()
        path.moveTo(size * 0.55f, size * 0.1f)
        path.lineTo(size * 0.3f, size * 0.55f)
        path.lineTo(size * 0.5f, size * 0.55f)
        path.lineTo(size * 0.4f, size * 0.9f)
        path.lineTo(size * 0.75f, size * 0.4f)
        path.lineTo(size * 0.55f, size * 0.4f)
        path.close()
        canvas.drawPath(path, paint)
        return bitmap
    }
}

data class LogoItem(
    val id: String,
    val name: String,
    val bitmap: Bitmap?
)
