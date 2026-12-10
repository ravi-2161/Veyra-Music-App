package com.example.service.matching

import com.example.model.ExternalAudioTrack
import com.example.model.MatchResult
import com.example.model.PlayableTrack
import com.example.model.SpotifyTrack
import java.text.Normalizer
import java.util.Locale
import kotlin.math.max

/**
 * High-precision Track Matching Engine matching Spotify discovery metadata
 * to authorized external audio catalog tracks.
 */
object TrackMatcher {

    /**
     * Matches a SpotifyTrack against a pool of candidate ExternalAudioTracks.
     * Follows strict 5-tier priority:
     * 1. Exact Spotify Track ID mapping (Confidence 1.0)
     * 2. Exact ISRC (Confidence 0.98)
     * 3. Normalized title + normalized artist (Confidence 0.92)
     * 4. Normalized title + artist + album (Confidence 0.88)
     * 5. High-confidence fuzzy matching (Confidence >= 0.80)
     */
    fun match(
        spotifyTrack: SpotifyTrack,
        candidates: List<ExternalAudioTrack>
    ): MatchResult {
        if (candidates.isEmpty()) {
            return MatchResult(
                matched = false,
                confidence = 0f,
                source = "None",
                reason = "No candidates in audio catalogue"
            )
        }

        // Priority 1: Exact Spotify Track ID mapping
        val idMatch = candidates.firstOrNull {
            !it.spotifyTrackId.isNullOrBlank() && it.spotifyTrackId == spotifyTrack.spotifyTrackId
        }
        if (idMatch != null && idMatch.isAvailable && idMatch.audioUrl.isNotBlank()) {
            return MatchResult(
                matched = true,
                confidence = 1.0f,
                source = idMatch.source,
                reason = "Exact Spotify Track ID match",
                playableTrack = idMatch.toPlayable(spotifyTrack)
            )
        }

        // Priority 2: Exact ISRC
        if (!spotifyTrack.isrc.isNullOrBlank()) {
            val isrcNorm = spotifyTrack.isrc.trim().uppercase(Locale.ROOT)
            val isrcMatch = candidates.firstOrNull {
                !it.isrc.isNullOrBlank() && it.isrc.trim().uppercase(Locale.ROOT) == isrcNorm
            }
            if (isrcMatch != null && isrcMatch.isAvailable && isrcMatch.audioUrl.isNotBlank()) {
                return MatchResult(
                    matched = true,
                    confidence = 0.98f,
                    source = isrcMatch.source,
                    reason = "Exact ISRC match (${spotifyTrack.isrc})",
                    playableTrack = isrcMatch.toPlayable(spotifyTrack)
                )
            }
        }

        val targetTitleNorm = normalizeString(spotifyTrack.title)
        val targetArtistNorm = normalizeArtist(spotifyTrack.artistName)
        val targetAlbumNorm = normalizeString(spotifyTrack.albumName)

        // Priority 3: Normalized title + normalized artist
        val titleArtistMatch = candidates.firstOrNull { candidate ->
            val candTitleNorm = normalizeString(candidate.title)
            val candArtistNorm = normalizeArtist(candidate.artist)

            candTitleNorm == targetTitleNorm && (
                candArtistNorm == targetArtistNorm ||
                candArtistNorm.contains(targetArtistNorm) ||
                targetArtistNorm.contains(candArtistNorm)
            )
        }
        if (titleArtistMatch != null && titleArtistMatch.isAvailable && titleArtistMatch.audioUrl.isNotBlank()) {
            val durationPenalty = calculateDurationPenalty(spotifyTrack.durationMs, titleArtistMatch.durationMs)
            val confidence = (0.92f - durationPenalty).coerceAtLeast(0.75f)
            if (confidence >= 0.80f) {
                return MatchResult(
                    matched = true,
                    confidence = confidence,
                    source = titleArtistMatch.source,
                    reason = "Normalized Title + Artist match",
                    playableTrack = titleArtistMatch.toPlayable(spotifyTrack)
                )
            }
        }

        // Priority 4: Normalized title + artist + album
        val fullMetadataMatch = candidates.firstOrNull { candidate ->
            val candTitleNorm = normalizeString(candidate.title)
            val candArtistNorm = normalizeArtist(candidate.artist)
            val candAlbumNorm = normalizeString(candidate.album)

            candTitleNorm == targetTitleNorm &&
            (candArtistNorm.contains(targetArtistNorm) || targetArtistNorm.contains(candArtistNorm)) &&
            (candAlbumNorm == targetAlbumNorm || candAlbumNorm.contains(targetAlbumNorm) || targetAlbumNorm.contains(candAlbumNorm))
        }
        if (fullMetadataMatch != null && fullMetadataMatch.isAvailable && fullMetadataMatch.audioUrl.isNotBlank()) {
            return MatchResult(
                matched = true,
                confidence = 0.88f,
                source = fullMetadataMatch.source,
                reason = "Normalized Title + Artist + Album match",
                playableTrack = fullMetadataMatch.toPlayable(spotifyTrack)
            )
        }

        // Priority 5: High-confidence fuzzy matching only when score >= 0.80f
        var bestCandidate: ExternalAudioTrack? = null
        var bestScore = 0f
        var bestReason = ""

        for (candidate in candidates) {
            if (!candidate.isAvailable || candidate.audioUrl.isBlank()) continue

            val candTitle = normalizeString(candidate.title)
            val candArtist = normalizeArtist(candidate.artist)

            val titleSim = calculateSimilarity(targetTitleNorm, candTitle)
            val artistSim = calculateSimilarity(targetArtistNorm, candArtist)

            if (titleSim >= 0.75f && artistSim >= 0.60f) {
                var combined = (titleSim * 0.65f) + (artistSim * 0.35f)
                val durPenalty = calculateDurationPenalty(spotifyTrack.durationMs, candidate.durationMs)
                combined -= durPenalty

                if (combined > bestScore) {
                    bestScore = combined
                    bestCandidate = candidate
                    bestReason = "Fuzzy match (Title sim ${(titleSim * 100).toInt()}%, Artist sim ${(artistSim * 100).toInt()}%)"
                }
            }
        }

        if (bestCandidate != null && bestScore >= 0.80f) {
            return MatchResult(
                matched = true,
                confidence = bestScore,
                source = bestCandidate.source,
                reason = bestReason,
                playableTrack = bestCandidate.toPlayable(spotifyTrack)
            )
        }

        return MatchResult(
            matched = false,
            confidence = bestScore,
            source = "None",
            reason = "No high-confidence match found in authorized catalogue"
        )
    }

