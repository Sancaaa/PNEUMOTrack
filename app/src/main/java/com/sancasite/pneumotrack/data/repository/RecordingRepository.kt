package com.sancasite.pneumotrack.data.repository

import com.sancasite.pneumotrack.data.db.RecordingDao
import com.sancasite.pneumotrack.data.db.RecordingEntity
import com.sancasite.pneumotrack.data.db.RecordingStatus
import com.sancasite.pneumotrack.data.db.RecordingWithResult
import com.sancasite.pneumotrack.data.db.ResultEntity
import com.sancasite.pneumotrack.data.network.PneumoApi
import kotlinx.coroutines.flow.Flow
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

/**
 * Single source of truth for recordings + their analysis results.
 * Coordinates Room (local state) with the server (analysis).
 */
class RecordingRepository(
    private val dao: RecordingDao,
    private val api: PneumoApi
) {

    // ---- Reactive reads (consumed by the UI) ----

    fun observeAll(): Flow<List<RecordingWithResult>> = dao.observeAllWithResult()

    fun observeLatest(): Flow<RecordingWithResult?> = dao.observeLatestWithResult()

    fun observe(id: String): Flow<RecordingWithResult?> = dao.observeWithResult(id)

    fun observeCount(): Flow<Int> = dao.observeCount()

    // ---- Writes ----

    /** Persists a freshly finalized recording in PENDING state, ready for upload. */
    suspend fun createPending(recording: RecordingEntity) {
        dao.upsertRecording(recording)
    }

    suspend fun getRecording(id: String): RecordingEntity? = dao.getRecording(id)

    suspend fun markStatus(id: String, status: RecordingStatus) {
        dao.updateStatus(id, status)
    }

    suspend fun deleteRecording(id: String) {
        dao.getRecording(id)?.let { File(it.filePath).delete() }
        dao.deleteRecording(id)
    }

    /**
     * Uploads the recording's WAV file to the server and stores the parsed result.
     * Returns an [UploadOutcome]; the caller (worker) decides retry vs. permanent fail.
     */
    suspend fun uploadAndAnalyze(recordingId: String): UploadOutcome {
        val recording = dao.getRecording(recordingId)
            ?: return UploadOutcome.PermanentFailure("Recording not found")

        val file = File(recording.filePath)
        if (!file.exists() || file.length() == 0L) {
            dao.updateStatus(recordingId, RecordingStatus.FAILED)
            return UploadOutcome.PermanentFailure("Audio file missing")
        }

        dao.updateStatus(recordingId, RecordingStatus.UPLOADING)

        val part = MultipartBody.Part.createFormData(
            name = "audio",
            filename = file.name,
            body = file.asRequestBody("audio/wav".toMediaType())
        )

        return try {
            val response = api.predict(part)
            if (!response.isSuccess) {
                // Server reached but reported an internal/analysis error (HTTP 200, status="error").
                // Not retryable — the same audio will fail again.
                dao.updateStatus(recordingId, RecordingStatus.FAILED)
                UploadOutcome.PermanentFailure(response.status ?: "Analysis failed")
            } else {
                dao.upsertResult(
                    ResultEntity(
                        recordingId = recordingId,
                        finalLabel = response.prediction!!,
                        confidence = response.confidence ?: 0f,
                        nChunks = response.chunks ?: 0,
                        svmLabel = response.svm?.label ?: "",
                        svmScore = response.svm?.score ?: 0f,
                        aeLabel = response.autoencoder?.label ?: "",
                        aeError = response.autoencoder?.error ?: 0f,
                        aeThreshold = response.autoencoder?.threshold ?: 0f
                    )
                )
                dao.updateStatus(recordingId, RecordingStatus.SUCCESS)
                UploadOutcome.Success(response.prediction)
            }
        } catch (e: Exception) {
            // Network/timeout/connectivity — retryable. Keep status UPLOADING so the
            // UI keeps showing progress; WorkManager will retry with backoff.
            UploadOutcome.RetryableFailure(e.message ?: "Network error")
        }
    }

    sealed interface UploadOutcome {
        data class Success(val prediction: String) : UploadOutcome
        data class RetryableFailure(val reason: String) : UploadOutcome
        data class PermanentFailure(val reason: String) : UploadOutcome
    }
}
