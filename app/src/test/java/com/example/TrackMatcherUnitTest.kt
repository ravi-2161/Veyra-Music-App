package com.example

import com.example.model.ExternalAudioTrack
import com.example.model.SpotifyTrack
import com.example.model.toPlayableTrack
import com.example.model.toSong
import com.example.service.matching.TrackMatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TrackMatcherUnitTest {

    private val sampleCandidates = listOf(
        ExternalAudioTrack(
            audioId = "ext_1",
            spotifyTrackId = "sp_exact_123",
            isrc = "INUM72100001",
            title = "Naan Pizhai",
            artist = "Anirudh Ravichander",
            album = "Kaathuvaakula Rendu Kaadhal",
            audioUrl = "https://cdn.example.com/audio/naan_pizhai.mp3",
            durationMs = 241000L,
            source = "FirebaseCatalog",
            isAvailable = true
        ),
        ExternalAudioTrack(
            audioId = "ext_2",
            spotifyTrackId = "sp_arabic_kuthu",
            isrc = "INUM72200002",
            title = "Arabic Kuthu",
            artist = "Anirudh Ravichander, Jonita Gandhi",
            album = "Beast",
            audioUrl = "https://cdn.example.com/audio/arabic_kuthu.mp3",
            durationMs = 277000L,
            source = "StreamCDN",
            isAvailable = true
        ),
        ExternalAudioTrack(
            audioId = "ext_3",
            spotifyTrackId = null,
            isrc = "INUM71100003",
            title = "Why This Kolaveri Di",
            artist = "Dhanush, Anirudh Ravichander",
            album = "3",
            audioUrl = "https://cdn.example.com/audio/kolaveri.mp3",
            durationMs = 245000L,
            source = "FirebaseCatalog",
            isAvailable = true
        ),
        ExternalAudioTrack(
            audioId = "ext_4_unavailable",
            spotifyTrackId = "sp_unavail",
            isrc = null,
            title = "Rare Acoustic Track",
            artist = "Indie Artist",
            album = "Demo Tape",
            audioUrl = "",
            durationMs = 180000L,
            source = "External",
            isAvailable = false
        )
    )

    @Test
    fun testPriority1_exactSpotifyIdMatch() {
        val target = SpotifyTrack(
            spotifyTrackId = "sp_exact_123",
            title = "Naan Pizhai (Different Title Remaster)",
            artistName = "Different Artist Credit",
            isrc = "DIFFERENT_ISRC"
        )

        val result = TrackMatcher.match(target, sampleCandidates)
        assertTrue(result.matched)
        assertEquals(1.0f, result.confidence, 0.01f)
        assertEquals("FirebaseCatalog", result.source)
        assertNotNull(result.playableTrack)
        assertEquals("https://cdn.example.com/audio/naan_pizhai.mp3", result.playableTrack?.audioUrl)
    }

    @Test
    fun testPriority2_exactIsrcMatch() {
        val target = SpotifyTrack(
            spotifyTrackId = "sp_random_456",
            title = "Why This Kolaveri Di - The Moonu Song",
            artistName = "Dhanush",
            isrc = "INUM71100003"
        )

        val result = TrackMatcher.match(target, sampleCandidates)
        assertTrue(result.matched)
        assertEquals(0.98f, result.confidence, 0.01f)
        assertEquals("FirebaseCatalog", result.source)
        assertNotNull(result.playableTrack)
        assertEquals("https://cdn.example.com/audio/kolaveri.mp3", result.playableTrack?.audioUrl)
    }

    @Test
    fun testPriority3_normalizedTitleAndArtistMatch() {
        val target = SpotifyTrack(
            spotifyTrackId = "sp_new_999",
            title = "Arabic Kuthu (From \"Beast\") [Remastered]",
            artistName = "Anirudh Ravichander feat. Jonita Gandhi",
            durationMs = 277000L
        )

        val result = TrackMatcher.match(target, sampleCandidates)
        assertTrue(result.matched)
        assertTrue(result.confidence >= 0.85f)
        assertEquals("StreamCDN", result.source)
        assertNotNull(result.playableTrack)
        assertEquals("https://cdn.example.com/audio/arabic_kuthu.mp3", result.playableTrack?.audioUrl)
    }

    @Test
    fun testFuzzyMatching_highConfidence() {
        val target = SpotifyTrack(
            spotifyTrackId = "sp_fuzzy_111",
            title = "Why This Kolaveri Di",
            artistName = "Dhanush",
            durationMs = 244000L
        )

        val result = TrackMatcher.match(target, sampleCandidates)
        assertTrue(result.matched)
        assertTrue(result.confidence >= 0.80f)
        assertNotNull(result.playableTrack)
    }

    @Test
    fun testUnmatched_completelyDifferentSong() {
        val target = SpotifyTrack(
            spotifyTrackId = "sp_unmatched_000",
            title = "Bohemian Rhapsody",
            artistName = "Queen",
            durationMs = 354000L
        )

        val result = TrackMatcher.match(target, sampleCandidates)
        assertFalse(result.matched)
    }

    @Test
    fun testPlayableTrack_toSongConversion() {
        val playable = sampleCandidates[0]
        val spotifyTarget = SpotifyTrack(
            spotifyTrackId = "sp_exact_123",
            title = "Naan Pizhai",
            artistName = "Anirudh Ravichander",
            albumName = "Kaathuvaakula Rendu Kaadhal",
            artworkUrl = "https://example.com/art.jpg",
            durationMs = 241000L
        )

        val match = TrackMatcher.match(spotifyTarget, listOf(playable))
        assertTrue(match.matched)
        val song = match.playableTrack!!.toSong()

        assertEquals("Naan Pizhai", song.title)
        assertEquals("Anirudh Ravichander", song.artist)
        assertEquals("4:01", song.duration)
        assertEquals(241, song.durationSec)
        assertEquals("https://cdn.example.com/audio/naan_pizhai.mp3", song.streamUrl)
    }
}
