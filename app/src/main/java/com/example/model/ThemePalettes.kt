package com.example.model

object ThemePalettes {
    val ALL_THEMES = listOf(
        ThemeConfig(
            id = "neon-green",
            name = "Veyra Obsidian Neon",
            primary = 0xFF1FDF64,
            secondary = 0xFF4EDEA3,
            background = 0xFF0D0B11,
            surface = 0xFF141219,
            card = 0xFF1D1A21
        ),
        ThemeConfig(
            id = "sunset-orange",
            name = "Sunset Orange",
            primary = 0xFFFF9F1C,
            secondary = 0xFFFF4D63,
            background = 0xFF160C08,
            surface = 0xFF21130D,
            card = 0xFF2D1A12
        ),
        ThemeConfig(
            id = "purple-galaxy",
            name = "Purple Galaxy",
            primary = 0xFFA855F7,
            secondary = 0xFFC084FC,
            background = 0xFF0D0818,
            surface = 0xFF160F24,
            card = 0xFF211636
        ),
        ThemeConfig(
            id = "blue-ocean",
            name = "Blue Ocean",
            primary = 0xFF12BFFF,
            secondary = 0xFF00E5FF,
            background = 0xFF06121E,
            surface = 0xFF0D1E2D,
            card = 0xFF13293D
        ),
        ThemeConfig(
            id = "rose-pink",
            name = "Rose Pink",
            primary = 0xFFFF4FA3,
            secondary = 0xFFFB7185,
            background = 0xFF180913,
            surface = 0xFF240E1D,
            card = 0xFF331429
        ),
        ThemeConfig(
            id = "dark-red",
            name = "Dark Red",
            primary = 0xFFFF303F,
            secondary = 0xFFFF66B2,
            background = 0xFF170707,
            surface = 0xFF240C0C,
            card = 0xFF361212
        ),
        ThemeConfig(
            id = "cyan-teal",
            name = "Cyan Teal",
            primary = 0xFF19E6D2,
            secondary = 0xFF38BDF8,
            background = 0xFF06191D,
            surface = 0xFF0D252B,
            card = 0xFF13353D
        ),
        ThemeConfig(
            id = "golden-yellow",
            name = "Golden Yellow",
            primary = 0xFFFFD43B,
            secondary = 0xFFFF9F1C,
            background = 0xFF171207,
            surface = 0xFF241D0C,
            card = 0xFF362B12
        ),
        ThemeConfig(
            id = "midnight-violet",
            name = "Midnight Violet",
            primary = 0xFFBD72FF,
            secondary = 0xFF818CF8,
            background = 0xFF10091D,
            surface = 0xFF1A102E,
            card = 0xFF271844
        ),
        ThemeConfig(
            id = "forest-green",
            name = "Forest Green",
            primary = 0xFF20E89A,
            secondary = 0xFF34D399,
            background = 0xFF061811,
            surface = 0xFF0D251C,
            card = 0xFF123629
        ),
        ThemeConfig(
            id = "ice-blue",
            name = "Ice Blue",
            primary = 0xFF45CFFF,
            secondary = 0xFF60A5FA,
            background = 0xFF071421,
            surface = 0xFF0E2033,
            card = 0xFF152D47
        ),
        ThemeConfig(
            id = "magenta",
            name = "Magenta",
            primary = 0xFFF02DDB,
            secondary = 0xFFA855F7,
            background = 0xFF180817,
            surface = 0xFF240E23,
            card = 0xFF361435
        ),
        ThemeConfig(
            id = "midnight-navy",
            name = "Midnight Navy",
            primary = 0xFF37B9FF,
            secondary = 0xFF3B82F6,
            background = 0xFF071321,
            surface = 0xFF0F1E33,
            card = 0xFF162B47
        ),
        ThemeConfig(
            id = "pastel-lavender",
            name = "Pastel Lavender",
            primary = 0xFF9333EA,
            secondary = 0xFF7C3AED,
            background = 0xFFF5F3FF,
            surface = 0xFFEDE9FE,
            card = 0xFFDDD6FE,
            isLight = true
        ),
        ThemeConfig(
            id = "charcoal-grey",
            name = "Charcoal Grey",
            primary = 0xFFE4E4E7,
            secondary = 0xFFA1A1AA,
            background = 0xFF111318,
            surface = 0xFF181B22,
            card = 0xFF222730
        ),
        ThemeConfig(
            id = "aqua-mint",
            name = "Aqua Mint",
            primary = 0xFF49F5D0,
            secondary = 0xFF2DD4BF,
            background = 0xFF071A18,
            surface = 0xFF0E2926,
            card = 0xFF153B37
        ),
        ThemeConfig(
            id = "warm-coral",
            name = "Warm Coral",
            primary = 0xFFFF8066,
            secondary = 0xFFFB923C,
            background = 0xFF1C0E0A,
            surface = 0xFF291610,
            card = 0xFF3B2018
        ),
        ThemeConfig(
            id = "ultra-violet",
            name = "Ultra Violet",
            primary = 0xFF9D4DFF,
            secondary = 0xFFC084FC,
            background = 0xFF100719,
            surface = 0xFF1B0D2A,
            card = 0xFF29143F
        )
    )

    fun getThemeById(id: String): ThemeConfig {
        return ALL_THEMES.find { it.id == id } ?: ALL_THEMES[0]
    }
}
