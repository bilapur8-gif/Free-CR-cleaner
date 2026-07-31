package com.example.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {

    // Edit History Queries
    @Query("SELECT * FROM edit_history ORDER BY timestamp DESC")
    fun getAllEdits(): Flow<List<EditItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEdit(editItem: EditItem): Long

    @Query("DELETE FROM edit_history WHERE id = :id")
    suspend fun deleteEdit(id: Long)

    @Query("DELETE FROM edit_history")
    suspend fun clearHistory()

    // Analytics Queries
    @Query("SELECT * FROM analytics_stats WHERE id = 1")
    fun getAnalytics(): Flow<AnalyticsStat?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateAnalytics(stat: AnalyticsStat)

    // Notifications Queries
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getAllNotifications(): Flow<List<NotificationItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationItem)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markNotificationRead(id: Long)

    @Query("DELETE FROM notifications")
    suspend fun clearNotifications()
}
