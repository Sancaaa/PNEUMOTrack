package com.sancasite.pneumotrack.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sancasite.pneumotrack.data.prefs.UserPreferences
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val childName: String = UserPreferences.DEFAULT_CHILD_NAME,
    val notificationsEnabled: Boolean = true,
    val totalRecordings: Int = 0
)

class ProfileViewModel(
    private val prefs: UserPreferences,
    countFlow: kotlinx.coroutines.flow.Flow<Int>
) : ViewModel() {

    val state: StateFlow<ProfileUiState> =
        combine(prefs.childName, prefs.notificationsEnabled, countFlow) { name, notif, count ->
            ProfileUiState(name, notif, count)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState())

    fun setChildName(name: String) {
        viewModelScope.launch { prefs.setChildName(name.ifBlank { UserPreferences.DEFAULT_CHILD_NAME }) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefs.setNotificationsEnabled(enabled) }
    }

    class Factory(
        private val prefs: UserPreferences,
        private val countFlow: kotlinx.coroutines.flow.Flow<Int>
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            ProfileViewModel(prefs, countFlow) as T
    }
}
