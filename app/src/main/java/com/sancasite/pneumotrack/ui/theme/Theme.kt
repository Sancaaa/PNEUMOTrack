package com.sancasite.pneumotrack.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

private val PneumoColorScheme = lightColorScheme(
    primary = BlueAccent,
    onPrimary = SurfaceWhite,
    secondary = BlueAccent,
    background = ScreenWhite,
    onBackground = BlueAccent,
    surface = SurfaceWhite,
    onSurface = BlueAccent,
    surfaceVariant = BlueBg,
    error = RedAccent
)

/**
 * App theme. Always light (medical app, fixed brand palette — no dark/dynamic
 * color). [palette] selects the blue/red accent context for the current screen.
 */
@Composable
fun PNEUMOTrackTheme(
    palette: PneumoPalette = PneumoPalette.Blue,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalPneumoPalette provides palette) {
        MaterialTheme(
            colorScheme = PneumoColorScheme,
            typography = Typography,
            content = content
        )
    }
}
