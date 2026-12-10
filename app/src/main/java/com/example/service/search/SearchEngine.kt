package com.example.service.search

import com.example.model.Artist
import com.example.model.Playlist
import com.example.model.Song
import java.util.Locale
import kotlin.math.abs
import kotlin.math.min

/**
 * Normalizes text while strictly preserving Tamil characters (Unicode block \u0B80..\u0BFF),
 * English alphanumerics, and standard word boundaries.
 * Collapses multiple spaces and strips non-Tamil punctuation marks.
 */
object SearchNormalizer {
    fun normalize(text: String): String {
        if (text.isBlank()) return ""
        val lower = text.lowercase(Locale.ROOT)
        val sb = StringBuilder()
        for (ch in lower) {
            when {
                ch.isLetterOrDigit() -> sb.append(ch)
                ch in '\u0B80'..'\u0BFF' -> sb.append(ch) // Tamil Unicode characters preserved completely
                ch.isWhitespace() || ch == '-' || ch == '_' || ch == '/' || ch == '•' -> {
                    if (sb.isNotEmpty() && sb.last() != ' ') {
                        sb.append(' ')
                    }
                }
                // Discard other punctuation characters (.,!?'":;()[]{}~`^&*+=)
            }
        }
        return sb.toString().trim()
    }

    /**
     * Splits normalized text into distinct tokens for multi-word search queries.
     */
    fun tokenize(text: String): List<String> {
        val norm = normalize(text)
        return norm.split(' ').filter { it.isNotBlank() }
    }

    /**
     * Generates a phonetic representation for South Indian transliteration variations
     * (e.g. aniruth -> anirudh, kolavari -> kolaveri, waathi -> vaathi, marakkumaa -> marakkuma).
     */
    fun phoneticKey(text: String): String {
        return normalize(text)
            .replace("th", "dh")
            .replace("dh", "d")
            .replace("w", "v")
            .replace("aa", "a")
            .replace("ee", "i")
            .replace("oo", "u")
            .replace("ii", "i")
            .replace("sh", "s")
            .replace("ch", "c")
            .replace("zh", "l") // Tamil 'zha' often written as 'la' or 'll'
            .replace("ri", "re") // kolavari -> kolaveri
            .replace("ra", "re")
    }
}

/**
 * High-performance, lightweight fuzzy matcher for typo tolerance.
 */
object FuzzyMatcher {
    fun levenshteinDistance(s1: String, s2: String): Int {
        if (s1 == s2) return 0
        if (s1.isEmpty()) return s2.length
        if (s2.isEmpty()) return s1.length

        val d = Array(s1.length + 1) { IntArray(s2.length + 1) }
        for (i in 0..s1.length) d[i][0] = i
        for (j in 0..s2.length) d[0][j] = j

        for (i in 1..s1.length) {
            for (j in 1..s2.length) {
                val cost = if (s1[i - 1] == s2[j - 1]) 0 else 1
                d[i][j] = min(
                    min(d[i - 1][j] + 1, d[i][j - 1] + 1),
                    d[i - 1][j - 1] + cost
                )
            }
        }
        return d[s1.length][s2.length]
    }

    /**
     * Returns true if queryToken matches targetToken via exact match, prefix match,
     * phonetic similarity, or small edit distance.
     */
    fun isFuzzyMatch(queryToken: String, targetToken: String): Boolean {
        if (queryToken == targetToken) return true
        if (targetToken.startsWith(queryToken)) return true

        // Compare phonetic keys
        val pQuery = SearchNormalizer.phoneticKey(queryToken)
        val pTarget = SearchNormalizer.phoneticKey(targetToken)
        if (pQuery == pTarget || pTarget.startsWith(pQuery) || pTarget.contains(pQuery)) return true

        val maxAllowedDistance = when {
            queryToken.length <= 3 -> 0
            queryToken.length <= 6 -> 1
            else -> 2
        }

        if (maxAllowedDistance > 0 && abs(queryToken.length - targetToken.length) <= maxAllowedDistance) {
            val dist = levenshteinDistance(queryToken, targetToken)
            if (dist <= maxAllowedDistance) return true
        }

        return false
    }
}

/**
 * Computes an intelligent relevance score for a Song against a search query.
 */
