package com.example

import com.example.model.AudioQuality
import com.example.model.ThemePalettes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun testAudioQualityBitrates() {
        assertEquals("320kbps", AudioQuality.HI_FI.bitrate)
        assertEquals("160kbps", AudioQuality.HIGH.bitrate)
        assertEquals(AudioQuality.HI_FI, AudioQuality.fromBitrate("320kbps"))
        assertEquals(AudioQuality.DATA_SAVER, AudioQuality.fromBitrate("48kbps"))
    }

    @Test
    fun testThemePaletteRetrieval() {
        val theme = ThemePalettes.getThemeById("neon-green")
        assertNotNull(theme)
        assertEquals("Veyra Obsidian Neon", theme.name)
        assertEquals(0xFF1FDF64, theme.primary)
    }
}
