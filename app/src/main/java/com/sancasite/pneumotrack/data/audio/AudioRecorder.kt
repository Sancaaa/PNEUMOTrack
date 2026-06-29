package com.sancasite.pneumotrack.data.audio

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.io.File
import kotlin.coroutines.coroutineContext
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Raw-PCM microphone capture backed by [AudioRecord].
 *
 * Why AudioRecord (not MediaRecorder): we need direct access to the sample
 * stream to (a) write a clean WAV and (b) render a live waveform — without
 * decoding an encoded container. Device-side effects (AGC/NS) are intentionally
 * left off; the server runs its own noise-reduction pipeline tuned for raw input.
 *
 * Pause is implemented by keeping the AudioRecord session draining (so its
 * internal buffer never overflows) while gating the write-to-file step —
 * AudioRecord has no native pause().
 */
class AudioRecorder {

    enum class State { IDLE, RECORDING, PAUSED, STOPPED }

    private val _state = MutableStateFlow(State.IDLE)
    val state: StateFlow<State> = _state.asStateFlow()

    /** Rolling, normalized (0..1) RMS bars for the live waveform view. */
    private val _amplitudes = MutableStateFlow<List<Float>>(emptyList())
    val amplitudes: StateFlow<List<Float>> = _amplitudes.asStateFlow()

    private val _elapsedMs = MutableStateFlow(0L)
    val elapsedMs: StateFlow<Long> = _elapsedMs.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var recordJob: Job? = null
    private var audioRecord: AudioRecord? = null
    private var writer: WavWriter? = null

    @Volatile private var paused = false

    var sampleRate: Int = DEFAULT_SAMPLE_RATE
        private set

    private val rollingBars = ArrayDeque<Float>(MAX_LIVE_BARS)

    /**
     * Begins capture, streaming PCM into [outputFile] as a WAV. Returns false if
     * the device has no usable mic configuration.
     */
    @SuppressLint("MissingPermission") // caller guarantees RECORD_AUDIO is granted
    fun start(outputFile: File): Boolean {
        if (_state.value == State.RECORDING || _state.value == State.PAUSED) return true

        val opened = openRecord() ?: return false
        val record = opened.record
        val config = opened.config
        sampleRate = config.sampleRate

        writer = WavWriter(outputFile, config.sampleRate)
        audioRecord = record
        paused = false
        rollingBars.clear()
        _amplitudes.value = emptyList()
        _elapsedMs.value = 0L
        _state.value = State.RECORDING

        record.startRecording()
        recordJob = scope.launch { captureLoop(record, config.readChunkBytes) }
        return true
    }

    fun pause() {
        if (_state.value == State.RECORDING) {
            paused = true
            _state.value = State.PAUSED
        }
    }

    fun resume() {
        if (_state.value == State.PAUSED) {
            paused = false
            _state.value = State.RECORDING
        }
    }

    /**
     * Stops capture, finalizes the WAV header, and returns recording metadata.
     * Returns null if nothing was captured.
     */
    fun stop(): Result? = runBlocking {
        if (_state.value == State.IDLE || _state.value == State.STOPPED) return@runBlocking null
        _state.value = State.STOPPED
        recordJob?.cancelAndJoin()
        recordJob = null

        audioRecord?.let {
            runCatching { it.stop() }
            it.release()
        }
        audioRecord = null

        val w = writer ?: return@runBlocking null
        w.finalize()
        writer = null

        val durationMs = bytesToMs(w.dataByteCount(), sampleRate)
        Result(durationMs = durationMs)
    }

    /** Aborts capture and releases resources without finalizing a usable file. */
    fun cancel() {
        scope.launch {
            recordJob?.cancelAndJoin()
            recordJob = null
            audioRecord?.let { runCatching { it.stop() }; it.release() }
            audioRecord = null
            runCatching { writer?.finalize() }
            writer = null
            _state.value = State.IDLE
        }
    }

