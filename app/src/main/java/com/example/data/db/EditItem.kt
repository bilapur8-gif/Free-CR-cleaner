package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ToolType {
    WATERMARK_REMOVER,
    OBJECT_ERASER,
    BACKGROUND_REMOVER,
    COLOR_CLEANUP,
    BATCH_CLEANER
}

@Entity(tableName = "edit_history")
data class EditItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val originalUri: String,
    val processedUri: String,
    val toolType: ToolType,
    val timestamp: Long = System.currentTimeMillis(),
    val processingTimeMs: Long = 250,
    val fileSizeBytes: Long = 1024 * 512,
    val isSynced: Boolean = true,
    val isFavorite: Boolean = false,
    val notes: String = ""
)
