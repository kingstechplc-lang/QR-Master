package com.qrmaster.app.data.repository

import com.qrmaster.app.data.database.QRHistoryDao
import com.qrmaster.app.data.database.TypeCount
import com.qrmaster.app.data.model.QRHistoryItem
import com.qrmaster.app.data.model.QRType
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QRHistoryRepository @Inject constructor(
    private val dao: QRHistoryDao
) {
    fun getAllHistory(): Flow<List<QRHistoryItem>> = dao.getAllHistory()
    fun getFavorites(): Flow<List<QRHistoryItem>> = dao.getFavorites()
    fun getCount(): Flow<Int> = dao.getCount()
    fun getFavoriteCount(): Flow<Int> = dao.getFavoriteCount()
    fun getRecent(limit: Int = 10): Flow<List<QRHistoryItem>> = dao.getRecent(limit)

    // Analytics
    fun getCountByType(type: QRType): Flow<Int> = dao.getCountByType(type)
    fun getTypeDistribution(): Flow<List<TypeCount>> = dao.getTypeDistribution()
    fun getCountSince(since: Long): Flow<Int> = dao.getCountSince(since)

    suspend fun insert(item: QRHistoryItem): Long = dao.insert(item)
    suspend fun delete(item: QRHistoryItem) = dao.delete(item)
    suspend fun deleteAll() = dao.deleteAll()
    suspend fun toggleFavorite(item: QRHistoryItem) {
        dao.update(item.copy(isFavorite = !item.isFavorite))
    }
}
