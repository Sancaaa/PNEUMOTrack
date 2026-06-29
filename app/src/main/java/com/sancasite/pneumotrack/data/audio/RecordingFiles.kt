package com.sancasite.pneumotrack.data.audio

import android.content.Context
import java.io.File

/** Resolves app-private storage locations for recordings (no permissions needed). */
object RecordingFiles {

    private fun dir(context: Context): File =
        File(context.filesDir, "recordings").apply { mkdirs() }

    fun wavFile(context: Context, id: String): File = File(dir(context), "$id.wav")

    /** A user-facing label like "Voice 290626_154225" derived from the timestamp. */
    fun displayName(createdAt: Long): String {
        val fmt = java.text.SimpleDateFormat("ddMMyy_HHmmss", java.util.Locale.US)
        return "Voice " + fmt.format(java.util.Date(createdAt))
    }
}
