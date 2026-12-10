package com.example.model

data class Song(
    val id: String,
    val title: String,
    val artist: String,
    val album: String = "",
    val duration: String,
    val durationSec: Int,
    val language: String = "Tamil",
    val genre: String = "trending",
    val artworkUrl: String,
    val streamUrl: String? = null,
    val lyrics: List<String> = emptyList(),
    val year: String = "",
    val addedTimestamp: Long = 0L,
    val playCount: Long = 0L
)

data class Artist(
    val id: String,
    val name: String,
    val full: String,
    val image: String,
    val followers: String,
    val monthlyListeners: String = "20M"
)

data class Playlist(
    val id: String,
    val title: String,
    val description: String = "",
    val coverUrl: String,
    val songIds: List<String>,
    val creator: String = "Veyra Editorial",
    val isCustom: Boolean = false
)

data class ThemeConfig(
    val id: String,
    val name: String,
    val primary: Long,     // Color hex ARGB
    val secondary: Long,
    val background: Long,
    val surface: Long,
    val card: Long,
    val isLight: Boolean = false
)

enum class AudioQuality(val label: String, val bitrate: String) {
    HI_FI("Lossless (320kbps)", "320kbps"),
    HIGH("High Quality (160kbps)", "160kbps"),
    NORMAL("Standard (96kbps)", "96kbps"),
    DATA_SAVER("Data Saver (48kbps)", "48kbps");

    companion object {
        fun fromBitrate(bitrate: String): AudioQuality {
            return entries.find { it.bitrate == bitrate } ?: HI_FI
        }
    }
}

enum class ScreenView {
    SPLASH,
    LOGIN,
    SIGNUP,
    HOME,
    EXPLORE,
    SEARCH,
    LIBRARY,
    PLAYLIST_DETAILS,
    ARTIST,
    ALBUM,
    PROFILE,
    SETTINGS,
    LANGUAGE_SELECTION,
    LIKED_SONGS,
    DOWNLOADED_SONGS,
    NOTIFICATIONS,
    OFFLINE_SCREEN
}

data class HomeFeedState(
    val popularSongs: List<Song> = emptyList(),
    val latestSongs: List<Song> = emptyList(),
    val trendingSongs: List<Song> = emptyList(),
    val tamilHits: List<Song> = emptyList(),
    val loveSongs: List<Song> = emptyList(),
    val feelGoodSongs: List<Song> = emptyList(),
    val featuredArtists: List<Artist> = emptyList(),
    val isRefreshing: Boolean = false,
    val refreshCount: Int = 0,
    val lastRefreshedEpoch: Long = System.currentTimeMillis()
)