object SongSearchScorer {
    fun score(song: Song, rawQuery: String): Int {
        val normQuery = SearchNormalizer.normalize(rawQuery)
        if (normQuery.isBlank()) return 0

        val queryTokens = SearchNormalizer.tokenize(rawQuery)
        if (queryTokens.isEmpty()) return 0

        val normTitle = SearchNormalizer.normalize(song.title)
        val normArtist = SearchNormalizer.normalize(song.artist)
        val normAlbum = SearchNormalizer.normalize(song.album)
        val normGenre = SearchNormalizer.normalize(song.genre)
        val normLanguage = SearchNormalizer.normalize(song.language)

        val pQuery = SearchNormalizer.phoneticKey(rawQuery)
        val pTitle = SearchNormalizer.phoneticKey(song.title)
        val pArtist = SearchNormalizer.phoneticKey(song.artist)

        var score = 0

        // 1. Highest priority: Exact song title match
        if (normTitle == normQuery || pTitle == pQuery) {
            score += 1500
        }
        // 2. Very high: Title starts with query
        else if (normTitle.startsWith(normQuery) || pTitle.startsWith(pQuery)) {
            score += 1000
        }
        // 3. High: Title contains query as full phrase
        else if (normTitle.contains(normQuery) || pTitle.contains(pQuery)) {
            score += 800
        }

        // 4. Exact Artist match
        if (normArtist == normQuery || pArtist == pQuery) {
            score += 700
        }
        // 5. Artist starts with or contains query
        else if (normArtist.startsWith(normQuery) || pArtist.startsWith(pQuery)) {
            score += 550
        } else if (normArtist.contains(normQuery) || pArtist.contains(pQuery)) {
            score += 450
        }

        // 6. Album match
        if (normAlbum.isNotBlank()) {
            if (normAlbum == normQuery) score += 400
            else if (normAlbum.startsWith(normQuery)) score += 320
            else if (normAlbum.contains(normQuery)) score += 240
        }

        // 7. Token-based Multi-word Matching (e.g. "anirudh kuthu", "ar rahman melody")
        val titleTokens = SearchNormalizer.tokenize(song.title)
        val artistTokens = SearchNormalizer.tokenize(song.artist)
        val albumTokens = SearchNormalizer.tokenize(song.album)

        var matchedTokensCount = 0
        for (qToken in queryTokens) {
            var tokenMatched = false

            // Check Title tokens
            for (tToken in titleTokens) {
                if (tToken == qToken) {
                    score += 160
                    tokenMatched = true
                    break
                } else if (FuzzyMatcher.isFuzzyMatch(qToken, tToken)) {
                    score += 100
                    tokenMatched = true
                    break
                }
            }

            // Check Artist tokens
            for (aToken in artistTokens) {
                if (aToken == qToken) {
                    score += 130
                    tokenMatched = true
                    break
                } else if (FuzzyMatcher.isFuzzyMatch(qToken, aToken)) {
                    score += 85
                    tokenMatched = true
                    break
                }
            }

            // Check Album tokens
            for (alToken in albumTokens) {
                if (alToken == qToken || FuzzyMatcher.isFuzzyMatch(qToken, alToken)) {
                    score += 70
                    tokenMatched = true
                    break
                }
            }

            // Check Language & Genre (e.g. "tamil", "party", "kuthu", "romantic", "melody")
            if (normLanguage == qToken || normGenre == qToken ||
                normGenre.contains(qToken) || normLanguage.contains(qToken)
            ) {
                score += 90
                tokenMatched = true
            }

            if (tokenMatched) {
                matchedTokensCount++
            }
        }

        // Bonus for multi-token coverage: If all tokens match, award major relevance bonus
        if (queryTokens.size > 1) {
            if (matchedTokensCount == queryTokens.size) {
                score += 400
            } else if (matchedTokensCount > 0) {
                score += (matchedTokensCount * 60)
            }
        }

        // Slight boost for songs with direct high-bitrate stream if matched
        if (score > 0 && !song.streamUrl.isNullOrBlank()) {
            score += 25
        }

        return score
    }
}

/**
 * Computes relevance score for an Artist.
 */
