package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "analytics_stats")
data class AnalyticsStat(
    @PrimaryKey val id: Int = 1,
    val totalCleanedCount: Int = 14,
    val watermarksRemovedCount: Int = 8,
    val backgroundsRemovedCount: Int = 4,
    val objectsErasedCount: Int = 2,
    val totalStorageSavedBytes: Long = 1024L * 1024L * 42L, // 42 MB default saved
    val averageProcessingMs: Long = 180L,
    val syncStatusText: String = "All synced to cloud",
    val lastSyncTimeMs: Long = System.currentTimeMillis()
)
