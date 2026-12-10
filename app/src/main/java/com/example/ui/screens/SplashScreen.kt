package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.PlusJakartaSansFontFamily
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onEnterApp: () -> Unit,
    autoAdvance: Boolean = true
) {
    val progress = remember { Animatable(0.06f) }

    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 2200, easing = FastOutSlowInEasing)
        )
        if (autoAdvance) {
            delay(250)
            onEnterApp()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A080C))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                onEnterApp()
            }
            .testTag("screen_splash"),
        contentAlignment = Alignment.Center
    ) {
        // Fullscreen Sunset Temple, Palms & Golden VEYRA Logo Artwork
        Image(
            painter = painterResource(id = R.drawable.veyra_splash_clean),
            contentDescription = "Veyra Splash Art",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Top Status Bar subtle gradient scrim
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.55f),
                            Color.Transparent
                        )
                    )
                )
        )

        // Bottom Progress Bar & Loading Indicator
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0xFF090605).copy(alpha = 0.65f),
                            Color(0xFF040303).copy(alpha = 0.95f)
                        )
                    )
                )
                .navigationBarsPadding()
                .padding(bottom = 36.dp, start = 32.dp, end = 32.dp, top = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Amber-Gold Glowing Linear Progress Indicator
                Box(
                    modifier = Modifier
                        .width(260.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0xFF3B2D19).copy(alpha = 0.75f))
                        .testTag("splash_progress_track")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress.value.coerceIn(0f, 1f))
                            .height(4.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFFFFDF7D),
                                        Color(0xFFF5A623),
                                        Color(0xFFE58800)
                                    )
                                )
                            )
                            .testTag("splash_progress_indicator")
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Loading your musical journey...",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 12.sp,
                    color = Color(0xFFC0B8C6),
                    fontWeight = FontWeight.Normal,
                    letterSpacing = 0.2.sp
                )
            }
        }
    }
}
