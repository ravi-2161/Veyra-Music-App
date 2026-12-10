package com.example.service.matching

import com.example.data.FirebaseAudioCatalogueRepository
import com.example.model.MatchResult
import com.example.model.PlayableTrack
import com.example.model.SpotifyAlbum
import com.example.model.SpotifyArtist
import com.example.model.SpotifyPlaylist
import com.example.model.SpotifyTrack
import com.example.service.api.SpotifyMetadataService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class MatchedSearchResult(
    val tracks: List<SpotifyTrack> = emptyList(),
    val albums: List<SpotifyAlbum> = emptyList(),
    val artists: List<SpotifyArtist> = emptyList(),
    val playlists: List<SpotifyPlaylist> = emptyList(),
    val availableCount: Int = 0
)

/**
 * Orchestrating repository that resolves Spotify metadata discovery
 * into authorized playable tracks via TrackMatcher and FirebaseAudioCatalogue.
 */
class TrackMatchingRepository(
    val spotifyService: SpotifyMetadataService = SpotifyMetadataService(),
    val audioCatalogue: FirebaseAudioCatalogueRepository = FirebaseAudioCatalogueRepository()
) {

    /**
     * Searches Spotify metadata and enriches results with external authorized audio availability.
     */
    suspend fun searchAndMatch(
        query: String,
        limit: Int = 15,
        offset: Int = 0,
        preferredBitrate: String = "320kbps"
    ): MatchedSearchResult = withContext(Dispatchers.IO) {
        val rawResult = spotifyService.searchAll(query, limit = limit, offset = offset)
        val enrichedTracks = audioCatalogue.enrichSpotifyTracks(rawResult.tracks, preferredBitrate)
        val availableCount = enrichedTracks.count { it.available }

        return@withContext MatchedSearchResult(
            tracks = enrichedTracks,
            albums = rawResult.albums,
            artists = rawResult.artists,
            playlists = rawResult.playlists,
            availableCount = availableCount
        )
    }

    /**
     * Matches a single SpotifyTrack with authorized external audio.
     */
    suspend fun matchSingle(spotifyTrack: SpotifyTrack, preferredBitrate: String = "320kbps"): MatchResult = withContext(Dispatchers.IO) {
        return@withContext audioCatalogue.resolveTrack(spotifyTrack, preferredBitrate)
    }

    /**
     * Resolves all tracks in a Spotify playlist and marks each as AVAILABLE or UNAVAILABLE.
     */
    suspend fun loadAndMatchPlaylist(
        playlistId: String,
        limit: Int = 50,
        preferredBitrate: String = "320kbps"
    ): List<SpotifyTrack> = withContext(Dispatchers.IO) {
        val tracks = spotifyService.getPlaylistTracks(playlistId, limit = limit)
        return@withContext audioCatalogue.enrichSpotifyTracks(tracks, preferredBitrate)
    }

    /**
     * Returns an authorized PlayableTrack for playback in Media3/ExoPlayer, or null if unavailable.
     */
    suspend fun getPlayableTrack(
        spotifyTrack: SpotifyTrack,
        preferredBitrate: String = "320kbps"
    ): PlayableTrack? = withContext(Dispatchers.IO) {
        if (!spotifyTrack.matchedAudioUrl.isNullOrBlank()) {
            return@withContext PlayableTrack(
                id = "sp_${spotifyTrack.spotifyTrackId}",
                spotifyTrackId = spotifyTrack.spotifyTrackId,
                isrc = spotifyTrack.isrc,
                title = spotifyTrack.title,
                artist = spotifyTrack.artistName,
                album = spotifyTrack.albumName,
                artworkUrl = spotifyTrack.artworkUrl,
                audioUrl = spotifyTrack.matchedAudioUrl,
                durationMs = spotifyTrack.durationMs,
                source = spotifyTrack.matchSource.ifBlank { "AuthorizedStreamCDN" },
                isAvailable = true
            )
        }

        val result = audioCatalogue.resolveTrack(spotifyTrack, preferredBitrate)
        return@withContext if (result.matched) result.playableTrack else null
    }
}
