package com.sancasite.pneumotrack

import android.content.Context
import com.sancasite.pneumotrack.data.audio.AudioPlayer
import com.sancasite.pneumotrack.data.db.PneumoDatabase
import com.sancasite.pneumotrack.data.network.NetworkModule
import com.sancasite.pneumotrack.data.network.PneumoApi
import com.sancasite.pneumotrack.data.prefs.UserPreferences
import com.sancasite.pneumotrack.data.repository.RecordingRepository

/**
 * Manual dependency container — lightweight alternative to Hilt for an app of
 * this size. Singletons live for the process lifetime, created lazily.
 */
class AppContainer(private val appContext: Context) {

    private val database: PneumoDatabase by lazy { PneumoDatabase.getInstance(appContext) }

    private val api: PneumoApi by lazy { NetworkModule.createApi(enableLogging = BuildConfig.DEBUG) }

    val userPreferences: UserPreferences by lazy { UserPreferences(appContext) }

    val recordingRepository: RecordingRepository by lazy {
        RecordingRepository(database.recordingDao(), api)
    }

    val audioPlayer: AudioPlayer by lazy { AudioPlayer() }
}
