package com.sancasite.pneumotrack.data.db

/**
 * Lifecycle of a recording from creation through server analysis.
 *
 * PENDING   -> file finalized, upload work enqueued, not yet started
 * UPLOADING -> worker is actively uploading/processing
 * SUCCESS   -> server returned a result, [ResultEntity] written
 * FAILED    -> upload/analysis failed permanently (retryable by user)
 */
enum class RecordingStatus {
    PENDING,
    UPLOADING,
    SUCCESS,
    FAILED
}
