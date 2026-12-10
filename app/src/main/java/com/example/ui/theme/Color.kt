package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Obsidian Canvas & Surface Elevations
val VeyraBackground = Color(0xFF0D0B11)
val VeyraSurfaceLowest = Color(0xFF0F0D13)
val VeyraSurface = Color(0xFF141219)
val VeyraSurfaceDim = Color(0xFF141219)
val VeyraSurfaceBright = Color(0xFF3B383F)
val VeyraSurfaceContainerLow = Color(0xFF1D1A21)
val VeyraSurfaceContainer = Color(0xFF211E25)
val VeyraSurfaceContainerHigh = Color(0xFF2B2930)
val VeyraSurfaceContainerHighest = Color(0xFF36333A)

// Neon & Bioluminescent Accents
val VeyraPrimary = Color(0xFF4DFD7D)
val VeyraPrimaryContainer = Color(0xFF1FDF64)
val VeyraOnPrimary = Color(0xFF003913)
val VeyraOnPrimaryContainer = Color(0xFF005D24)
val VeyraPrimaryFixed = Color(0xFF68FF89)
val VeyraPrimaryFixedDim = Color(0xFF29E468)

// Secondary Emerald & Accents
val VeyraSecondary = Color(0xFF4EDEA3)
val VeyraSecondaryContainer = Color(0xFF00A572)
val VeyraOnSecondary = Color(0xFF003824)
val VeyraSecondaryFixed = Color(0xFF6FFBBE)

// Tertiary Warm Marigold (VIP / Premium)
val VeyraTertiary = Color(0xFFFFD7AB)
val VeyraTertiaryContainer = Color(0xFFFFB34E)

// Text & Outline
val VeyraOnSurface = Color(0xFFE7E0E9)
val VeyraOnSurfaceVariant = Color(0xFFA39EAF)
val VeyraTextPrimary = Color(0xFFFFFFFF)
val VeyraTextSecondary = Color(0xFFA39EAF)
val VeyraTextMuted = Color(0xFF686275)
val VeyraOutline = Color(0xFF859583)
val VeyraOutlineVariant = Color(0xFF3C4A3C)
val VeyraBorderGlass = Color.White.copy(alpha = 0.08f)
val VeyraBorderFocus = Color(0xFF1FDF64).copy(alpha = 0.45f)

// Error
val VeyraError = Color(0xFFFFB4AB)
val VeyraOnError = Color(0xFF690005)
val VeyraErrorContainer = Color(0xFF93000A)

// Compatibility aliases for existing references
val NeonGreen = VeyraPrimaryContainer
val PrimaryDark = VeyraSecondaryContainer
val DarkBackground = VeyraBackground
val DarkSurface = VeyraSurface
val DarkSurfaceSecondary = VeyraSurfaceContainerLow
val DarkBorder = VeyraOutlineVariant
val DarkSearchBar = VeyraSurfaceContainer
val DarkSearchBarBorder = VeyraOutlineVariant
val TextPrimary = VeyraTextPrimary
val TextSecondary = VeyraTextSecondary
val TextMuted = VeyraTextMuted
val ErrorColor = VeyraError
