package com.example.data.repository

import com.example.data.db.*
import kotlinx.coroutines.flow.Flow

class AppRepository(private val appDao: AppDao) {

    val allEdits: Flow<List<EditItem>> = appDao.getAllEdits()
    val analyticsStats: Flow<AnalyticsStat?> = appDao.getAnalytics()
    val notifications: Flow<List<NotificationItem>> = appDao.getAllNotifications()

    suspend fun saveEdit(editItem: EditItem): Long {
        return appDao.insertEdit(editItem)
    }

    suspend fun deleteEdit(id: Long) {
        appDao.deleteEdit(id)
    }

    suspend fun clearHistory() {
        appDao.clearHistory()
    }

    suspend fun recordProcessingStat(toolType: ToolType, processingTimeMs: Long, fileSizeBytes: Long) {
        val current = appDao.getAnalytics()
        // Default base stat
        val base = AnalyticsStat(
            totalCleanedCount = 1,
            watermarksRemovedCount = if (toolType == ToolType.WATERMARK_REMOVER) 1 else 0,
            backgroundsRemovedCount = if (toolType == ToolType.BACKGROUND_REMOVER) 1 else 0,
            objectsErasedCount = if (toolType == ToolType.OBJECT_ERASER) 1 else 0,
            totalStorageSavedBytes = fileSizeBytes,
            averageProcessingMs = processingTimeMs
        )
        appDao.updateAnalytics(base)
    }

    suspend fun updateAnalyticsStat(stat: AnalyticsStat) {
        appDao.updateAnalytics(stat)
    }

    suspend fun addNotification(title: String, message: String, category: String = "UPDATE") {
        val item = NotificationItem(
            title = title,
            message = message,
            category = category,
            timestamp = System.currentTimeMillis()
        )
        appDao.insertNotification(item)
    }

    suspend fun markNotificationRead(id: Long) {
        appDao.markNotificationRead(id)
    }

    suspend fun clearNotifications() {
        appDao.clearNotifications()
    }
}
