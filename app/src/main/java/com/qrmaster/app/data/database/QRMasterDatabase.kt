package com.qrmaster.app.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.qrmaster.app.data.model.QRHistoryItem

@Database(
    entities = [QRHistoryItem::class],
    version = 1,
    exportSchema = false
)
abstract class QRMasterDatabase : RoomDatabase() {
    abstract fun qrHistoryDao(): QRHistoryDao
}
