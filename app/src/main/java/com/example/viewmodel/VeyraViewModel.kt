package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CatalogData
import com.example.data.UserPreferencesRepository
import com.example.data.MusicBrainzCacheRepository
import com.example.model.Artist
import com.example.model.AudioQuality
import com.example.model.HomeFeedState
import com.example.model.MusicBrainzArtist
import com.example.model.MusicBrainzReleaseGroup
import com.example.model.MusicBrainzTrack
import com.example.model.Playlist
import com.example.model.ScreenView
import com.example.model.Song
import com.example.model.ThemeConfig
import com.example.model.ThemePalettes
import com.example.service.api.JioSaavnService
import com.example.service.audio.AudioPlaybackManager
import android.util.Log
import com.example.data.FirebaseAudioCatalogueRepository
import com.example.model.SpotifyAlbum
import com.example.model.SpotifyArtist
import com.example.model.SpotifyPlaylist
import com.example.model.SpotifyTrack
import com.example.model.toSong
import com.example.service.matching.TrackMatchingRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class VeyraViewModel(application: Application) : AndroidViewModel(application) {
    val prefs = UserPreferencesRepository(application)
    val playbackManager = AudioPlaybackManager(application)
    val jioSaavnService = JioSaavnService()
    val authManager = com.example.service.auth.FirebaseAuthManager(application)
    val firestoreSync = com.example.data.FirestoreSyncRepository()
    val musicBrainzRepo = MusicBrainzCacheRepository()
    val audioCatalogueRepo = FirebaseAudioCatalogueRepository(jioSaavnService = jioSaavnService)
    val trackMatchingRepository = TrackMatchingRepository(audioCatalogue = audioCatalogueRepo)

    private val _currentScreen = MutableStateFlow(ScreenView.SPLASH)
    val currentScreen: StateFlow<ScreenView> = _currentScreen.asStateFlow()

    private val _currentTheme = MutableStateFlow(ThemePalettes.getThemeById(prefs.currentThemeId))
    val currentTheme: StateFlow<ThemeConfig> = _currentTheme.asStateFlow()

    private val _audioQuality = MutableStateFlow(prefs.audioQuality)
    val audioQuality: StateFlow<AudioQuality> = _audioQuality.asStateFlow()

    private val _pauseOnHeadphonesDisconnected = MutableStateFlow(prefs.pauseOnHeadphonesDisconnected)
    val pauseOnHeadphonesDisconnected: StateFlow<Boolean> = _pauseOnHeadphonesDisconnected.asStateFlow()

    private val _resumeOnHeadphonesConnected = MutableStateFlow(prefs.resumeOnHeadphonesConnected)
    val resumeOnHeadphonesConnected: StateFlow<Boolean> = _resumeOnHeadphonesConnected.asStateFlow()

    private val _likedSongIds = MutableStateFlow(prefs.getLikedSongIds())
    val likedSongIds: StateFlow<List<String>> = _likedSongIds.asStateFlow()

    private val _playlists = MutableStateFlow(prefs.getCustomPlaylists())
    val playlists: StateFlow<List<Playlist>> = _playlists.asStateFlow()

    private val _recentSearches = MutableStateFlow(prefs.getRecentSearches())
    val recentSearches: StateFlow<List<String>> = _recentSearches.asStateFlow()

    private val _songs = MutableStateFlow(CatalogData.SONGS)
    val songs: StateFlow<List<Song>> = _songs.asStateFlow()

    val artists: List<Artist> = CatalogData.ARTISTS

    private val _homeFeedState = MutableStateFlow(generateHomeFeed(CatalogData.SONGS, 0))
    val homeFeedState: StateFlow<HomeFeedState> = _homeFeedState.asStateFlow()

    private val _isFullScreenPlayerOpen = MutableStateFlow(false)
    val isFullScreenPlayerOpen: StateFlow<Boolean> = _isFullScreenPlayerOpen.asStateFlow()

    private val _isLyricsDrawerOpen = MutableStateFlow(false)
    val isLyricsDrawerOpen: StateFlow<Boolean> = _isLyricsDrawerOpen.asStateFlow()

    private val _isQueueDrawerOpen = MutableStateFlow(false)
    val isQueueDrawerOpen: StateFlow<Boolean> = _isQueueDrawerOpen.asStateFlow()

    private val _isThemeModalOpen = MutableStateFlow(false)
    val isThemeModalOpen: StateFlow<Boolean> = _isThemeModalOpen.asStateFlow()

    private val _isCreatePlaylistOpen = MutableStateFlow(false)
    val isCreatePlaylistOpen: StateFlow<Boolean> = _isCreatePlaylistOpen.asStateFlow()

    private val _isAddToPlaylistOpen = MutableStateFlow(false)
    val isAddToPlaylistOpen: StateFlow<Boolean> = _isAddToPlaylistOpen.asStateFlow()

    private val _selectedPlaylistId = MutableStateFlow<String?>(null)
    val selectedPlaylistId: StateFlow<String?> = _selectedPlaylistId.asStateFlow()

    private val _searchInitialQuery = MutableStateFlow<String?>(null)
    val searchInitialQuery: StateFlow<String?> = _searchInitialQuery.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()
    private var toastJob: Job? = null

    private val _selectedArtist = MutableStateFlow<Artist?>(null)
    val selectedArtist: StateFlow<Artist?> = _selectedArtist.asStateFlow()

    private val _selectedAlbum = MutableStateFlow<Triple<String, String, String>?>(null)
    val selectedAlbum: StateFlow<Triple<String, String, String>?> = _selectedAlbum.asStateFlow()

    private val _userLanguage = MutableStateFlow("Tamil")
    val userLanguage: StateFlow<String> = _userLanguage.asStateFlow()

    private val _spotifyTracks = MutableStateFlow<List<SpotifyTrack>>(emptyList())
    val spotifyTracks: StateFlow<List<SpotifyTrack>> = _spotifyTracks.asStateFlow()

    private val _spotifyAlbums = MutableStateFlow<List<SpotifyAlbum>>(emptyList())
    val spotifyAlbums: StateFlow<List<SpotifyAlbum>> = _spotifyAlbums.asStateFlow()

    private val _spotifyArtists = MutableStateFlow<List<SpotifyArtist>>(emptyList())
    val spotifyArtists: StateFlow<List<SpotifyArtist>> = _spotifyArtists.asStateFlow()

    private val _spotifyPlaylists = MutableStateFlow<List<SpotifyPlaylist>>(emptyList())
    val spotifyPlaylists: StateFlow<List<SpotifyPlaylist>> = _spotifyPlaylists.asStateFlow()

    private val _isSpotifySearching = MutableStateFlow<Boolean>(false)
    val isSpotifySearching: StateFlow<Boolean> = _isSpotifySearching.asStateFlow()

    val isRepeat: StateFlow<Boolean> = playbackManager.isRepeat
    val playlistQueue: StateFlow<List<Song>> = playbackManager.queue
    val queueIndex: StateFlow<Int> = playbackManager.currentTrackIndex

    fun playNext() = playbackManager.skipNext()
    fun playPrevious() = playbackManager.skipPrev()
    fun toggleRepeat() = playbackManager.toggleRepeat()

    fun openArtist(artist: Artist) {
        _selectedArtist.value = artist
        _currentScreen.value = ScreenView.ARTIST
        _artistReleaseGroups.value = emptyList()
        _releaseGroupTracks.value = emptyMap()

        val savedMbid = prefs.getArtistMbid(artist.name) ?: prefs.getArtistMbid(artist.full)
        if (!savedMbid.isNullOrBlank()) {
            viewModelScope.launch {
                val res = musicBrainzRepo.getArtist(savedMbid)
                if (res.isSuccess) {
                    val mbArtist = res.getOrNull()
                    _selectedMbArtist.value = mbArtist
                    loadArtistDiscography(savedMbid, _selectedDiscographyType.value, isLoadMore = false)
                } else {
                    searchMusicBrainzArtists(artist.name)
                }
            }
        } else {
            _selectedMbArtist.value = null
            searchMusicBrainzArtists(artist.name)
        }
    }

    fun openAlbum(title: String, artist: String, coverUrl: String) {
        _selectedAlbum.value = Triple(title, artist, coverUrl)
        _currentScreen.value = ScreenView.ALBUM
    }

    fun setUserLanguage(lang: String) {
        _userLanguage.value = lang
    }

    init {
        playbackManager.setOnPlaybackErrorListener { message ->
            showToast(message)
        }
        // Enrich initial songs with JioSaavn live streams in background
        viewModelScope.launch {
            try {
                val enriched = _songs.value.map { song ->
                    try {
                        val live = jioSaavnService.searchSongs("${song.title} ${song.artist}", limit = 1, bitrate = _audioQuality.value.bitrate)
                        if (live.isNotEmpty() && live[0].streamUrl != null) {
                            song.copy(
                                streamUrl = live[0].streamUrl,
                                artworkUrl = live[0].artworkUrl.ifBlank { song.artworkUrl }
                            )
                        } else song
                    } catch (_: Exception) {
                        song
                    }
                }
                _songs.value = enriched
                playbackManager.updateCatalog(enriched)
                _homeFeedState.value = generateHomeFeed(enriched, count = _homeFeedState.value.refreshCount)
            } catch (_: Exception) {}
        }
    }

    fun refreshHomeFeed() {
        viewModelScope.launch {
            _homeFeedState.value = _homeFeedState.value.copy(isRefreshing = true)
            delay(350) // Micro-interaction feedback
            val nextCount = _homeFeedState.value.refreshCount + 1
            val updatedFeed = generateHomeFeed(_songs.value, nextCount)
            _homeFeedState.value = updatedFeed
            showToast("Home feed refreshed ✨")
        }
    }

    private fun generateHomeFeed(sourceSongs: List<Song>, count: Int): HomeFeedState {
        // Step 1: Filter verified playable songs with streamUrl
        val available = sourceSongs.filter { !it.streamUrl.isNullOrBlank() }.ifEmpty { sourceSongs }

        // 1. Popular Songs (Ranked strictly by genuine stream play count, 15 items)
        val popularSongs = available
            .sortedByDescending { it.playCount }
            .take(15)
            .ifEmpty { available.take(15) }

        // 2. Latest Songs (Directly after Popular Songs, sorted strictly newest to oldest, 15 items)
        val latestSongs = available
            .sortedWith(compareByDescending<Song> { it.addedTimestamp }.thenByDescending { it.year })
            .take(15)
            .ifEmpty { available.take(15) }

        // 3. Trending Songs (Top Chartbusters, up to 15 items)
        val trendingPool = available.filter { song ->
            song.genre.equals("trending", ignoreCase = true) || song.playCount >= 250000000L
        }.ifEmpty { available }
        val trendingSongs = if (trendingPool.size > 15) {
            val shift = count % (trendingPool.size - 14)
            trendingPool.drop(shift).take(15)
        } else {
            trendingPool.take(15)
        }

        // 4. Tamil Hits (K-Town Blockbusters, up to 15 items)
        val tamilPool = available.filter { song ->
            song.language.equals("Tamil", ignoreCase = true)
        }.ifEmpty { available }
        val tamilHits = if (tamilPool.size > 15) {
            val shift = (count * 2) % (tamilPool.size - 14)
            tamilPool.drop(shift).take(15)
        } else {
            tamilPool.take(15)
        }

        // 5. Love Songs (Soulful Acoustic & Romance, up to 15 items)
        val romanticPool = available.filter { song ->
            song.genre.equals("romantic", ignoreCase = true) ||
            song.title.contains("Love", ignoreCase = true) ||
            song.title.contains("Pizhai", ignoreCase = true) ||
            song.title.contains("Munbe", ignoreCase = true) ||
            song.title.contains("Chaleya", ignoreCase = true) ||
            song.title.contains("Kaathalae", ignoreCase = true) ||
            song.title.contains("Thalli", ignoreCase = true) ||
            song.title.contains("Kannazhaga", ignoreCase = true) ||
            song.title.contains("Kanave", ignoreCase = true) ||
            song.title.contains("Pookkalae", ignoreCase = true) ||
            song.title.contains("Neeyum", ignoreCase = true) ||
            song.title.contains("Orasaadha", ignoreCase = true) ||
            song.title.contains("Uyire", ignoreCase = true) ||
            song.title.contains("Enna Solla", ignoreCase = true) ||
            song.title.contains("Thenmozhi", ignoreCase = true) ||
            song.title.contains("Megham", ignoreCase = true)
        }.ifEmpty { available }
        val loveSongs = if (romanticPool.size > 15) {
            val shift = count % (romanticPool.size - 14)
            romanticPool.drop(shift).take(15)
        } else {
            romanticPool.take(15)
        }

        // 6. Feel Good / Party (High Bass & Energy Beats, up to 15 items)
        val partyPool = available.filter { song ->
            song.genre.equals("party", ignoreCase = true) ||
            song.title.contains("Vaathi", ignoreCase = true) ||
            song.title.contains("Kuthu", ignoreCase = true) ||
            song.title.contains("Rakita", ignoreCase = true) ||
            song.title.contains("Jalabulajangu", ignoreCase = true) ||
            song.title.contains("Badass", ignoreCase = true) ||
            song.title.contains("Hukum", ignoreCase = true) ||
            song.title.contains("Kaavaalaa", ignoreCase = true) ||
            song.title.contains("Rowdy", ignoreCase = true) ||
            song.title.contains("Dippam", ignoreCase = true) ||
            song.title.contains("Jimikki", ignoreCase = true) ||
            song.title.contains("Marana", ignoreCase = true) ||
            song.title.contains("Kutti", ignoreCase = true) ||
            song.title.contains("Enjoy", ignoreCase = true) ||
            song.title.contains("Selfie", ignoreCase = true) ||
            song.title.contains("Mental", ignoreCase = true)
        }.ifEmpty { available }
        val feelGoodSongs = if (partyPool.size > 15) {
            val shift = (count * 3) % (partyPool.size - 14)
            partyPool.drop(shift).take(15)
        } else {
            partyPool.take(15)
        }

        // 7. Featured Artists (shuffled for freshness with verified portraits)
        val rotatedArtists = artists.shuffled()

        return HomeFeedState(
            popularSongs = popularSongs,
            latestSongs = latestSongs,
            trendingSongs = trendingSongs,
            tamilHits = tamilHits,
            loveSongs = loveSongs,
            feelGoodSongs = feelGoodSongs,
            featuredArtists = rotatedArtists,
            isRefreshing = false,
            refreshCount = count,
            lastRefreshedEpoch = System.currentTimeMillis()
        )
    }

    fun showToast(message: String) {
        _toastMessage.value = message
        toastJob?.cancel()
        toastJob = viewModelScope.launch {
            delay(2400)
            _toastMessage.value = null
        }
    }

    fun navigateTo(screen: ScreenView) {
        _currentScreen.value = screen
    }

    fun navigateToSearch(initialQuery: String? = null) {
        _searchInitialQuery.value = initialQuery
        _currentScreen.value = ScreenView.SEARCH
    }

    fun openPlaylist(playlistId: String) {
        _selectedPlaylistId.value = playlistId
        _currentScreen.value = ScreenView.PLAYLIST_DETAILS
    }

    fun setFullScreenPlayerOpen(open: Boolean) {
        _isFullScreenPlayerOpen.value = open
        if (!open) {
            _isLyricsDrawerOpen.value = false
            _isQueueDrawerOpen.value = false
            _isAddToPlaylistOpen.value = false
        }
    }

    fun setLyricsDrawerOpen(open: Boolean) {
        _isLyricsDrawerOpen.value = open
        if (open) {
            _isQueueDrawerOpen.value = false
            _isAddToPlaylistOpen.value = false
        }
    }

    fun setQueueDrawerOpen(open: Boolean) {
        _isQueueDrawerOpen.value = open
        if (open) {
            _isLyricsDrawerOpen.value = false
            _isAddToPlaylistOpen.value = false
        }
    }

    fun setAddToPlaylistOpen(open: Boolean) {
        _isAddToPlaylistOpen.value = open
        if (open) {
            _isLyricsDrawerOpen.value = false
            _isQueueDrawerOpen.value = false
        }
    }

    fun setThemeModalOpen(open: Boolean) {
        _isThemeModalOpen.value = open
    }

    fun setCreatePlaylistOpen(open: Boolean) {
        _isCreatePlaylistOpen.value = open
    }

    fun selectTheme(theme: ThemeConfig) {
        _currentTheme.value = theme
        prefs.currentThemeId = theme.id
        showToast("Theme changed to ${theme.name}")
    }

    fun setAudioQuality(quality: AudioQuality) {
        _audioQuality.value = quality
        prefs.audioQuality = quality
    }

    fun setPauseOnHeadphonesDisconnected(enabled: Boolean) {
        _pauseOnHeadphonesDisconnected.value = enabled
        prefs.pauseOnHeadphonesDisconnected = enabled
    }

    fun setResumeOnHeadphonesConnected(enabled: Boolean) {
        _resumeOnHeadphonesConnected.value = enabled
        prefs.resumeOnHeadphonesConnected = enabled
    }

    fun toggleLikedSong(songId: String) {
        val isLiked = prefs.toggleLikedSong(songId)
        _likedSongIds.value = prefs.getLikedSongIds()
        viewModelScope.launch {
            firestoreSync.saveLikedSong(songId, isLiked)
        }
        showToast(if (isLiked) "Added to Liked Songs ❤️" else "Removed from Liked Songs")
    }

    fun createPlaylist(title: String, description: String) {
        val initialSongs = _likedSongIds.value.take(5)
        val newPl = prefs.addCustomPlaylist(title, description, initialSongs)
        _playlists.value = prefs.getCustomPlaylists()
        viewModelScope.launch {
            firestoreSync.savePlaylist(newPl)
        }
        showToast("Created playlist \"$title\"!")
    }

    fun addSongToPlaylist(playlistId: String, song: Song) {
        val success = prefs.addSongToPlaylist(playlistId, song.id)
        _playlists.value = prefs.getCustomPlaylists()
        val pl = _playlists.value.find { it.id == playlistId }
        if (pl != null) {
            viewModelScope.launch {
                firestoreSync.savePlaylist(pl)
            }
        }
        if (success) {
            showToast("Added \"${song.title}\" to ${pl?.title ?: "playlist"}!")
        } else {
            showToast("\"${song.title}\" is already in ${pl?.title ?: "playlist"}")
        }
    }

    fun createPlaylistAndAddSong(title: String, description: String, song: Song) {
        val newPl = prefs.addCustomPlaylist(title, description, listOf(song.id))
        _playlists.value = prefs.getCustomPlaylists()
        viewModelScope.launch {
            firestoreSync.savePlaylist(newPl)
        }
        showToast("Created \"$title\" & added \"${song.title}\"!")
    }

    fun startSongRadio(song: Song) {
        viewModelScope.launch {
            showToast("Starting ${song.artist} Radio 📻...")
            // Local matching songs
            val localSameArtist = _songs.value.filter {
                it.id != song.id && (
                    it.artist.contains(song.artist, ignoreCase = true) ||
                    song.artist.contains(it.artist, ignoreCase = true)
                )
            }
            val otherCatalog = _songs.value.filter { it.id != song.id && !localSameArtist.contains(it) }.shuffled()

            // Search online for live tracks by this artist
            val onlineRadioTracks = try {
                jioSaavnService.searchSongs(
                    query = song.artist,
                    limit = 15,
                    bitrate = _audioQuality.value.bitrate
                ).filter { it.title.isNotBlank() && !it.streamUrl.isNullOrBlank() && it.id != song.id }
            } catch (_: Exception) {
                emptyList()
            }

            // Radio queue: current song first, then artist songs, online discoveries, catalog
            val radioQueue = (listOf(song) + localSameArtist + onlineRadioTracks + otherCatalog)
                .distinctBy { "${it.title.lowercase().trim()}_${it.artist.lowercase().trim()}" }

            if (radioQueue.isNotEmpty()) {
                val newSongs = radioQueue.filter { track -> _songs.value.none { it.id == track.id } }
                if (newSongs.isNotEmpty()) {
                    _songs.value = _songs.value + newSongs
                    playbackManager.updateCatalog(_songs.value)
                }
                playbackManager.playPlaylist(radioQueue, startIndex = 0)
                showToast("Now playing ${song.artist} Radio (${radioQueue.size} tracks) 🎵")
            } else {
                showToast("Unable to start radio: no tracks found")
            }
        }
    }

    fun addRecentSearch(query: String) {
        prefs.addRecentSearch(query)
        _recentSearches.value = prefs.getRecentSearches()
    }

    fun removeRecentSearch(query: String) {
        prefs.removeRecentSearch(query)
        _recentSearches.value = prefs.getRecentSearches()
    }

    fun clearRecentSearches() {
        prefs.clearRecentSearches()
        _recentSearches.value = emptyList()
    }

    fun handleAuthSuccess(name: String, email: String) {
        prefs.userName = name
        prefs.userEmail = email
        prefs.isAuthenticated = true
        _currentScreen.value = ScreenView.HOME
        viewModelScope.launch {
            val remoteLikes = firestoreSync.loadRemoteLikedSongs()
            if (!remoteLikes.isNullOrEmpty()) {
                val merged = (_likedSongIds.value + remoteLikes).distinct()
                _likedSongIds.value = merged
            }
            val remotePlaylists = firestoreSync.loadRemotePlaylists()
            if (!remotePlaylists.isNullOrEmpty()) {
                _playlists.value = remotePlaylists
            }
        }
    }

    fun signOut() {
        authManager.signOut()
        prefs.isAuthenticated = false
        prefs.userName = ""
        prefs.userEmail = ""
        _currentScreen.value = ScreenView.LOGIN
        showToast("Signed out of Veyra")
    }

    fun playSong(song: Song) {
        if (song.streamUrl.isNullOrBlank()) {
            showToast("Connecting to stream for \"${song.title}\"...")
            viewModelScope.launch {
                try {
                    val live = jioSaavnService.searchSongs("${song.title} ${song.artist}", limit = 1, bitrate = _audioQuality.value.bitrate)
                    if (live.isNotEmpty() && !live[0].streamUrl.isNullOrBlank()) {
                        val enrichedSong = song.copy(
                            streamUrl = live[0].streamUrl,
                            artworkUrl = live[0].artworkUrl.ifBlank { song.artworkUrl }
                        )
                        _songs.value = _songs.value.map { if (it.id == song.id) enrichedSong else it }
                        playbackManager.playSong(enrichedSong)
                        return@launch
                    }
                } catch (_: Exception) {}
                playbackManager.playSong(song)
            }
        } else {
            playbackManager.playSong(song)
        }
    }

    fun playPlaylist(songs: List<Song>, startIndex: Int = 0) {
        if (songs.isEmpty()) return
        val target = songs.getOrNull(startIndex) ?: songs[0]
        if (target.streamUrl.isNullOrBlank()) {
            showToast("Connecting to stream for \"${target.title}\"...")
            viewModelScope.launch {
                try {
                    val live = jioSaavnService.searchSongs("${target.title} ${target.artist}", limit = 1, bitrate = _audioQuality.value.bitrate)
                    if (live.isNotEmpty() && !live[0].streamUrl.isNullOrBlank()) {
                        val enrichedTarget = target.copy(
                            streamUrl = live[0].streamUrl,
                            artworkUrl = live[0].artworkUrl.ifBlank { target.artworkUrl }
                        )
                        val updatedList = songs.map { if (it.id == target.id) enrichedTarget else it }
                        _songs.value = _songs.value.map { if (it.id == target.id) enrichedTarget else it }
                        playbackManager.playPlaylist(updatedList, startIndex)
                        return@launch
                    }
                } catch (_: Exception) {}
                playbackManager.playPlaylist(songs, startIndex)
            }
        } else {
            playbackManager.playPlaylist(songs, startIndex)
        }
    }

    // MusicBrainz Artist and Discography State
    private val _musicBrainzArtistSearchResults = MutableStateFlow<List<MusicBrainzArtist>>(emptyList())
    val musicBrainzArtistSearchResults: StateFlow<List<MusicBrainzArtist>> = _musicBrainzArtistSearchResults.asStateFlow()

    private val _isMusicBrainzSearching = MutableStateFlow(false)
    val isMusicBrainzSearching: StateFlow<Boolean> = _isMusicBrainzSearching.asStateFlow()

    private val _selectedMbArtist = MutableStateFlow<MusicBrainzArtist?>(null)
    val selectedMbArtist: StateFlow<MusicBrainzArtist?> = _selectedMbArtist.asStateFlow()

    private val _artistReleaseGroups = MutableStateFlow<List<MusicBrainzReleaseGroup>>(emptyList())
    val artistReleaseGroups: StateFlow<List<MusicBrainzReleaseGroup>> = _artistReleaseGroups.asStateFlow()

    private val _isReleaseGroupsLoading = MutableStateFlow(false)
    val isReleaseGroupsLoading: StateFlow<Boolean> = _isReleaseGroupsLoading.asStateFlow()

    private val _hasMoreReleaseGroups = MutableStateFlow(true)
    val hasMoreReleaseGroups: StateFlow<Boolean> = _hasMoreReleaseGroups.asStateFlow()

    private val _selectedDiscographyType = MutableStateFlow("All")
    val selectedDiscographyType: StateFlow<String> = _selectedDiscographyType.asStateFlow()

    private val _releaseGroupTracks = MutableStateFlow<Map<String, List<MusicBrainzTrack>>>(emptyMap())
    val releaseGroupTracks: StateFlow<Map<String, List<MusicBrainzTrack>>> = _releaseGroupTracks.asStateFlow()

    private val _loadingTracksGroupMbid = MutableStateFlow<String?>(null)
    val loadingTracksGroupMbid: StateFlow<String?> = _loadingTracksGroupMbid.asStateFlow()

    fun searchMusicBrainzArtists(query: String) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) {
            _musicBrainzArtistSearchResults.value = emptyList()
            return
        }
        _isMusicBrainzSearching.value = true
        viewModelScope.launch {
            val res = musicBrainzRepo.searchArtists(trimmed)
            _isMusicBrainzSearching.value = false
            if (res.isSuccess) {
                _musicBrainzArtistSearchResults.value = res.getOrNull() ?: emptyList()
            } else {
                showToast(res.exceptionOrNull()?.message ?: "Artist search failed")
                _musicBrainzArtistSearchResults.value = emptyList()
            }
        }
    }

    fun selectMusicBrainzArtist(artist: MusicBrainzArtist) {
        _selectedMbArtist.value = artist
        prefs.saveArtistMbid(artist.name, artist.mbid)
        viewModelScope.launch {
            musicBrainzRepo.saveArtistToCache(artist)
            loadArtistDiscography(artist.mbid, _selectedDiscographyType.value, isLoadMore = false)
        }
    }

    fun setDiscographyFilterType(type: String) {
        _selectedDiscographyType.value = type
        val currentArtist = _selectedMbArtist.value ?: return
        loadArtistDiscography(currentArtist.mbid, type, isLoadMore = false)
    }

    fun loadArtistDiscography(artistMbid: String, type: String? = "All", isLoadMore: Boolean = false) {
        if (artistMbid.isBlank()) return
        val currentList = if (isLoadMore) _artistReleaseGroups.value else emptyList()
        val offset = currentList.size
        val apiType = if (type == null || type.equals("All", ignoreCase = true)) null else type

        _isReleaseGroupsLoading.value = true
        viewModelScope.launch {
            val res = musicBrainzRepo.getReleaseGroups(
                artistMbid = artistMbid,
                type = apiType,
                limit = 25,
                offset = offset
            )
            _isReleaseGroupsLoading.value = false
            if (res.isSuccess) {
                val newItems = res.getOrNull() ?: emptyList()
                val updated = if (isLoadMore) currentList + newItems else newItems
                _artistReleaseGroups.value = updated
                _hasMoreReleaseGroups.value = newItems.size >= 25
            } else {
                showToast("Could not load discography: ${res.exceptionOrNull()?.message}")
                if (!isLoadMore) _artistReleaseGroups.value = emptyList()
            }
        }
    }

    fun loadReleaseGroupTracks(releaseGroupMbid: String) {
        if (_releaseGroupTracks.value.containsKey(releaseGroupMbid)) return
        _loadingTracksGroupMbid.value = releaseGroupMbid
        viewModelScope.launch {
            val res = musicBrainzRepo.getReleaseGroupTracks(releaseGroupMbid)
            _loadingTracksGroupMbid.value = null
            if (res.isSuccess) {
                val rawTracks = res.getOrNull() ?: emptyList()
                val matched = musicBrainzRepo.matchTracksWithCatalogue(rawTracks, _songs.value)
                val currentMap = _releaseGroupTracks.value.toMutableMap()
                currentMap[releaseGroupMbid] = matched
                _releaseGroupTracks.value = currentMap
            } else {
                showToast("Tracks unavailable: ${res.exceptionOrNull()?.message}")
            }
        }
    }

    fun playMusicBrainzTrack(track: MusicBrainzTrack) {
        if (track.matchedVeyraSong != null) {
            playSong(track.matchedVeyraSong)
            showToast("Playing \"${track.title}\" from Veyra catalog")
            return
        }

        // Search streaming CDN
        showToast("Finding streaming audio for \"${track.title}\"...")
        viewModelScope.launch {
            try {
                val query = "${track.title} ${track.artistCredit}".trim()
                val live = jioSaavnService.searchSongs(query, limit = 1, bitrate = _audioQuality.value.bitrate)
                if (live.isNotEmpty() && !live[0].streamUrl.isNullOrBlank()) {
                    val streamSong = live[0].copy(
                        title = track.title,
                        artist = track.artistCredit.ifBlank { live[0].artist }
                    )
                    playbackManager.playSong(streamSong)
                    showToast("Playing \"${track.title}\"")
                } else {
                    showToast("Audio stream unavailable in current region for \"${track.title}\"")
                }
            } catch (e: Exception) {
                showToast("Cannot stream \"${track.title}\": ${e.message}")
            }
        }
    }

    fun searchSpotify(query: String, offset: Int = 0, isLoadMore: Boolean = false) {
        if (query.isBlank()) {
            _spotifyTracks.value = emptyList()
            _spotifyAlbums.value = emptyList()
            _spotifyArtists.value = emptyList()
            _spotifyPlaylists.value = emptyList()
            return
        }
        viewModelScope.launch {
            _isSpotifySearching.value = true
            try {
                val result = trackMatchingRepository.searchAndMatch(
                    query = query,
                    limit = 15,
                    offset = offset,
                    preferredBitrate = _audioQuality.value.bitrate
                )
                if (isLoadMore) {
                    _spotifyTracks.value = (_spotifyTracks.value + result.tracks).distinctBy { it.spotifyTrackId }
                    _spotifyAlbums.value = (_spotifyAlbums.value + result.albums).distinctBy { it.albumId }
                    _spotifyArtists.value = (_spotifyArtists.value + result.artists).distinctBy { it.artistId }
                    _spotifyPlaylists.value = (_spotifyPlaylists.value + result.playlists).distinctBy { it.playlistId }
                } else {
                    _spotifyTracks.value = result.tracks
                    _spotifyAlbums.value = result.albums
                    _spotifyArtists.value = result.artists
                    _spotifyPlaylists.value = result.playlists
                }
            } catch (e: Exception) {
                Log.w("VeyraViewModel", "Spotify search error: ${e.message}")
            } finally {
                _isSpotifySearching.value = false
            }
        }
    }

    fun playSpotifyTrack(track: SpotifyTrack) {
        if (track.available && !track.matchedAudioUrl.isNullOrBlank()) {
            val song = track.toSong(streamUrl = track.matchedAudioUrl, isAvailable = true)
            playSong(song)
        } else {
            showToast("Searching authorized catalogue for \"${track.title}\"...")
            viewModelScope.launch {
                val playable = trackMatchingRepository.getPlayableTrack(track, _audioQuality.value.bitrate)
                if (playable != null && playable.isAvailable && playable.audioUrl.isNotBlank()) {
                    val song = playable.toSong()
                    _spotifyTracks.value = _spotifyTracks.value.map {
                        if (it.spotifyTrackId == track.spotifyTrackId) it.copy(available = true, matchedAudioUrl = playable.audioUrl) else it
                    }
                    playSong(song)
                } else {
                    showToast("Track unavailable: No authorized audio stream found for \"${track.title}\"")
                }
            }
        }
    }

    fun playSpotifyPlaylist(playlist: SpotifyPlaylist) {
        showToast("Matching tracks for \"${playlist.title}\"...")
        viewModelScope.launch {
            try {
                val matchedTracks = trackMatchingRepository.loadAndMatchPlaylist(
                    playlistId = playlist.playlistId,
                    preferredBitrate = _audioQuality.value.bitrate
                )
                val playableTracks = matchedTracks.filter { it.available && !it.matchedAudioUrl.isNullOrBlank() }
                if (playableTracks.isNotEmpty()) {
                    val songQueue = playableTracks.map { it.toSong(streamUrl = it.matchedAudioUrl, isAvailable = true) }
                    showToast("Playing ${playableTracks.size} available tracks")
                    playPlaylist(songQueue, startIndex = 0)
                } else {
                    showToast("No playable tracks available in this playlist")
                }
            } catch (e: Exception) {
                showToast("Failed to load playlist: ${e.message}")
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        playbackManager.cleanUp()
    }
}
