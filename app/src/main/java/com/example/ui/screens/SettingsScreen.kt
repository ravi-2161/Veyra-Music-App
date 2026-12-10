package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.AudioQuality
import com.example.model.ThemeConfig
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.VeyraBackground
import com.example.ui.theme.VeyraBorderGlass
import com.example.ui.theme.VeyraOnPrimaryContainer
import com.example.ui.theme.VeyraOnSurface
import com.example.ui.theme.VeyraOnSurfaceVariant
import com.example.ui.theme.VeyraPrimary
import com.example.ui.theme.VeyraPrimaryContainer
import com.example.ui.theme.VeyraSecondary
import com.example.ui.theme.VeyraSpacing
import com.example.ui.theme.VeyraSurfaceContainer
import com.example.ui.theme.VeyraSurfaceContainerHigh
import com.example.ui.theme.VeyraSurfaceContainerLow
import com.example.ui.theme.VeyraTertiaryContainer

@Composable
fun SettingsScreen(
    activeTheme: ThemeConfig,
    audioQuality: AudioQuality,
    pauseOnHeadphonesDisconnected: Boolean = true,
    resumeOnHeadphonesConnected: Boolean = false,
    onTogglePauseOnDisconnect: (Boolean) -> Unit = {},
    onToggleResumeOnConnect: (Boolean) -> Unit = {},
    onSetAudioQuality: (AudioQuality) -> Unit,
    onBack: () -> Unit,
    onOpenThemeModal: () -> Unit,
    onShowToast: (String) -> Unit
) {
    var gapless by remember { mutableStateOf(true) }
    var crossfade by remember { mutableFloatStateOf(4f) }

    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VeyraBackground)
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .verticalScroll(rememberScrollState())
            .testTag("screen_settings")
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(VeyraSurfaceContainerLow)
                        .border(1.dp, VeyraBorderGlass, CircleShape)
                        .testTag("btn_back_settings")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = VeyraOnSurface
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.GraphicEq,
                        contentDescription = null,
                        tint = VeyraPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Settings",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = VeyraOnSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Bento User Context Hero Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(VeyraSurfaceContainer.copy(alpha = 0.7f))
                .border(1.dp, VeyraBorderGlass, RoundedCornerShape(18.dp))
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(contentAlignment = Alignment.BottomEnd) {
                        AsyncImage(
                            model = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=200&q=80",
                            contentDescription = "User",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, VeyraPrimary, CircleShape)
                        )
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(VeyraPrimary)
                                .border(1.5.dp, VeyraBackground, CircleShape)
                        )
                    }

                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Ravi Chandiran",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = VeyraOnSurface
                            )
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = "Verified",
                                tint = VeyraPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Text(
                            text = "ravi.music@veyra.fm",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 11.sp,
                            color = VeyraOnSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.padding(top = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(VeyraPrimaryContainer.copy(alpha = 0.2f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "Audiophile Pro",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp,
                                    color = VeyraPrimary
                                )
                            }
                            Text(
                                text = "• FLAC 24-bit 320kbps",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 10.sp,
                                color = VeyraOnSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Group: Audio Engine & Quality
        Text(
            text = "SOUND & BROADCAST",
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            color = VeyraOnSurfaceVariant
        )

        Spacer(modifier = Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(VeyraSurfaceContainerLow.copy(alpha = 0.6f))
                .border(1.dp, VeyraBorderGlass, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Text(
                text = "Streaming Quality",
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = VeyraOnSurface
            )
            Text(
                text = "Direct high-fidelity CDN streams with hardware decryption",
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 11.sp,
                color = VeyraOnSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    AudioQuality.NORMAL to "Normal (96k)",
                    AudioQuality.HIGH to "High (160k)",
                    AudioQuality.HI_FI to "Lossless (320k)"
                ).forEach { (quality, label) ->
                    val isSelected = audioQuality == quality
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) VeyraPrimaryContainer else VeyraSurfaceContainerHigh)
                            .border(1.dp, if (isSelected) VeyraPrimary else VeyraBorderGlass, CircleShape)
                            .clickable {
                                onSetAudioQuality(quality)
                                onShowToast("Streaming quality set to ${quality.label}")
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) VeyraOnPrimaryContainer else VeyraOnSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Gapless Playback Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Gapless Playback",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = VeyraOnSurface
                    )
                    Text(
                        text = "Seamless transitions without audio delay",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 11.sp,
                        color = VeyraOnSurfaceVariant
                    )
                }

                Switch(
                    checked = gapless,
                    onCheckedChange = {
                        gapless = it
                        onShowToast(if (it) "Gapless playback enabled" else "Gapless playback disabled")
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = VeyraOnPrimaryContainer,
                        checkedTrackColor = VeyraPrimaryContainer,
                        uncheckedThumbColor = VeyraOnSurfaceVariant,
                        uncheckedTrackColor = VeyraSurfaceContainerHigh
                    )
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Crossfade Slider
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Crossfade Between Songs",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = VeyraOnSurface
                    )
                    Text(
                        text = "${crossfade.toInt()}s",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = VeyraPrimary
                    )
                }

                Slider(
                    value = crossfade,
                    onValueChange = { crossfade = it },
                    valueRange = 0f..12f,
                    colors = SliderDefaults.colors(
                        thumbColor = VeyraPrimary,
                        activeTrackColor = VeyraPrimary,
                        inactiveTrackColor = VeyraSurfaceContainerHigh
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Group: Bluetooth & Headset Controls
        Text(
            text = "BLUETOOTH & HEADSET AUDIO",
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            color = VeyraOnSurfaceVariant
        )

        Spacer(modifier = Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(VeyraSurfaceContainerLow.copy(alpha = 0.6f))
                .border(1.dp, VeyraBorderGlass, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            // Pause on disconnect switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "Pause on Disconnect",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = VeyraOnSurface
                    )
                    Text(
                        text = "Pause music immediately when Bluetooth earbuds, headphones, or car audio disconnects",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 11.sp,
                        color = VeyraOnSurfaceVariant
                    )
                }

                Switch(
                    checked = pauseOnHeadphonesDisconnected,
                    onCheckedChange = {
                        onTogglePauseOnDisconnect(it)
                        onShowToast(if (it) "Auto-pause on disconnect enabled" else "Auto-pause on disconnect disabled")
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = VeyraOnPrimaryContainer,
                        checkedTrackColor = VeyraPrimaryContainer,
                        uncheckedThumbColor = VeyraOnSurfaceVariant,
                        uncheckedTrackColor = VeyraSurfaceContainerHigh
                    )
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Auto-resume on reconnect switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "Resume on Reconnect",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = VeyraOnSurface
                    )
                    Text(
                        text = "Never automatically resume playback after reconnection unless this option is enabled",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 11.sp,
                        color = VeyraOnSurfaceVariant
                    )
                }

                Switch(
                    checked = resumeOnHeadphonesConnected,
                    onCheckedChange = {
                        onToggleResumeOnConnect(it)
                        onShowToast(if (it) "Auto-resume on reconnect enabled" else "Auto-resume on reconnect disabled")
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = VeyraOnPrimaryContainer,
                        checkedTrackColor = VeyraPrimaryContainer,
                        uncheckedThumbColor = VeyraOnSurfaceVariant,
                        uncheckedTrackColor = VeyraSurfaceContainerHigh
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Group: Experience & Theme
        Text(
            text = "EXPERIENCE & THEME",
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            color = VeyraOnSurfaceVariant
        )

        Spacer(modifier = Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(VeyraSurfaceContainerLow.copy(alpha = 0.6f))
                .border(1.dp, VeyraBorderGlass, RoundedCornerShape(16.dp))
        ) {
            SettingsItemRow(
                icon = Icons.Filled.Palette,
                iconTint = VeyraPrimary,
                title = "Theme & Aesthetics",
                subtitle = "Active: ${activeTheme.name}",
                trailingText = "Change >",
                onClick = onOpenThemeModal
            )

            SettingsItemRow(
                icon = Icons.Filled.Storage,
                iconTint = VeyraSecondary,
                title = "Data & Storage Cache",
                subtitle = "1.84 GB used • Offline masters",
                trailingText = "Clear",
                onClick = { onShowToast("Audio cache cleared (1.84 GB freed)!") }
            )

            SettingsItemRow(
                icon = Icons.Filled.Info,
                iconTint = VeyraOnSurfaceVariant,
                title = "About VEYRA",
                subtitle = "Version 1.0.0 (Build 492) • Gopuram Sound Engine",
                trailingText = "",
                onClick = { onShowToast("Veyra Music • High-fidelity Tamil & Indian Audio Streaming") }
            )
        }

        Spacer(modifier = Modifier.height(VeyraSpacing.screenBottomSpacing))
    }
}

@Composable
private fun SettingsItemRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    trailingText: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = VeyraOnSurface
                )
                Text(
                    text = subtitle,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 11.sp,
                    color = VeyraOnSurfaceVariant
                )
            }
        }

        if (trailingText.isNotEmpty()) {
            Text(
                text = trailingText,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = VeyraPrimary
            )
        } else {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = null,
                tint = VeyraOnSurfaceVariant,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}
