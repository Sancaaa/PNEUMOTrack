package com.sancasite.pneumotrack.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recordings")
data class RecordingEntity(
    @PrimaryKey val id: String,           // UUID
    val filePath: String,                 // absolute path inside filesDir
    val createdAt: Long,                  // epoch millis
    val durationMs: Long,
    val status: RecordingStatus
)
