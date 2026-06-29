package com.sancasite.pneumotrack.data.audio

import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Builds a canonical 16-bit PCM WAV file from a raw PCM stream.
 *
 * Strategy: stream raw PCM into the target file *after* a reserved 44-byte
 * header gap, then patch the RIFF/WAVE header in place on [finalize]. This
 * avoids holding the whole recording in memory (duration is bounded only by
 * disk) and avoids a second copy pass.
 */
class WavWriter(
    private val outputFile: File,
    private val sampleRate: Int,
    private val channels: Int = 1,
    private val bitsPerSample: Int = 16
) {
    private val raf = RandomAccessFile(outputFile, "rw").apply {
        setLength(0)
        // Reserve space for the header; PCM payload starts at byte 44.
        write(ByteArray(HEADER_SIZE))
    }
    private var dataBytes = 0L

    /** Appends [length] bytes of little-endian 16-bit PCM. */
    fun write(pcm: ByteArray, length: Int) {
        raf.write(pcm, 0, length)
        dataBytes += length
    }

    /** Writes the header reflecting the bytes written so far and closes the file. */
    fun finalize() {
        val byteRate = sampleRate * channels * bitsPerSample / 8
        val blockAlign = channels * bitsPerSample / 8
        val header = ByteBuffer.allocate(HEADER_SIZE).order(ByteOrder.LITTLE_ENDIAN)

        header.put("RIFF".toByteArray(Charsets.US_ASCII))
        header.putInt((36 + dataBytes).toInt())     // ChunkSize
        header.put("WAVE".toByteArray(Charsets.US_ASCII))

        header.put("fmt ".toByteArray(Charsets.US_ASCII))
        header.putInt(16)                            // Subchunk1Size (PCM)
        header.putShort(1)                           // AudioFormat = PCM
        header.putShort(channels.toShort())
        header.putInt(sampleRate)
        header.putInt(byteRate)
        header.putShort(blockAlign.toShort())
        header.putShort(bitsPerSample.toShort())

        header.put("data".toByteArray(Charsets.US_ASCII))
        header.putInt(dataBytes.toInt())             // Subchunk2Size

        raf.seek(0)
        raf.write(header.array())
        raf.close()
    }

    /** Total PCM payload bytes written so far (excludes header). */
    fun dataByteCount(): Long = dataBytes

    companion object {
        const val HEADER_SIZE = 44
    }
}
