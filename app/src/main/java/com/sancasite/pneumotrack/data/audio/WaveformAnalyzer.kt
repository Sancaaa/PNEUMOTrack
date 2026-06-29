package com.sancasite.pneumotrack.data.audio

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.DataInputStream
import java.io.File
import kotlin.math.sqrt

/**
 * Computes a fixed number of normalized RMS bars from a finalized WAV file,
 * for the static waveform on Home and Result. Cheap enough to run on demand
 * (short clips, internal storage) — no need to cache in the DB.
 */
object WaveformAnalyzer {

    suspend fun analyze(file: File, barCount: Int = 100): List<Float> =
        withContext(Dispatchers.IO) {
            if (!file.exists() || file.length() <= WavWriter.HEADER_SIZE) return@withContext emptyList()

            runCatching {
                DataInputStream(file.inputStream().buffered()).use { input ->
                    input.skip(WavWriter.HEADER_SIZE.toLong())

                    val totalSamples = (file.length() - WavWriter.HEADER_SIZE) / 2
                    if (totalSamples <= 0) return@use emptyList<Float>()

                    val samplesPerBar = (totalSamples / barCount).toInt().coerceAtLeast(1)
                    val bars = ArrayList<Float>(barCount)

                    var sumSquares = 0.0
                    var countInBar = 0
                    var produced = 0
                    val two = ByteArray(2)

                    while (produced < barCount) {
                        val n = input.read(two)
                        if (n < 2) break
                        // little-endian signed 16-bit
                        val sample = (two[0].toInt() and 0xFF) or (two[1].toInt() shl 8)
                        sumSquares += sample.toDouble() * sample.toDouble()
                        countInBar++

                        if (countInBar >= samplesPerBar) {
                            val rms = sqrt(sumSquares / countInBar) / Short.MAX_VALUE
                            bars.add(rms.toFloat().coerceIn(0f, 1f))
                            sumSquares = 0.0
                            countInBar = 0
                            produced++
                        }
                    }
                    if (countInBar > 0 && produced < barCount) {
                        val rms = sqrt(sumSquares / countInBar) / Short.MAX_VALUE
                        bars.add(rms.toFloat().coerceIn(0f, 1f))
                    }
                    bars
                }
            }.getOrDefault(emptyList())
        }
}
