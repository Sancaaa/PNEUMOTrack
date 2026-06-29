package com.sancasite.pneumotrack.data.audio

import android.media.MediaPlayer
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

/**
 * Process-wide single-stream playback for recorded WAV files. Only one clip
 * plays at a time; [playingId] lets any screen reflect which row is active.
 */
class AudioPlayer {

    private val _playingId = MutableStateFlow<String?>(null)
    val playingId: StateFlow<String?> = _playingId.asStateFlow()

    private var player: MediaPlayer? = null

    /** Plays the file if idle/another clip is active; stops it if it's already playing. */
    fun toggle(id: String, filePath: String) {
        if (_playingId.value == id) {
            stop()
            return
        }
        stop()

        val file = File(filePath)
        if (!file.exists()) return

        player = MediaPlayer().apply {
            try {
                setDataSource(file.absolutePath)
                setOnCompletionListener { stop() }
                setOnErrorListener { _, _, _ -> stop(); true }
                prepare()
                start()
                _playingId.value = id
            } catch (e: Exception) {
                Log.e(TAG, "Playback failed for $filePath", e)
                releaseInternal()
            }
        }
    }

    fun stop() {
        releaseInternal()
        _playingId.value = null
    }

    private fun releaseInternal() {
        player?.let {
            runCatching { if (it.isPlaying) it.stop() }
            it.release()
        }
        player = null
    }

    companion object {
        private const val TAG = "AudioPlayer"
    }
}
