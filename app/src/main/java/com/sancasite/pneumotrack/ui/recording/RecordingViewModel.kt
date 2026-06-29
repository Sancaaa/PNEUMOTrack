package com.sancasite.pneumotrack.ui.recording

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sancasite.pneumotrack.data.audio.AudioRecorder
import com.sancasite.pneumotrack.data.audio.RecordingFiles
import com.sancasite.pneumotrack.data.db.RecordingEntity
import com.sancasite.pneumotrack.data.db.RecordingStatus
import com.sancasite.pneumotrack.data.repository.RecordingRepository
import com.sancasite.pneumotrack.work.UploadResultWorker
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class RecordingViewModel(
    app: Application,
    private val repository: RecordingRepository
) : AndroidViewModel(app) {

    private val recorder = AudioRecorder()

    val state: StateFlow<AudioRecorder.State> = recorder.state
    val amplitudes: StateFlow<List<Float>> = recorder.amplitudes
    val elapsedMs: StateFlow<Long> = recorder.elapsedMs

    private var currentId: String? = null

    /** Starts a fresh capture session; returns false if the mic can't be opened. */
    fun start(): Boolean {
        val id = UUID.randomUUID().toString()
        currentId = id
        val file = RecordingFiles.wavFile(getApplication(), id)
        return recorder.start(file)
    }

    fun togglePause() {
        when (recorder.state.value) {
            AudioRecorder.State.RECORDING -> recorder.pause()
            AudioRecorder.State.PAUSED -> recorder.resume()
            else -> Unit
        }
    }

    /**
     * Stops capture, persists the recording, and enqueues upload.
     * Returns the recordingId, or null if the clip was too short (rejected).
     */
    fun stopAndSubmit(onResult: (String?) -> Unit) {
        val id = currentId
        val result = recorder.stop()
        if (id == null || result == null || result.durationMs < MIN_DURATION_MS) {
            // Too short / nothing captured — discard the file.
            id?.let { RecordingFiles.wavFile(getApplication(), it).delete() }
            currentId = null
            onResult(null)
            return
        }

        val entity = RecordingEntity(
            id = id,
            filePath = RecordingFiles.wavFile(getApplication(), id).absolutePath,
            createdAt = System.currentTimeMillis(),
            durationMs = result.durationMs,
            status = RecordingStatus.PENDING
        )
        viewModelScope.launch {
            repository.createPending(entity)
            UploadResultWorker.enqueue(getApplication(), id)
            currentId = null
            onResult(id)
        }
    }

    fun cancel() {
        recorder.cancel()
        currentId?.let { RecordingFiles.wavFile(getApplication(), it).delete() }
        currentId = null
    }

    override fun onCleared() {
        super.onCleared()
        if (recorder.state.value == AudioRecorder.State.RECORDING ||
            recorder.state.value == AudioRecorder.State.PAUSED
        ) {
            recorder.cancel()
        }
    }

    class Factory(
        private val app: Application,
        private val repository: RecordingRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            RecordingViewModel(app, repository) as T
    }

    companion object {
        private const val MIN_DURATION_MS = 1_000L
    }
}
