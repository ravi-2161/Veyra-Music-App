package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.CatalogData
import com.example.data.MusicBrainzCacheRepository
import com.example.data.UserPreferencesRepository
import com.example.model.MusicBrainzArtist
import com.example.model.MusicBrainzReleaseGroup
import com.example.model.MusicBrainzTrack
import com.example.model.Song
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MusicBrainzIntegrationTest {

    private lateinit var context: Context
    private lateinit var prefs: UserPreferencesRepository
    private lateinit var repo: MusicBrainzCacheRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        prefs = UserPreferencesRepository(context)
        repo = MusicBrainzCacheRepository()
    }

    @Test
    fun testArtistMbidPersistence() {
        val artistName = "Sid Sriram"
        val mbid = "a07cb2ad-1f87-4ca7-b248-cb586e969d72"

        prefs.saveArtistMbid(artistName, mbid)
        val retrieved = prefs.getArtistMbid(artistName)

        assertEquals("MBID must match saved value", mbid, retrieved)
    }

    @Test
    fun testDefaultPreseededMbids() {
        val anirudhMbid = prefs.getArtistMbid("Anirudh Ravichander")
        assertNotNull("Anirudh MBID should be pre-seeded", anirudhMbid)
        assertEquals("4094bb9a-76cc-4d37-9755-9ea3c7e77a2d", anirudhMbid)

        val rahmanMbid = prefs.getArtistMbid("A. R. Rahman")
        assertNotNull("A. R. Rahman MBID should be pre-seeded", rahmanMbid)
        assertEquals("e0bba708-bdd3-478d-84ea-c706413d902e", rahmanMbid)
    }

    @Test
    fun testMatchTracksWithCatalogue() {
        val sampleSongs = listOf(
            Song(
                id = "song-1",
                title = "Why This Kolaveri Di",
                artist = "Anirudh Ravichander",
                album = "3",
                duration = "4:05",
                durationSec = 245,
                artworkUrl = "https://example.com/art.jpg"
            ),
            Song(
                id = "song-2",
                title = "Arabic Kuthu",
                artist = "Anirudh Ravichander",
                album = "Beast",
                duration = "4:39",
                durationSec = 279,
                artworkUrl = "https://example.com/art2.jpg"
            )
        )

        val mbTracks = listOf(
            MusicBrainzTrack(
                mbid = "rec-1",
                title = "Why This Kolaveri Di?",
                lengthMs = 245000L,
                position = 1,
                artistCredit = "Anirudh Ravichander"
            ),
            MusicBrainzTrack(
                mbid = "rec-2",
                title = "Arabic Kuthu - Halamithi Habibo",
                lengthMs = 279000L,
                position = 2,
                artistCredit = "Anirudh"
            ),
            MusicBrainzTrack(
                mbid = "rec-3",
                title = "Random Rare Instrumental Track",
                lengthMs = 180000L,
                position = 3,
                artistCredit = "Unknown"
            )
        )

        val matched = repo.matchTracksWithCatalogue(mbTracks, sampleSongs)
        assertEquals(3, matched.size)

        // Track 1 should match song-1
        assertNotNull("Why This Kolaveri Di should be matched with catalog", matched[0].matchedVeyraSong)
        assertEquals("song-1", matched[0].matchedVeyraSong?.id)

        // Track 2 should match song-2
        assertNotNull("Arabic Kuthu should be matched with catalog", matched[1].matchedVeyraSong)
        assertEquals("song-2", matched[1].matchedVeyraSong?.id)

        // Track 3 has no match in catalogue
        assertEquals(null, matched[2].matchedVeyraSong)
    }

    @Test
    fun testMusicBrainzArtistModel() {
        val artist = MusicBrainzArtist(
            mbid = "4094bb9a-76cc-4d37-9755-9ea3c7e77a2d",
            name = "Anirudh Ravichander",
            sortName = "Ravichander, Anirudh",
            country = "IN",
            area = "India",
            artistType = "Person",
            disambiguation = "Indian film composer and playback singer",
            musicbrainzUrl = "https://musicbrainz.org/artist/4094bb9a-76cc-4d37-9755-9ea3c7e77a2d",
            lifeSpan = "Active since 1990",
            isEnded = false
        )

        assertEquals("4094bb9a-76cc-4d37-9755-9ea3c7e77a2d", artist.mbid)
        assertEquals("Indian film composer and playback singer", artist.disambiguation)
        assertTrue(artist.musicbrainzUrl.contains("musicbrainz.org/artist/"))
    }

    @Test
    fun testMusicBrainzReleaseGroupModel() {
        val rg = MusicBrainzReleaseGroup(
            mbid = "rg-101",
            title = "Jawan",
            primaryType = "Album",
            secondaryTypes = listOf("Soundtrack"),
            firstReleaseDate = "2023-09-07",
            artistCredit = "Anirudh Ravichander",
            coverArtUrl = "https://coverartarchive.org/release-group/rg-101/front-250.jpg"
        )

        assertEquals("Jawan", rg.title)
        assertEquals("Album", rg.primaryType)
        assertTrue(rg.secondaryTypes.contains("Soundtrack"))
        assertEquals("https://coverartarchive.org/release-group/rg-101/front-250.jpg", rg.coverArtUrl)
    }
}
