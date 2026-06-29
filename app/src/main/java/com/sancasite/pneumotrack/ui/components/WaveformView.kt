package com.sancasite.pneumotrack.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.max

/**
 * Static, centered bar waveform (used on Home + Result). Bars are mirrored
 * around the vertical center, mimicking a classic audio-editor render.
 */
@Composable
fun WaveformView(
    amplitudes: List<Float>,
    color: Color,
    modifier: Modifier = Modifier,
    height: Dp = 120.dp,
    minBarHeightFraction: Float = 0.02f
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        if (amplitudes.isEmpty()) return@Canvas
        val n = amplitudes.size
        val slot = size.width / n
        val barWidth = max(1f, slot * 0.6f)
        val centerY = size.height / 2f

        amplitudes.forEachIndexed { i, raw ->
            val amp = raw.coerceIn(0f, 1f)
            val barHeight = max(size.height * minBarHeightFraction, amp * size.height)
            val x = i * slot + (slot - barWidth) / 2f
            drawRoundRectBar(color, x, centerY - barHeight / 2f, barWidth, barHeight)
        }
    }
}

/**
 * Live recording waveform: bars grow from the left, a vertical playhead marks
 * the write position — matches the Recording mockup.
 */
@Composable
fun LiveWaveformView(
    amplitudes: List<Float>,
    barColor: Color,
    playheadColor: Color,
    modifier: Modifier = Modifier,
    height: Dp = 200.dp,
    maxBars: Int = 96
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val slot = size.width / maxBars
        val barWidth = max(1f, slot * 0.5f)
        val centerY = size.height / 2f

        amplitudes.takeLast(maxBars).forEachIndexed { i, raw ->
            val amp = raw.coerceIn(0f, 1f)
            val barHeight = max(2f, amp * size.height)
            val x = i * slot + (slot - barWidth) / 2f
            drawRoundRectBar(barColor, x, centerY - barHeight / 2f, barWidth, barHeight)
        }

        // Playhead just after the last drawn bar.
        val headX = (amplitudes.size.coerceAtMost(maxBars)) * slot
        drawLine(
            color = playheadColor,
            start = androidx.compose.ui.geometry.Offset(headX, 0f),
            end = androidx.compose.ui.geometry.Offset(headX, size.height),
            strokeWidth = 3f
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawRoundRectBar(
    color: Color,
    x: Float,
    y: Float,
    width: Float,
    height: Float
) {
    drawRoundRect(
        color = color,
        topLeft = androidx.compose.ui.geometry.Offset(x, y),
        size = androidx.compose.ui.geometry.Size(width, height),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(width / 2f, width / 2f)
    )
}
