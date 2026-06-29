package com.sancasite.pneumotrack.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** "Mar 26 3:42 PM" style timestamp. */
@Composable
fun rememberFormattedTime(epochMillis: Long): String =
    remember(epochMillis) {
        SimpleDateFormat("MMM d h:mm a", Locale.US).format(Date(epochMillis))
    }

/** mm:ss duration, e.g. 01:07. */
fun formatDuration(durationMs: Long): String {
    val totalSeconds = durationMs / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}

/** mm:ss.t — the tenths-of-second timer shown on the recording screen. */
fun formatTimerWithTenths(elapsedMs: Long): String {
    val totalSeconds = elapsedMs / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    val tenths = (elapsedMs % 1000) / 100
    return "%02d:%02d.%d".format(minutes, seconds, tenths)
}
