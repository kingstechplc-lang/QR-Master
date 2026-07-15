package com.qrmaster.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class QRType {
    TEXT, URL, WIFI, CONTACT, EMAIL, PHONE, SMS, LOCATION, EVENT
}

@Entity(tableName = "qr_history")
data class QRHistoryItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val content: String,
    val type: QRType,
    val timestamp: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false
)

data class QRGenerateConfig(
    val content: String,
    val type: QRType = QRType.TEXT,
    val size: Int = 512,
    val foregroundColor: Long = 0xFF000000,
    val backgroundColor: Long = 0xFFFFFFFF,
    val logoSize: Float = 0.2f,
    val cornerRadius: Float = 0.1f
)

data class ScanResult(
    val content: String,
    val type: QRType,
    val timestamp: Long = System.currentTimeMillis()
)
