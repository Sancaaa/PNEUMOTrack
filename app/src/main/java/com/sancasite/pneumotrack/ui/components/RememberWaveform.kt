package com.sancasite.pneumotrack.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.sancasite.pneumotrack.data.audio.WaveformAnalyzer
import java.io.File

/** Loads a static waveform (RMS bars) for a WAV path, off the main thread. */
@Composable
fun rememberWaveform(filePath: String?, barCount: Int = 100): State<List<Float>> {
    val state = remember(filePath) { mutableStateOf<List<Float>>(emptyList()) }
    LaunchedEffect(filePath) {
        if (filePath != null) {
            state.value = WaveformAnalyzer.analyze(File(filePath), barCount)
        }
    }
    return state
}
