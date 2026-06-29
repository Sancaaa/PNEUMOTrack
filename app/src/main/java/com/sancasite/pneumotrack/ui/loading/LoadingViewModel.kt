package com.sancasite.pneumotrack.ui.loading

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sancasite.pneumotrack.data.db.RecordingWithResult
import com.sancasite.pneumotrack.data.repository.RecordingRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class LoadingViewModel(
    repository: RecordingRepository,
    recordingId: String
) : ViewModel() {

    val recording: StateFlow<RecordingWithResult?> =
        repository.observe(recordingId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    class Factory(
        private val repository: RecordingRepository,
        private val recordingId: String
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            LoadingViewModel(repository, recordingId) as T
    }
}