object ArtistSearchScorer {
    fun score(artist: Artist, rawQuery: String): Int {
        val normQuery = SearchNormalizer.normalize(rawQuery)
        if (normQuery.isBlank()) return 0

        val queryTokens = SearchNormalizer.tokenize(rawQuery)
        val normName = SearchNormalizer.normalize(artist.name)
        val normFull = SearchNormalizer.normalize(artist.full)

        val pQuery = SearchNormalizer.phoneticKey(rawQuery)
        val pName = SearchNormalizer.phoneticKey(artist.name)
        val pFull = SearchNormalizer.phoneticKey(artist.full)

        var score = 0
        if (normName == normQuery || normFull == normQuery || pName == pQuery || pFull == pQuery) {
            score += 1200
        } else if (normName.startsWith(normQuery) || normFull.startsWith(normQuery) || pName.startsWith(pQuery) || pFull.startsWith(pQuery)) {
            score += 900
        } else if (normName.contains(normQuery) || normFull.contains(normQuery) || pName.contains(pQuery) || pFull.contains(pQuery)) {
            score += 650
        } else {
            val nameTokens = SearchNormalizer.tokenize(artist.name) + SearchNormalizer.tokenize(artist.full)
            for (qToken in queryTokens) {
                for (nToken in nameTokens) {
                    if (nToken == qToken) {
                        score += 180
                    } else if (FuzzyMatcher.isFuzzyMatch(qToken, nToken)) {
                        score += 110
                    }
                }
            }
        }
        return score
    }
}

/**
 * Computes relevance score for a Playlist.
 */
object PlaylistSearchScorer {
    fun score(playlist: Playlist, rawQuery: String): Int {
        val normQuery = SearchNormalizer.normalize(rawQuery)
        if (normQuery.isBlank()) return 0

        val normTitle = SearchNormalizer.normalize(playlist.title)
        val normDesc = SearchNormalizer.normalize(playlist.description)

        var score = 0
        if (normTitle == normQuery) score += 1100
        else if (normTitle.startsWith(normQuery)) score += 850
        else if (normTitle.contains(normQuery)) score += 600
        else if (normDesc.contains(normQuery)) score += 300
        else {
            val queryTokens = SearchNormalizer.tokenize(rawQuery)
            val titleTokens = SearchNormalizer.tokenize(playlist.title)
            for (qToken in queryTokens) {
                for (tToken in titleTokens) {
                    if (tToken == qToken || FuzzyMatcher.isFuzzyMatch(qToken, tToken)) {
                        score += 120
                    }
                }
            }
        }
        return score
    }
}

/**
 * In-memory LRU cache to prevent re-processing identical search queries.
 */
class SearchCache<K, V>(private val maxCapacity: Int = 60) {
    private val map = object : LinkedHashMap<K, V>(maxCapacity, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<K, V>?): Boolean {
            return size > maxCapacity
        }
    }

    @Synchronized
    fun get(key: K): V? = map[key]

    @Synchronized
    fun put(key: K, value: V) {
        map[key] = value
    }

    @Synchronized
    fun clear() {
        map.clear()
    }
}

/**
 * Main Search Engine coordinating typo tolerance, token matching, ranking, and caching.
 */
object SearchEngine {
    private val songCache = SearchCache<String, List<Song>>(60)
    private val artistCache = SearchCache<String, List<Artist>>(60)
    private val playlistCache = SearchCache<String, List<Playlist>>(60)

    fun searchSongs(query: String, songs: List<Song>): List<Song> {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return emptyList()

        val cacheKey = "${SearchNormalizer.normalize(trimmed)}_${songs.size}"
        songCache.get(cacheKey)?.let { return it }

        val scored = songs.mapNotNull { song ->
            val score = SongSearchScorer.score(song, trimmed)
            if (score > 0) song to score else null
        }

        val sorted = scored.sortedWith(
            compareByDescending<Pair<Song, Int>> { it.second }
                .thenBy { it.first.title.length }
        ).map { it.first }

        songCache.put(cacheKey, sorted)
        return sorted
    }

    fun searchArtists(query: String, artists: List<Artist>): List<Artist> {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return emptyList()

        val cacheKey = "${SearchNormalizer.normalize(trimmed)}_${artists.size}"
        artistCache.get(cacheKey)?.let { return it }

        val scored = artists.mapNotNull { artist ->
            val score = ArtistSearchScorer.score(artist, trimmed)
            if (score > 0) artist to score else null
        }

        val sorted = scored.sortedByDescending { it.second }.map { it.first }
        artistCache.put(cacheKey, sorted)
        return sorted
    }

    fun searchPlaylists(query: String, playlists: List<Playlist>): List<Playlist> {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return emptyList()

        val cacheKey = "${SearchNormalizer.normalize(trimmed)}_${playlists.size}"
        playlistCache.get(cacheKey)?.let { return it }

        val scored = playlists.mapNotNull { pl ->
            val score = PlaylistSearchScorer.score(pl, trimmed)
            if (score > 0) pl to score else null
        }

        val sorted = scored.sortedByDescending { it.second }.map { it.first }
        playlistCache.put(cacheKey, sorted)
        return sorted
    }

    fun clearCache() {
        songCache.clear()
        artistCache.clear()
        playlistCache.clear()
    }
}
