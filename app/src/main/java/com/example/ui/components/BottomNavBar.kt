package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ScreenView
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.VeyraBorderGlass
import com.example.ui.theme.VeyraPrimary
import com.example.ui.theme.VeyraPrimaryContainer
import com.example.ui.theme.VeyraSpacing
import com.example.ui.theme.VeyraSurfaceLowest

sealed class NavTab(val screen: ScreenView, val title: String, val icon: ImageVector) {
    object Home : NavTab(ScreenView.HOME, "Home", Icons.Filled.Home)
    object Explore : NavTab(ScreenView.EXPLORE, "Explore", Icons.Filled.Explore)
    object Library : NavTab(ScreenView.LIBRARY, "Library", Icons.Filled.LibraryMusic)
    object Profile : NavTab(ScreenView.PROFILE, "Profile", Icons.Filled.Person)

    companion object {
        val ALL = listOf(Home, Explore, Library, Profile)
    }
}

@Composable
fun BottomNavBar(
    currentScreen: ScreenView,
    onTabSelected: (ScreenView) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeColor = VeyraPrimaryContainer
    val inactiveColor = Color(0xFFA39EAF)
    val navBg = VeyraSurfaceLowest.copy(alpha = 0.96f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(navBg)
            .border(width = 1.dp, color = VeyraBorderGlass)
            .navigationBarsPadding()
            .height(VeyraSpacing.bottomNavHeight)
            .testTag("bottom_nav_bar")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavTab.ALL.forEach { tab ->
                val isSelected = when (tab) {
                    NavTab.Home -> currentScreen == ScreenView.HOME
                    NavTab.Explore -> currentScreen == ScreenView.EXPLORE || currentScreen == ScreenView.SEARCH
                    NavTab.Library -> currentScreen == ScreenView.LIBRARY ||
                            currentScreen == ScreenView.LIKED_SONGS ||
                            currentScreen == ScreenView.DOWNLOADED_SONGS ||
                            currentScreen == ScreenView.PLAYLIST_DETAILS ||
                            currentScreen == ScreenView.ALBUM ||
                            currentScreen == ScreenView.ARTIST
                    NavTab.Profile -> currentScreen == ScreenView.PROFILE ||
                            currentScreen == ScreenView.SETTINGS ||
                            currentScreen == ScreenView.LANGUAGE_SELECTION ||
                            currentScreen == ScreenView.NOTIFICATIONS
                }

                val targetColor by animateColorAsState(
                    targetValue = if (isSelected) activeColor else inactiveColor,
                    label = "tabColor"
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(VeyraSpacing.bottomNavHeight)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onTabSelected(tab.screen) }
                        .testTag("nav_${tab.title.lowercase()}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.title,
                        tint = targetColor,
                        modifier = Modifier.size(22.dp)
                    )

                    Text(
                        text = tab.title,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        letterSpacing = 0.04.sp,
                        color = targetColor,
                        maxLines = 1,
                        modifier = Modifier.padding(top = 2.dp)
                    )

                    // Active neon indicator dot
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .padding(top = 3.dp)
                                .size(width = 12.dp, height = 2.5.dp)
                                .clip(CircleShape)
                                .background(VeyraPrimary)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .padding(top = 3.dp)
                                .size(width = 12.dp, height = 2.5.dp)
                        )
                    }
                }
            }
        }
    }
}
