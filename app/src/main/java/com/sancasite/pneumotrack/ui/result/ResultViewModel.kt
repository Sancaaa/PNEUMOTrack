package com.sancasite.pneumotrack.ui.result

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sancasite.pneumotrack.data.db.RecordingStatus
import com.sancasite.pneumotrack.data.db.RecordingWithResult
import com.sancasite.pneumotrack.data.repository.RecordingRepository
import com.sancasite.pneumotrack.work.UploadResultWorker
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ResultViewModel(
    app: Application,
    private val repository: RecordingRepository,
    private val recordingId: String
) : AndroidViewModel(app) {

    val recording: StateFlow<RecordingWithResult?> =
        repository.observe(recordingId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Re-queue a failed upload for another attempt. */
    fun retry() {
        viewModelScope.launch {
            repository.markStatus(recordingId, RecordingStatus.PENDING)
            UploadResultWorker.enqueue(getApplication(), recordingId)
        }
    }

    class Factory(
        private val app: Application,
        private val repository: RecordingRepository,
        private val recordingId: String
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            ResultViewModel(app, repository, recordingId) as T
    }
}
