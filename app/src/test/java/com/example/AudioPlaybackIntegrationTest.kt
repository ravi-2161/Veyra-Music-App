package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.UserPreferencesRepository
import com.example.service.audio.AudioPlaybackManager
import com.example.service.audio.VeyraMediaPlaybackService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AudioPlaybackIntegrationTest {

    @Test
    fun `verify default headphone disconnect preferences`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = UserPreferencesRepository(context)

        // Default: pause on disconnect is true, resume on reconnect is false
        assertTrue(prefs.pauseOnHeadphonesDisconnected)
        assertFalse(prefs.resumeOnHeadphonesConnected)

        // Verify toggling works
        prefs.pauseOnHeadphonesDisconnected = false
        assertFalse(prefs.pauseOnHeadphonesDisconnected)

        prefs.resumeOnHeadphonesConnected = true
        assertTrue(prefs.resumeOnHeadphonesConnected)

        // Reset
        prefs.pauseOnHeadphonesDisconnected = true
        prefs.resumeOnHeadphonesConnected = false
    }

    @Test
    fun `verify media playback notification channel configuration`() {
        assertEquals("veyra_media_playback_channel", VeyraMediaPlaybackService.NOTIFICATION_CHANNEL_ID)
    }

    @Test
    fun `verify shared player initialization and queue integrity`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manager = AudioPlaybackManager(context)

        assertNotNull(manager)
        assertTrue(manager.queue.value.isNotEmpty())
        assertNotNull(manager.currentSong.value)
        assertFalse(manager.isPlaying.value)

        val player = AudioPlaybackManager.getSharedPlayer(context)
        assertNotNull(player)
    }

    @Test
    fun `verify playSong starts playback without exception`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manager = AudioPlaybackManager(context)
        var errorOccurred: String? = null
        manager.setOnPlaybackErrorListener { errorOccurred = it }

        val song = com.example.data.CatalogData.SONGS.first()
        manager.playSong(song)
        assertEquals(song.id, manager.currentSong.value.id)
        if (errorOccurred != null) {
            println("PLAYBACK ERROR IN TEST: $errorOccurred")
        }
        assertEquals(null, errorOccurred)
    }

    @Test
    fun `verify JioSaavn DES decryptMediaUrl`() {
        val service = com.example.service.api.JioSaavnService()
        val url = service.decryptMediaUrl("ID2ieOjCrwfgWvL5sXl4B1ImC5QfbsDyzMwHN+ojNtGhEfYjAOq2kgN7mqOFzz2nkTRzegOkMvBW+VUYY+ziBRw7tS9a8Gtq")
        println("DECRYPTED MEDIA URL RESULT: $url")
        assertNotNull(url)
        assertTrue(url!!.startsWith("http"))
    }
}
