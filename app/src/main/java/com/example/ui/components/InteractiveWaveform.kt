package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.sin

/**
 * A beautiful interactive audio waveform bar visualizer matching the mockup.
 */
@Composable
fun InteractiveWaveform(
    currentPositionMs: Int,
    durationMs: Int,
    onSeekRequested: (Int) -> Unit,
    modifier: Modifier = Modifier,
    activeColor: Color = Color(0xFF0F1521),
    inactiveColor: Color = Color(0xFFE2E8F0)
) {
    val totalBars = 36
    // Generate organic wave heights mimicking the exact mockup (some tall peaks in center, shorter at ends)
    val heights = remember {
        List(totalBars) { i ->
            val centerFactor = sin((i.toFloat() / (totalBars - 1)) * Math.PI).toFloat()
            // Add a bit of natural organic waviness
            val noise = (sin(i.toFloat() * 1.3) * 0.25f).toFloat()
            val finalFactor = (0.3f + 0.7f * centerFactor + noise).coerceIn(0.15f, 1.0f)
            finalFactor
        }
    }

    val progress = if (durationMs > 0) currentPositionMs.toFloat() / durationMs else 0f

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .testTag("interactive_waveform")
            .pointerInput(durationMs) {
                detectTapGestures { offset ->
                    val fraction = (offset.x / size.width).coerceIn(0f, 1f)
                    onSeekRequested((fraction * durationMs).toInt())
                }
            }
            .pointerInput(durationMs) {
                detectDragGestures { change, _ ->
                    val fraction = (change.position.x / size.width).coerceIn(0f, 1f)
                    onSeekRequested((fraction * durationMs).toInt())
                }
            }
    ) {
        val width = size.width
        val height = size.height
        val barSpacing = 4.dp.toPx()
        val totalSpacing = barSpacing * (totalBars - 1)
        val barWidth = (width - totalSpacing) / totalBars

        for (i in 0 until totalBars) {
            val barHeight = height * heights[i]
            val x = i * (barWidth + barSpacing)
            val y = (height - barHeight) / 2f
            
            // Check if this bar is in the played progress
            val barFraction = i.toFloat() / totalBars
            val isPlayed = barFraction <= progress

            val color = if (isPlayed) activeColor else inactiveColor

            drawRoundRect(
                color = color,
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
        }
    }
}
