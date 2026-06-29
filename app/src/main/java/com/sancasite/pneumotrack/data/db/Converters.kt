package com.sancasite.pneumotrack.data.db

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromStatus(status: RecordingStatus): String = status.name

    @TypeConverter
    fun toStatus(value: String): RecordingStatus = RecordingStatus.valueOf(value)
}
