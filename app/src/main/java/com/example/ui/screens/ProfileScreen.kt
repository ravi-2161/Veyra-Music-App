package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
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
fun ProfileScreen(
    userName: String,
    userEmail: String,
    likedCount: Int,
    playlistsCount: Int,
    activeTheme: ThemeConfig,
    onOpenThemeModal: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToLanguage: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onSignOut: () -> Unit,
    onShowToast: (String) -> Unit
) {
    val displayName = if (userName.isNotBlank()) userName else "Music Lover"
    val displayHandle = if (userEmail.isNotBlank()) "@${userEmail.substringBefore('@')}" else "@veyra_listener"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VeyraBackground)
            .padding(horizontal = VeyraSpacing.screenHorizontalPadding, vertical = 8.dp)
            .verticalScroll(rememberScrollState())
            .testTag("screen_profile")
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Profile",
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                letterSpacing = (-0.02).sp,
                color = VeyraOnSurface
            )

            IconButton(
                onClick = onNavigateToSettings,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(VeyraSurfaceContainerLow)
                    .border(1.dp, VeyraBorderGlass, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = "Settings",
                    tint = VeyraOnSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Profile Header Card (Glassmorphic)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(VeyraSpacing.cardRadius))
                .background(VeyraSurfaceContainer.copy(alpha = 0.7f))
                .border(1.dp, VeyraBorderGlass, RoundedCornerShape(VeyraSpacing.cardRadius))
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Kolam accent hint
                Box(
                    modifier = Modifier
                        .size(width = 48.dp, height = 3.dp)
                        .clip(CircleShape)
                        .background(VeyraPrimary.copy(alpha = 0.25f))
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Halo Avatar Frame
                Box(contentAlignment = Alignment.BottomEnd) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .shadow(20.dp, CircleShape, spotColor = VeyraPrimary.copy(alpha = 0.35f))
                            .background(
                                Brush.linearGradient(
                                    listOf(VeyraPrimary, VeyraSecondary)
                                )
                            )
                            .padding(2.5.dp)
                    ) {
                        AsyncImage(
                            model = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=300&q=80",
                            contentDescription = "Avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    }

                    // Camera overlay badge
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(VeyraPrimaryContainer)
                            .clickable { onShowToast("Change avatar photo") },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PhotoCamera,
                            contentDescription = "Change photo",
                            tint = VeyraOnPrimaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = displayName,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = VeyraOnSurface
                )
                Text(
                    text = displayHandle,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 12.sp,
                    color = VeyraOnSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Edit Profile Pill
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(VeyraSurfaceContainerHigh)
                        .border(1.dp, VeyraBorderGlass, CircleShape)
                        .clickable { onShowToast("Edit profile details") }
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = null,
                        tint = VeyraOnSurface,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Edit Profile",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = VeyraOnSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Balanced 2-Column Stats Card (Followers completely removed)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(VeyraSurfaceContainerLow.copy(alpha = 0.6f))
                .border(1.dp, VeyraBorderGlass, RoundedCornerShape(16.dp))
                .padding(vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "$playlistsCount",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = VeyraOnSurface
                )
                Text(
                    text = "PLAYLISTS",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp,
                    color = VeyraOnSurfaceVariant
                )
            }

            Box(
                modifier = Modifier
                    .size(width = 1.dp, height = 30.dp)
                    .background(VeyraBorderGlass)
            )

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "$likedCount",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = VeyraPrimary
                )
                Text(
                    text = "LIKED SONGS",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp,
                    color = VeyraOnSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Bento-style Setting Stack (Cloud Sync and VIP completely removed)
        Text(
            text = "ACCOUNT & SETTINGS",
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
            ProfileSettingRow(
                icon = Icons.Filled.Translate,
                iconTint = VeyraSecondary,
                title = "Language Preference",
                subtitle = "English / தமிழ் / Regional",
                onClick = onNavigateToLanguage
            )

            ProfileSettingRow(
                icon = Icons.Filled.NotificationsActive,
                iconTint = VeyraTertiaryContainer,
                title = "Notifications",
                subtitle = "Push alerts for new releases",
                onClick = onNavigateToNotifications
            )

            ProfileSettingRow(
                icon = Icons.Filled.Palette,
                iconTint = VeyraPrimary,
                title = "Theme & Aesthetics",
                subtitle = activeTheme.name,
                onClick = onOpenThemeModal
            )

            ProfileSettingRow(
                icon = Icons.Filled.Settings,
                iconTint = VeyraOnSurfaceVariant,
                title = "App Settings",
                subtitle = "Audio quality, cache & playback preferences",
                onClick = onNavigateToSettings
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Sign Out Button
        Button(
            onClick = onSignOut,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF2B171A),
                contentColor = Color(0xFFFFB4AB)
            ),
            shape = CircleShape,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Sign Out",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(VeyraSpacing.screenBottomSpacing))
    }
}

@Composable
private fun ProfileSettingRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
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
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column {
                Text(
                    text = title,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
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

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
            contentDescription = null,
            tint = VeyraOnSurfaceVariant,
            modifier = Modifier.size(14.dp)
        )
    }
}
