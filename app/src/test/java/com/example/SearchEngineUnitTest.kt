package com.example

import com.example.data.CatalogData
import com.example.model.Song
import com.example.service.search.FuzzyMatcher
import com.example.service.search.SearchEngine
import com.example.service.search.SearchNormalizer
import com.example.service.search.SongSearchScorer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SearchEngineUnitTest {

    private val songs = CatalogData.SONGS
    private val artists = CatalogData.ARTISTS

    @Before
    fun setUp() {
        SearchEngine.clearCache()
    }

    @Test
    fun testSearchNormalizer_preservesTamilAndNormalizesPunctuation() {
        val tamilText = "  மறக்குமா   நெஞ்சம்!  "
        val normalized = SearchNormalizer.normalize(tamilText)
        assertEquals("மறக்குமா நெஞ்சம்", normalized)

        val punctuated = "  WHY  THIS-KOLAVERI...  "
        val normalizedPunct = SearchNormalizer.normalize(punctuated)
        assertEquals("why this kolaveri", normalizedPunct)

        val dotsInName = "A.R. Rahman"
        val normalizedName = SearchNormalizer.normalize(dotsInName)
        assertEquals("ar rahman", normalizedName)
    }

    @Test
    fun testExactSearch_Anirudh() {
        val results = SearchEngine.searchSongs("Anirudh", songs)
        assertFalse(results.isEmpty())
        // All top tracks should be by Anirudh Ravichander
        assertTrue(results.first().artist.contains("Anirudh", ignoreCase = true))

        val artistResults = SearchEngine.searchArtists("Anirudh", artists)
        assertFalse(artistResults.isEmpty())
        assertEquals("Anirudh", artistResults.first().name)
    }

    @Test
    fun testPartialSearch_anir() {
        val results = SearchEngine.searchSongs("anir", songs)
        assertFalse(results.isEmpty())
        assertTrue(results.any { it.artist.contains("Anirudh", ignoreCase = true) })

        val artistResults = SearchEngine.searchArtists("anir", artists)
        assertFalse(artistResults.isEmpty())
        assertEquals("Anirudh", artistResults.first().name)
    }

    @Test
    fun testTypoSearch_aniruth_matchesAnirudh() {
        val results = SearchEngine.searchSongs("aniruth", songs)
        assertFalse("Search for 'aniruth' should return Anirudh tracks via typo tolerance", results.isEmpty())
        assertTrue(results.first().artist.contains("Anirudh", ignoreCase = true))

        val artistResults = SearchEngine.searchArtists("aniruth", artists)
        assertFalse(artistResults.isEmpty())
        assertEquals("Anirudh", artistResults.first().name)
    }

    @Test
    fun testSongTitle_and_PartialTitle_withTypoTolerance() {
        // Song title exact / partial
        val songWithKolaveri = Song(
            id = "test-kolaveri",
            title = "Why This Kolaveri Di",
            artist = "Dhanush, Anirudh",
            duration = "4:05",
            durationSec = 245,
            artworkUrl = "https://example.com/art.jpg",
            streamUrl = "https://example.com/stream.mp4"
        )
        val testPool = songs + songWithKolaveri

        // 1. Partial title
        val res1 = SearchEngine.searchSongs("kolaveri", testPool)
        assertFalse(res1.isEmpty())
        assertEquals("Why This Kolaveri Di", res1.first().title)

        // 2. Full phrase
        val res2 = SearchEngine.searchSongs("why this kolaveri", testPool)
        assertFalse(res2.isEmpty())
        assertEquals("Why This Kolaveri Di", res2.first().title)

        // 3. Typo in title: 'kolavari' instead of 'kolaveri'
        val res3 = SearchEngine.searchSongs("kolavari", testPool)
        assertFalse("Typo 'kolavari' should match 'Why This Kolaveri Di'", res3.isEmpty())
        assertEquals("Why This Kolaveri Di", res3.first().title)

        // 4. Multi-word with typo: 'why this kolavari'
        val res4 = SearchEngine.searchSongs("why this kolavari", testPool)
        assertFalse("Typo 'why this kolavari' should match 'Why This Kolaveri Di'", res4.isEmpty())
        assertEquals("Why This Kolaveri Di", res4.first().title)
    }

    @Test
    fun testArtist_A_R_Rahman_and_Variations() {
        val results1 = SearchEngine.searchSongs("A R Rahman", songs)
        assertFalse(results1.isEmpty())
        assertTrue(results1.first().artist.contains("Rahman", ignoreCase = true))

        val results2 = SearchEngine.searchSongs("ar rahman", songs)
        assertFalse(results2.isEmpty())
        assertTrue(results2.first().artist.contains("Rahman", ignoreCase = true))
    }

    @Test
    fun testAlbumSearch() {
        // Master, Leo, Don, Jailer
        val masterSongs = SearchEngine.searchSongs("Master", songs)
        assertFalse(masterSongs.isEmpty())
        assertTrue(masterSongs.any { it.album.equals("Master", ignoreCase = true) })

        val jailerSongs = SearchEngine.searchSongs("Jailer", songs)
        assertFalse(jailerSongs.isEmpty())
        assertTrue(jailerSongs.any { it.album.equals("Jailer", ignoreCase = true) })
    }

    @Test
    fun testTamilUnicodeSearch() {
        val tamilSong = Song(
            id = "test-tamil",
            title = "மறக்குமா நெஞ்சம்",
            artist = "A.R. Rahman",
            duration = "4:15",
            durationSec = 255,
            language = "Tamil",
            artworkUrl = "https://example.com/art.jpg",
            streamUrl = "https://example.com/stream.mp4"
        )
        val pool = songs + tamilSong

        val results = SearchEngine.searchSongs("மறக்குமா", pool)
        assertFalse("Should find song with Tamil script title", results.isEmpty())
        assertEquals("மறக்குமா நெஞ்சம்", results.first().title)

        // Mixed query
        val mixedResults = SearchEngine.searchSongs("rahman மறக்குமா", pool)
        assertFalse(mixedResults.isEmpty())
        assertEquals("மறக்குமா நெஞ்சம்", mixedResults.first().title)
    }

    @Test
    fun testCombinedSearch_MultiToken() {
        // "anirudh party" or "anirudh romantic"
        val results = SearchEngine.searchSongs("anirudh party", songs)
        assertFalse(results.isEmpty())
        // Top tracks should be party songs composed by Anirudh (e.g. Vaathi Coming, Jalabulajangu, Badass, Kaavaalaa)
        assertTrue(results.first().artist.contains("Anirudh", ignoreCase = true))

        val tamilLoveResults = SearchEngine.searchSongs("tamil romantic", songs)
        assertFalse(tamilLoveResults.isEmpty())
        assertTrue(tamilLoveResults.first().language.equals("Tamil", ignoreCase = true))
    }

    @Test
    fun testNormalization_WithExcessiveWhitespaceAndPunctuation() {
        val query = "   -- NAAN  PIZHAI --   "
        val results = SearchEngine.searchSongs(query, songs)
        assertFalse(results.isEmpty())
        assertEquals("Naan Pizhai", results.first().title)
    }

    @Test
    fun testNoResultsQuery() {
        val results = SearchEngine.searchSongs("xyzabc123456789", songs)
        assertTrue("Unknown nonsense string should return empty list", results.isEmpty())
    }

    @Test
    fun testRepeatedSearchAndCaching() {
        val res1 = SearchEngine.searchSongs("anirudh", songs)
        val res2 = SearchEngine.searchSongs("anirudh", songs)
        assertEquals(res1.size, res2.size)
        assertEquals(res1.first().id, res2.first().id)
    }
}
