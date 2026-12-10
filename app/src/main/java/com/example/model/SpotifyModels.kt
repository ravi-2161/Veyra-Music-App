package com.example.model

/**
 * Data model for Spotify metadata (strictly discovery/catalog metadata, NOT audio).
 */
data class SpotifyTrack(
    val spotifyTrackId: String,
    val title: String,
    val artistName: String,
    val artistId: String = "",
    val albumName: String = "",
    val albumId: String = "",
    val artworkUrl: String = "",
    val durationMs: Long = 0L,
    val isrc: String? = null,
    val explicit: Boolean = false,
    val available: Boolean = false,
    val matchedAudioUrl: String? = null,
    val matchConfidence: Float = 0f,
    val matchSource: String = ""
)

data class SpotifyAlbum(
    val albumId: String,
    val title: String,
    val artistName: String,
    val artworkUrl: String = "",
    val releaseDate: String = "",
    val totalTracks: Int = 0
)

data class SpotifyArtist(
    val artistId: String,
    val name: String,
    val artworkUrl: String = "",
    val genres: List<String> = emptyList(),
    val followers: Long = 0L
)

data class SpotifyPlaylist(
    val playlistId: String,
    val title: String,
    val description: String = "",
    val artworkUrl: String = "",
    val ownerName: String = "",
    val trackCount: Int = 0
)

/**
 * External authorized audio track from Firebase or legal streaming CDN.
 */
data class ExternalAudioTrack(
    val audioId: String,
    val spotifyTrackId: String? = null,
    val isrc: String? = null,
    val title: String,
    val artist: String,
    val album: String = "",
    val audioUrl: String,
    val durationMs: Long = 0L,
    val artworkUrl: String = "",
    val source: String = "External",
    val isAvailable: Boolean = true
)

/**
 * Clean PlayableTrack model representing an authorized, streamable media item for Media3/ExoPlayer.
 */
data class PlayableTrack(
    val id: String,
    val spotifyTrackId: String? = null,
    val isrc: String? = null,
    val title: String,
    val artist: String,
    val album: String = "",
    val artworkUrl: String = "",
    val audioUrl: String,
    val durationMs: Long = 0L,
    val source: String = "External",
    val isAvailable: Boolean = true
)

/**
 * Detailed matching result produced by TrackMatcher.
 */
data class MatchResult(
    val matched: Boolean,
    val confidence: Float,
    val source: String,
    val reason: String,
    val playableTrack: PlayableTrack? = null
)

// Extension converters between PlayableTrack and existing app Song
fun PlayableTrack.toSong(): Song {
    val sec = if (durationMs > 0) (durationMs / 1000).toInt() else 210
    val m = sec / 60
    val s = sec % 60
    val durStr = "%d:%02d".format(m, s)

    return Song(
        id = id,
        title = title,
        artist = artist,
        album = album,
        duration = durStr,
        durationSec = sec,
        artworkUrl = artworkUrl,
        streamUrl = audioUrl
    )
}

fun Song.toPlayableTrack(): PlayableTrack {
    return PlayableTrack(
        id = id,
        title = title,
        artist = artist,
        album = album,
        artworkUrl = artworkUrl,
        audioUrl = streamUrl ?: "",
        durationMs = durationSec * 1000L,
        source = "VeyraCatalog",
        isAvailable = !streamUrl.isNullOrBlank()
    )
}

fun SpotifyTrack.toSong(streamUrl: String? = null, isAvailable: Boolean = false): Song {
    val sec = if (durationMs > 0) (durationMs / 1000).toInt() else 210
    val m = sec / 60
    val s = sec % 60
    val durStr = "%d:%02d".format(m, s)

    return Song(
        id = "sp_$spotifyTrackId",
        title = title,
        artist = artistName,
        album = albumName,
        duration = durStr,
        durationSec = sec,
        artworkUrl = artworkUrl,
        streamUrl = streamUrl ?: matchedAudioUrl
    )
}
