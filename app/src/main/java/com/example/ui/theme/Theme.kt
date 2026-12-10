package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.model.ThemeConfig
import com.example.model.ThemePalettes

data class CustomThemeColors(
    val surfaceLowest: Color,
    val surface: Color,
    val surfaceLow: Color,
    val surfaceContainer: Color,
    val surfaceHigh: Color,
    val surfaceHighest: Color,
    val card: Color,
    val divider: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val border: Color,
    val borderGlass: Color,
    val searchBar: Color,
    val primaryGlow: Color,
    val primaryNeon: Color
)

val LocalCustomColors = staticCompositionLocalOf {
    CustomThemeColors(
        surfaceLowest = VeyraSurfaceLowest,
        surface = VeyraSurface,
        surfaceLow = VeyraSurfaceContainerLow,
        surfaceContainer = VeyraSurfaceContainer,
        surfaceHigh = VeyraSurfaceContainerHigh,
        surfaceHighest = VeyraSurfaceContainerHighest,
        card = VeyraSurfaceContainerLow,
        divider = VeyraOutlineVariant.copy(alpha = 0.35f),
        textPrimary = VeyraTextPrimary,
        textSecondary = VeyraTextSecondary,
        textMuted = VeyraTextMuted,
        border = VeyraOutlineVariant,
        borderGlass = VeyraBorderGlass,
        searchBar = VeyraSurfaceContainer,
        primaryGlow = VeyraPrimaryContainer.copy(alpha = 0.35f),
        primaryNeon = VeyraPrimaryContainer
    )
}

@Composable
fun VeyraTheme(
    themeConfig: ThemeConfig = ThemePalettes.ALL_THEMES[0],
    content: @Composable () -> Unit
) {
    val primaryColor = Color(themeConfig.primary)
    val secondaryColor = Color(themeConfig.secondary)
    val backgroundColor = Color(themeConfig.background)
    val surfaceColor = Color(themeConfig.surface)
    val cardColor = Color(themeConfig.card)

    val colorScheme = if (themeConfig.isLight) {
        lightColorScheme(
            primary = primaryColor,
            primaryContainer = primaryColor,
            secondary = secondaryColor,
            background = backgroundColor,
            surface = surfaceColor,
            surfaceVariant = cardColor,
            onPrimary = Color.White,
            onSecondary = Color.White,
            onBackground = Color(0xFF1E1B4B),
            onSurface = Color(0xFF1E1B4B)
        )
    } else {
        darkColorScheme(
            primary = VeyraPrimary,
            primaryContainer = primaryColor,
            secondary = secondaryColor,
            background = backgroundColor,
            surface = surfaceColor,
            surfaceVariant = cardColor,
            onPrimary = VeyraOnPrimary,
            onPrimaryContainer = VeyraOnPrimaryContainer,
            onSecondary = VeyraOnSecondary,
            onBackground = VeyraOnSurface,
            onSurface = VeyraOnSurface,
            outline = VeyraOutline,
            outlineVariant = VeyraOutlineVariant
        )
    }

    val customColors = CustomThemeColors(
        surfaceLowest = if (themeConfig.isLight) Color(0xFFF0EDF6) else VeyraSurfaceLowest,
        surface = surfaceColor,
        surfaceLow = cardColor,
        surfaceContainer = if (themeConfig.isLight) Color(0xFFE4DFEC) else VeyraSurfaceContainer,
        surfaceHigh = if (themeConfig.isLight) Color(0xFFDBD5E4) else VeyraSurfaceContainerHigh,
        surfaceHighest = if (themeConfig.isLight) Color(0xFFD2CADC) else VeyraSurfaceContainerHighest,
        card = cardColor,
        divider = if (themeConfig.isLight) Color(0xFFE5E7EB) else VeyraOutlineVariant.copy(alpha = 0.35f),
        textPrimary = if (themeConfig.isLight) Color(0xFF1E1B4B) else Color.White,
        textSecondary = if (themeConfig.isLight) Color(0xFF6B7280) else VeyraTextSecondary,
        textMuted = if (themeConfig.isLight) Color(0xFF9CA3AF) else VeyraTextMuted,
        border = VeyraOutlineVariant,
        borderGlass = if (themeConfig.isLight) Color.Black.copy(alpha = 0.08f) else VeyraBorderGlass,
        searchBar = if (themeConfig.isLight) Color(0xFFEDE9FE) else VeyraSurfaceContainer,
        primaryGlow = primaryColor.copy(alpha = 0.35f),
        primaryNeon = primaryColor
    )

    CompositionLocalProvider(LocalCustomColors provides customColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = VeyraTypography,
            content = content
        )
    }
}
