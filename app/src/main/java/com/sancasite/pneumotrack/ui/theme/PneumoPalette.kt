package com.sancasite.pneumotrack.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * The semantic accent pair used by status-bearing surfaces (Home analysis card,
 * Result screen). Blue is the resting state; red signals a pneumonia detection.
 * The single source of truth is the server's label — never stored separately.
 */
@Immutable
data class PneumoPalette(
    val accentBg: Color,
    val accent: Color,
    val onAccent: Color = Color.White
) {
    companion object {
        val Blue = PneumoPalette(accentBg = BlueBg, accent = BlueAccent)
        val Red = PneumoPalette(accentBg = RedBg, accent = RedAccent)

        fun forResult(isPneumonia: Boolean): PneumoPalette = if (isPneumonia) Red else Blue
    }
}

val LocalPneumoPalette = staticCompositionLocalOf { PneumoPalette.Blue }
