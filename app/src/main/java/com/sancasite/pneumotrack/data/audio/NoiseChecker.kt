package com.sancasite.pneumotrack.data.audio

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlin.coroutines.coroutineContext
import kotlin.math.sqrt

/**
 * Samples the mic briefly to estimate ambient noise for the Recording Guidance
 * screen. Advisory only — never blocks recording. Uses its own short-lived
 * AudioRecord, fully released before the real capture session starts.
 */
object NoiseChecker {

    private const val SAMPLE_RATE = 44_100
    private const val CHANNEL = AudioFormat.CHANNEL_IN_MONO
    private const val FORMAT = AudioFormat.ENCODING_PCM_16BIT

    /**
     * Captures ~[durationMs] of audio and returns a 0..1 noise level where 0 is
     * quiet ("Okay") and 1 is loud ("Too Noisy").
     */
    @SuppressLint("MissingPermission") // caller guarantees RECORD_AUDIO is granted
    suspend fun measure(durationMs: Long = 1500): Float = withContext(Dispatchers.IO) {
        val minBuf = AudioRecord.getMinBufferSize(SAMPLE_RATE, CHANNEL, FORMAT)
        if (minBuf <= 0) return@withContext 0f

        val record = runCatching {
            AudioRecord(MediaRecorder.AudioSource.MIC, SAMPLE_RATE, CHANNEL, FORMAT, minBuf * 2)
        }.getOrNull() ?: return@withContext 0f

        if (record.state != AudioRecord.STATE_INITIALIZED) {
            record.release()
            return@withContext 0f
        }

        val buffer = ShortArray(minBuf)
        var sumSquares = 0.0
        var count = 0L
        val deadline = System.currentTimeMillis() + durationMs

        record.startRecording()
        try {
            while (coroutineContext.isActive && System.currentTimeMillis() < deadline) {
                val read = record.read(buffer, 0, buffer.size)
                for (i in 0 until read) {
                    val s = buffer[i].toDouble()
                    sumSquares += s * s
                    count++
                }
            }
        } finally {
            runCatching { record.stop() }
            record.release()
        }

        if (count == 0L) return@withContext 0f
        val rms = sqrt(sumSquares / count) / Short.MAX_VALUE
        // Map a useful loudness band onto 0..1 (RMS ~0.3 already counts as noisy).
        (rms / NOISY_RMS).toFloat().coerceIn(0f, 1f)
    }

    private const val NOISY_RMS = 0.3
}
