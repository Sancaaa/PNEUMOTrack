package com.sancasite.pneumotrack.data.db

import androidx.room.Embedded
import androidx.room.Relation

/**
 * A recording joined with its analysis result (null until the server responds).
 */
data class RecordingWithResult(
    @Embedded val recording: RecordingEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "recordingId"
    )
    val result: ResultEntity?
)
