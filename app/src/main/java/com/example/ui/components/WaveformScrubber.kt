package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun WaveformScrubber(
    currentTimeSec: Int,
    durationSec: Int,
    onSeek: (Int) -> Unit,
    modifier: Modifier = Modifier,
    barCount: Int = 48,
    activeColor: Color = MaterialTheme.colorScheme.primary,
    inactiveColor: Color = Color.White.copy(alpha = 0.22f)
) {
    // Generate static natural wave amplitudes
    val barAmplitudes = remember(barCount) {
        List(barCount) { i ->
            val norm = i.toDouble() / barCount.toDouble()
            val wave = sin(norm * PI * 4.0) * 0.35 + sin(norm * PI * 8.0) * 0.25 + 0.42
            val heightFraction = wave.coerceIn(0.2, 1.0)
            heightFraction.toFloat()
        }
    }

    val progress = if (durationSec > 0) (currentTimeSec.toFloat() / durationSec.toFloat()).coerceIn(0f, 1f) else 0f
    val activeIndex = (progress * barCount).toInt()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .testTag("waveform_scrubber")
            .pointerInput(durationSec, barCount) {
                detectTapGestures { offset ->
                    val frac = (offset.x / size.width).coerceIn(0f, 1f)
                    val newSec = (frac * durationSec).toInt()
                    onSeek(newSec)
                }
            }
            .pointerInput(durationSec, barCount) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val frac = (change.position.x / size.width).coerceIn(0f, 1f)
                    val newSec = (frac * durationSec).toInt()
                    onSeek(newSec)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            barAmplitudes.forEachIndexed { index, amp ->
                val isPassed = index <= activeIndex
                val color = if (isPassed) activeColor else inactiveColor

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(amp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(color)
                )
            }
        }
    }
}
