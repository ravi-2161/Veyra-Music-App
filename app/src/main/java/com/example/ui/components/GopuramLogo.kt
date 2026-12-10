package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.VeyraPrimary
import com.example.ui.theme.VeyraPrimaryContainer
import com.example.ui.theme.VeyraPrimaryFixed
import com.example.ui.theme.VeyraSecondaryContainer

@Composable
fun GopuramLogo(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    primaryColor: Color = VeyraPrimaryContainer,
    secondaryColor: Color = VeyraSecondaryContainer
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val scale = this.size.width / 100f
            val w = this.size.width
            val h = this.size.height

            val gradient = Brush.linearGradient(
                colors = listOf(VeyraPrimaryFixed, primaryColor, secondaryColor),
                start = Offset(20f * scale, 32f * scale),
                end = Offset(80f * scale, 86f * scale)
            )

            // 1. Mystic Aureole Ring
            drawCircle(
                color = VeyraPrimary.copy(alpha = 0.35f),
                radius = 32f * scale,
                center = Offset(50f * scale, 46f * scale),
                style = Stroke(width = 1.75f * scale)
            )

            // 2. Stepped Gopuram Temple Apex Tiers
            // Tier 1 Apex
            val apex = Path().apply {
                moveTo(50f * scale, 8f * scale)
                lineTo(53f * scale, 14f * scale)
                lineTo(47f * scale, 14f * scale)
                close()
            }
            drawPath(apex, color = VeyraPrimary)

            // Tier 2
            val t2 = Path().apply {
                moveTo(46f * scale, 16f * scale)
                lineTo(54f * scale, 16f * scale)
                lineTo(55f * scale, 21f * scale)
                lineTo(45f * scale, 21f * scale)
                close()
            }
            drawPath(t2, color = primaryColor)

            // Tier 3
            val t3 = Path().apply {
                moveTo(44f * scale, 23f * scale)
                lineTo(56f * scale, 23f * scale)
                lineTo(58f * scale, 29f * scale)
                lineTo(42f * scale, 29f * scale)
                close()
            }
            drawPath(t3, color = primaryColor)

            // Tier 4
            val t4 = Path().apply {
                moveTo(41f * scale, 31f * scale)
                lineTo(59f * scale, 31f * scale)
                lineTo(61f * scale, 38f * scale)
                lineTo(39f * scale, 38f * scale)
                close()
            }
            drawPath(t4, color = primaryColor.copy(alpha = 0.9f))

            // 3. Dynamic Geometric 'V' Stem
            val vStem = Path().apply {
                moveTo(22f * scale, 36f * scale)
                lineTo(48f * scale, 84f * scale)
                cubicTo(49.2f * scale, 86f * scale, 51.5f * scale, 86f * scale, 52.4f * scale, 84f * scale)
                lineTo(78f * scale, 36f * scale)
                cubicTo(79f * scale, 34f * scale, 77.8f * scale, 32f * scale, 75.8f * scale, 32f * scale)
                lineTo(66.5f * scale, 32f * scale)
                cubicTo(65.2f * scale, 32f * scale, 64.1f * scale, 32.8f * scale, 63.5f * scale, 34f * scale)
                lineTo(50.2f * scale, 65f * scale)
                lineTo(36.5f * scale, 34f * scale)
                cubicTo(35.9f * scale, 32.8f * scale, 34.8f * scale, 32f * scale, 33.5f * scale, 32f * scale)
                lineTo(24.2f * scale, 32f * scale)
                cubicTo(22.2f * scale, 32f * scale, 21f * scale, 34f * scale, 22f * scale, 36f * scale)
                close()
            }
            drawPath(vStem, brush = gradient)

            // 4. Swirling Musical Veena Flourish
            val flourish = Path().apply {
                moveTo(64f * scale, 36f * scale)
                cubicTo(64f * scale, 54f * scale, 53f * scale, 66f * scale, 50f * scale, 78f * scale)
                cubicTo(54f * scale, 75f * scale, 62f * scale, 66f * scale, 65f * scale, 52f * scale)
                cubicTo(67f * scale, 44f * scale, 68f * scale, 38f * scale, 64f * scale, 36f * scale)
                close()
            }
            drawPath(flourish, color = VeyraPrimaryFixed.copy(alpha = 0.85f))

            // Veena Node Circle
            drawCircle(
                color = VeyraPrimary,
                radius = 4.5f * scale,
                center = Offset(60f * scale, 54f * scale)
            )

            // 5. Center Kolam Diamond Accent
            val kolam = Path().apply {
                moveTo(50f * scale, 78f * scale)
                lineTo(52f * scale, 81f * scale)
                lineTo(50f * scale, 84f * scale)
                lineTo(48f * scale, 81f * scale)
                close()
            }
            drawPath(kolam, color = VeyraPrimaryFixed)
        }
    }
}