    private suspend fun captureLoop(record: AudioRecord, chunkBytes: Int) {
        val buffer = ByteArray(chunkBytes)
        while (coroutineContext.isActive && _state.value != State.STOPPED) {
            val read = record.read(buffer, 0, buffer.size)
            if (read <= 0) continue

            // Always drain the AudioRecord buffer; only persist when not paused.
            if (!paused) {
                writer?.write(buffer, read)
                _elapsedMs.value = bytesToMs(writer?.dataByteCount() ?: 0L, sampleRate)
                pushBar(computeRms(buffer, read))

                if ((writer?.dataByteCount() ?: 0L) >= maxBytes(sampleRate)) {
                    // Soft cap reached; let the ViewModel observe STOPPED via state.
                    break
                }
            }
        }
    }

    private fun pushBar(rms: Float) {
        if (rollingBars.size >= MAX_LIVE_BARS) rollingBars.removeFirst()
        rollingBars.addLast(rms)
        _amplitudes.value = rollingBars.toList()
    }

    /** RMS over little-endian 16-bit PCM, normalized to 0..1. */
    private fun computeRms(buffer: ByteArray, length: Int): Float {
        var sumSquares = 0.0
        var count = 0
        var i = 0
        while (i + 1 < length) {
            val sample = (buffer[i].toInt() and 0xFF) or (buffer[i + 1].toInt() shl 8)
            sumSquares += sample.toDouble() * sample.toDouble()
            count++
            i += 2
        }
        if (count == 0) return 0f
        val rms = sqrt(sumSquares / count)
        return (rms / Short.MAX_VALUE).toFloat().coerceIn(0f, 1f)
    }

    /**
     * Tries each (sampleRate, source) pairing and returns the first that yields an
     * actually-initialized AudioRecord. Verifying STATE_INITIALIZED is what makes
     * the source fallback real — constructing alone does not guarantee support.
     */
    @SuppressLint("MissingPermission")
    private fun openRecord(): Opened? {
        for (rate in SAMPLE_RATE_CANDIDATES) {
            val minBuf = AudioRecord.getMinBufferSize(rate, CHANNEL_CONFIG, AUDIO_FORMAT)
            if (minBuf == AudioRecord.ERROR || minBuf == AudioRecord.ERROR_BAD_VALUE) continue

            val bufferSize = minBuf * BUFFER_MULTIPLIER
            // ~50ms read window for responsive metering, but never below the OS minimum.
            val readChunk = min(bufferSize, (rate * 2 * 50 / 1000).coerceAtLeast(minBuf))

            for (source in AUDIO_SOURCE_CANDIDATES) {
                val record = runCatching {
                    AudioRecord(source, rate, CHANNEL_CONFIG, AUDIO_FORMAT, bufferSize)
                }.getOrNull() ?: continue

                if (record.state == AudioRecord.STATE_INITIALIZED) {
                    return Opened(record, Config(source, rate, bufferSize, readChunk))
                }
                record.release()
            }
        }
        Log.e(TAG, "No supported AudioRecord configuration found")
        return null
    }

    private data class Opened(val record: AudioRecord, val config: Config)

    data class Result(val durationMs: Long)

    private data class Config(
        val audioSource: Int,
        val sampleRate: Int,
        val bufferSize: Int,
        val readChunkBytes: Int
    )

    companion object {
        private const val TAG = "AudioRecorder"

        const val DEFAULT_SAMPLE_RATE = 44_100
        private val SAMPLE_RATE_CANDIDATES = intArrayOf(44_100, 16_000)

        // UNPROCESSED gives the rawest signal; fall back when a device lacks it.
        private val AUDIO_SOURCE_CANDIDATES = intArrayOf(
            MediaRecorder.AudioSource.UNPROCESSED,
            MediaRecorder.AudioSource.VOICE_RECOGNITION,
            MediaRecorder.AudioSource.MIC
        )

        private const val CHANNEL_CONFIG = AudioFormat.CHANNEL_IN_MONO
        private const val AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT
        private const val BUFFER_MULTIPLIER = 4
        private const val MAX_LIVE_BARS = 96
        private const val MAX_DURATION_MS = 60_000L

        fun bytesToMs(dataBytes: Long, sampleRate: Int): Long {
            // mono, 16-bit => 2 bytes per frame
            val frames = dataBytes / 2
            return frames * 1000 / sampleRate
        }

        private fun maxBytes(sampleRate: Int): Long =
            sampleRate.toLong() * 2 * MAX_DURATION_MS / 1000
    }
}
