package com.sancasite.pneumotrack.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "user_prefs")

/**
 * Lightweight per-device settings: the single child's profile and feature flags.
 */
class UserPreferences(private val context: Context) {

    private object Keys {
        val CHILD_NAME = stringPreferencesKey("child_name")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val HAS_SEEN_GUIDANCE = booleanPreferencesKey("has_seen_recording_guidance")
    }

    val childName: Flow<String> = context.dataStore.data
        .map { it[Keys.CHILD_NAME] ?: DEFAULT_CHILD_NAME }

    val notificationsEnabled: Flow<Boolean> = context.dataStore.data
        .map { it[Keys.NOTIFICATIONS_ENABLED] ?: true }

    val hasSeenGuidance: Flow<Boolean> = context.dataStore.data
        .map { it[Keys.HAS_SEEN_GUIDANCE] ?: false }

    suspend fun setChildName(name: String) {
        context.dataStore.edit { it[Keys.CHILD_NAME] = name }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setHasSeenGuidance(seen: Boolean) {
        context.dataStore.edit { it[Keys.HAS_SEEN_GUIDANCE] = seen }
    }

    companion object {
        const val DEFAULT_CHILD_NAME = "Arunika"
    }
}
