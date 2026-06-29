package com.sancasite.pneumotrack.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "results",
    foreignKeys = [
        ForeignKey(
            entity = RecordingEntity::class,
            parentColumns = ["id"],
            childColumns = ["recordingId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ResultEntity(
    @PrimaryKey val recordingId: String,
    val finalLabel: String,        // "Pneumonia" | "Bukan Pneumonia"
    val confidence: Float,
    val nChunks: Int,
    val svmLabel: String,
    val svmScore: Float,
    val aeLabel: String,
    val aeError: Float,
    val aeThreshold: Float
) {
    /** True when the server flagged a pneumonia signal — drives the red danger theme. */
    val isPneumonia: Boolean
        get() = finalLabel.equals("Pneumonia", ignoreCase = true)
}
