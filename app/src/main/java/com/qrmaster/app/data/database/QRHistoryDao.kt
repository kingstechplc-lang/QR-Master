package com.qrmaster.app.data.database

import androidx.room.*
import com.qrmaster.app.data.model.QRHistoryItem
import com.qrmaster.app.data.model.QRType
import kotlinx.coroutines.flow.Flow

@Dao
interface QRHistoryDao {
    @Query("SELECT * FROM qr_history ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<QRHistoryItem>>

    @Query("SELECT * FROM qr_history WHERE isFavorite = 1 ORDER BY timestamp DESC")
    fun getFavorites(): Flow<List<QRHistoryItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: QRHistoryItem): Long

    @Delete
    suspend fun delete(item: QRHistoryItem)

    @Query("DELETE FROM qr_history")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM qr_history")
    fun getCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM qr_history WHERE isFavorite = 1")
    fun getFavoriteCount(): Flow<Int>

    @Update
    suspend fun update(item: QRHistoryItem)

    // Analytics
    @Query("SELECT COUNT(*) FROM qr_history WHERE type = :type")
    fun getCountByType(type: QRType): Flow<Int>

    @Query("SELECT type, COUNT(*) as count FROM qr_history GROUP BY type ORDER BY count DESC")
    fun getTypeDistribution(): Flow<List<TypeCount>>

    @Query("SELECT COUNT(*) FROM qr_history WHERE timestamp > :since")
    fun getCountSince(since: Long): Flow<Int>

    @Query("SELECT * FROM qr_history ORDER BY timestamp DESC LIMIT :limit")
    fun getRecent(limit: Int): Flow<List<QRHistoryItem>>
}

data class TypeCount(
    val type: QRType,
    val count: Int
)