    /**
     * Normalizes titles by stripping punctuation, deluxe/remaster/soundtrack tags, and diacritics.
     */
    fun normalizeString(input: String): String {
        if (input.isBlank()) return ""
        var s = Normalizer.normalize(input, Normalizer.Form.NFD)
            .replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
            .lowercase(Locale.ROOT)

        // Remove common bracketed/parenthetical metadata noise
        s = s.replace("\\(.*?\\)".toRegex(), " ")
        s = s.replace("\\[.*?\\]".toRegex(), " ")
        s = s.replace("-.*?(remaster|deluxe|soundtrack|audio|lyric|video|version).*".toRegex(), " ")
        s = s.replace("(remastered|deluxe edition|from \".*?\"|original motion picture soundtrack|live|edit)".toRegex(), " ")

        // Strip punctuation
        s = s.replace("[^a-z0-9\\s]".toRegex(), " ")

        // Collapse whitespace
        return s.trim().replace("\\s+".toRegex(), " ")
    }

    /**
     * Normalizes artist strings, stripping "feat", "ft", "and", "&", etc.
     */
    fun normalizeArtist(input: String): String {
        if (input.isBlank()) return ""
        var s = normalizeString(input)
        s = s.replace("(feat|ft|featuring|and|with|prod by).*".toRegex(), " ")
        return s.trim().replace("\\s+".toRegex(), " ")
    }

    /**
     * String similarity ratio using normalized Levenshtein distance.
     */
    fun calculateSimilarity(s1: String, s2: String): Float {
        if (s1 == s2) return 1.0f
        if (s1.isEmpty() || s2.isEmpty()) return 0.0f

        val longer = if (s1.length >= s2.length) s1 else s2
        val shorter = if (s1.length >= s2.length) s2 else s1

        // Substring / containment bonus
        if (longer.contains(shorter) && shorter.length >= 4) {
            return 0.85f + (shorter.length.toFloat() / longer.length.toFloat()) * 0.15f
        }

        val distance = levenshteinDistance(s1, s2)
        val maxLen = max(s1.length, s2.length)
        return (1.0f - (distance.toFloat() / maxLen.toFloat())).coerceIn(0.0f, 1.0f)
    }

    private fun levenshteinDistance(lhs: CharSequence, rhs: CharSequence): Int {
        var cost = IntArray(lhs.length + 1) { it }
        var newCost = IntArray(lhs.length + 1) { 0 }

        for (i in 1..rhs.length) {
            newCost[0] = i
            for (j in 1..lhs.length) {
                val match = if (lhs[j - 1] == rhs[i - 1]) 0 else 1
                val costReplace = cost[j - 1] + match
                val costInsert = cost[j] + 1
                val costDelete = newCost[j - 1] + 1
                newCost[j] = minOf(costInsert, costDelete, costReplace)
            }
            val swap = cost
            cost = newCost
            newCost = swap
        }
        return cost[lhs.length]
    }

    private fun calculateDurationPenalty(targetMs: Long, candMs: Long): Float {
        if (targetMs <= 0 || candMs <= 0) return 0f
        val diffSec = Math.abs(targetMs - candMs) / 1000
        return when {
            diffSec <= 10 -> 0f
            diffSec <= 25 -> 0.04f
            diffSec <= 45 -> 0.10f
            else -> 0.20f
        }
    }

    private fun ExternalAudioTrack.toPlayable(spotifyTrack: SpotifyTrack): PlayableTrack {
        return PlayableTrack(
            id = "matched_${audioId.ifBlank { spotifyTrack.spotifyTrackId }}",
            spotifyTrackId = spotifyTrack.spotifyTrackId,
            isrc = spotifyTrack.isrc ?: isrc,
            title = spotifyTrack.title.ifBlank { title },
            artist = spotifyTrack.artistName.ifBlank { artist },
            album = spotifyTrack.albumName.ifBlank { album },
            artworkUrl = spotifyTrack.artworkUrl.ifBlank { artworkUrl },
            audioUrl = audioUrl,
            durationMs = if (durationMs > 0) durationMs else spotifyTrack.durationMs,
            source = source,
            isAvailable = true
        )
    }
}
