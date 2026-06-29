package com.sancasite.pneumotrack.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sancasite.pneumotrack.data.db.RecordingWithResult
import com.sancasite.pneumotrack.data.prefs.UserPreferences
import com.sancasite.pneumotrack.data.repository.RecordingRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val childName: String = UserPreferences.DEFAULT_CHILD_NAME,
    val latest: RecordingWithResult? = null,
    val recent: List<RecordingWithResult> = emptyList(),
    val totalCount: Int = 0
)

class HomeViewModel(
    repository: RecordingRepository,
    prefs: UserPreferences
) : ViewModel() {

    val state: StateFlow<HomeUiState> =
        combine(
            prefs.childName,
            repository.observeAll(),
            repository.observeCount()
        ) { name, all, count ->
            HomeUiState(
                childName = name,
                latest = all.firstOrNull(),
                recent = all.take(3),
                totalCount = count
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    class Factory(
        private val repository: RecordingRepository,
        private val prefs: UserPreferences
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            HomeViewModel(repository, prefs) as T
    }
}
