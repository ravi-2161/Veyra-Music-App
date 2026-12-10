package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.model.Artist
import com.example.model.MusicBrainzArtist
import com.example.model.ScreenView
import com.example.ui.components.AddToPlaylistSheet
import com.example.ui.components.BottomNavBar
import com.example.ui.components.CreatePlaylistDialog
import com.example.ui.components.FullScreenPlayer
import com.example.ui.components.LyricsDrawer
import com.example.ui.components.MiniPlayer
import com.example.ui.components.QueueDrawer
import com.example.ui.components.ThemeSelectorModal
import com.example.ui.screens.AlbumScreen
import com.example.ui.screens.ArtistScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DownloadedSongsScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LanguageSelectionScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.LikedSongsScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OfflineScreen
import com.example.ui.screens.PlaylistDetailsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.VeyraSpacing
import com.example.ui.theme.VeyraTheme
import com.example.viewmodel.VeyraViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: VeyraViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val currentTheme by viewModel.currentTheme.collectAsState()

            VeyraTheme(themeConfig = currentTheme) {
                VeyraApp(
                    viewModel = viewModel,
                    onShareText = { text, title ->
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, text)
                            type = "text/plain"
                        }
                        val shareIntent = Intent.createChooser(sendIntent, title)
                        startActivity(shareIntent)
                    }
                )
            }
        }
    }
}

@Composable
fun VeyraApp(
    viewModel: VeyraViewModel,
    onShareText: (String, String) -> Unit
) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val currentTheme by viewModel.currentTheme.collectAsState()
    val audioQuality by viewModel.audioQuality.collectAsState()
    val pauseOnHeadphonesDisconnected by viewModel.pauseOnHeadphonesDisconnected.collectAsState()
    val resumeOnHeadphonesConnected by viewModel.resumeOnHeadphonesConnected.collectAsState()
    val likedSongIds by viewModel.likedSongIds.collectAsState()
    val playlists by viewModel.playlists.collectAsState()
    val songs by viewModel.songs.collectAsState()
    val artists = viewModel.artists

    val context = LocalContext.current
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val permissionLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { /* graceful handling if user declines notification permission */ }

        LaunchedEffect(Unit) {
            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
    val currentSong by viewModel.playbackManager.currentSong.collectAsState()
    val isPlaying by viewModel.playbackManager.isPlaying.collectAsState()
    val currentTimeSec by viewModel.playbackManager.currentTimeSec.collectAsState()
    val durationSec by viewModel.playbackManager.durationSec.collectAsState()
    val isShuffle by viewModel.playbackManager.isShuffle.collectAsState()
    val isRepeat by viewModel.isRepeat.collectAsState()
    val playlistQueue by viewModel.playlistQueue.collectAsState()
    val queueIndex by viewModel.queueIndex.collectAsState()

    val isFullScreenPlayerOpen by viewModel.isFullScreenPlayerOpen.collectAsState()
    val isLyricsDrawerOpen by viewModel.isLyricsDrawerOpen.collectAsState()
    val isQueueDrawerOpen by viewModel.isQueueDrawerOpen.collectAsState()
    val isThemeModalOpen by viewModel.isThemeModalOpen.collectAsState()
    val isCreatePlaylistOpen by viewModel.isCreatePlaylistOpen.collectAsState()
    val isAddToPlaylistOpen by viewModel.isAddToPlaylistOpen.collectAsState()
    val selectedPlaylistId by viewModel.selectedPlaylistId.collectAsState()
    val searchInitialQuery by viewModel.searchInitialQuery.collectAsState()
    val toastMessage by viewModel.toastMessage.collectAsState()
    val selectedArtist by viewModel.selectedArtist.collectAsState()
    val selectedAlbum by viewModel.selectedAlbum.collectAsState()
    val userLanguage by viewModel.userLanguage.collectAsState()
    val homeFeedState by viewModel.homeFeedState.collectAsState()
    val recentSearches by viewModel.recentSearches.collectAsState()
    val spotifyTracks by viewModel.spotifyTracks.collectAsState()
    val spotifyAlbums by viewModel.spotifyAlbums.collectAsState()
    val spotifyArtists by viewModel.spotifyArtists.collectAsState()
    val spotifyPlaylists by viewModel.spotifyPlaylists.collectAsState()
    val isSpotifySearching by viewModel.isSpotifySearching.collectAsState()

    // Back handling for clean navigation across all screens
    BackHandler(
        enabled = isFullScreenPlayerOpen || isLyricsDrawerOpen || isQueueDrawerOpen ||
                (currentScreen != ScreenView.HOME && currentScreen != ScreenView.SPLASH && currentScreen != ScreenView.LOGIN && currentScreen != ScreenView.SIGNUP)
    ) {
        when {
            isLyricsDrawerOpen -> viewModel.setLyricsDrawerOpen(false)
            isQueueDrawerOpen -> viewModel.setQueueDrawerOpen(false)
            isFullScreenPlayerOpen -> viewModel.setFullScreenPlayerOpen(false)
            currentScreen == ScreenView.LANGUAGE_SELECTION -> viewModel.navigateTo(ScreenView.SETTINGS)
            currentScreen == ScreenView.SETTINGS -> viewModel.navigateTo(ScreenView.PROFILE)
            currentScreen == ScreenView.ARTIST || currentScreen == ScreenView.ALBUM -> viewModel.navigateTo(ScreenView.HOME)
            currentScreen == ScreenView.LIKED_SONGS || currentScreen == ScreenView.DOWNLOADED_SONGS || currentScreen == ScreenView.PLAYLIST_DETAILS -> viewModel.navigateTo(ScreenView.LIBRARY)
            currentScreen != ScreenView.HOME -> viewModel.navigateTo(ScreenView.HOME)
        }
    }

    // Mini-player and Bottom Nav are hidden on full-screen player, splash, login, signup
    val isAuthOrSplash = currentScreen == ScreenView.SPLASH || currentScreen == ScreenView.LOGIN || currentScreen == ScreenView.SIGNUP
    val showMiniPlayer = !isFullScreenPlayerOpen && !isAuthOrSplash
    val showBottomNav = !isFullScreenPlayerOpen && !isAuthOrSplash

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomNav || showMiniPlayer) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (showMiniPlayer) {
                        MiniPlayer(
                            song = currentSong,
                            isPlaying = isPlaying,
                            currentTimeSec = currentTimeSec,
                            isLiked = likedSongIds.contains(currentSong.id),
                            onExpand = { viewModel.setFullScreenPlayerOpen(true) },
                            onTogglePlay = { viewModel.playbackManager.togglePlayPause() },
                            onNext = { viewModel.playbackManager.playNext() },
                            onToggleLike = { viewModel.toggleLikedSong(currentSong.id) },
                            modifier = if (!showBottomNav) {
                                Modifier
                                    .fillMaxWidth()
                                    .navigationBarsPadding()
                                    .padding(bottom = 6.dp)
                            } else {
                                Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 6.dp)
                            }
                        )
                    }
                    if (showBottomNav) {
                        BottomNavBar(
                            currentScreen = currentScreen,
                            onTabSelected = { tabScreen ->
                                if (tabScreen == ScreenView.HOME && currentScreen == ScreenView.HOME) {
                                    viewModel.refreshHomeFeed()
                                } else {
                                    viewModel.navigateTo(tabScreen)
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            // Main Screen Viewport
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (isAuthOrSplash) Modifier
                        else Modifier.statusBarsPadding()
                    )
            ) {
                when (currentScreen) {
                    ScreenView.SPLASH -> {
                        SplashScreen(
                            onEnterApp = {
                                viewModel.navigateTo(
                                    if (viewModel.prefs.isAuthenticated) ScreenView.HOME else ScreenView.LOGIN
                                )
                            }
                        )
                    }

                    ScreenView.LOGIN -> {
                        AuthScreen(
                            authManager = viewModel.authManager,
                            initialIsSignUp = false,
                            onAuthSuccess = { name, email ->
                                viewModel.handleAuthSuccess(name, email)
                            },
                            onShowToast = { viewModel.showToast(it) }
                        )
                    }

                    ScreenView.SIGNUP -> {
                        AuthScreen(
                            authManager = viewModel.authManager,
                            initialIsSignUp = true,
                            onAuthSuccess = { name, email ->
                                viewModel.handleAuthSuccess(name, email)
                            },
                            onShowToast = { viewModel.showToast(it) }
                        )
                    }

                    ScreenView.HOME -> {
                        HomeScreen(
                            userName = viewModel.prefs.userName,
                            homeFeedState = homeFeedState,
                            likedSongIds = likedSongIds,
                            onToggleLike = { viewModel.toggleLikedSong(it) },
                            onPlaySong = { viewModel.playSong(it) },
                            onRefreshHome = { viewModel.refreshHomeFeed() },
                            onNavigateToSearch = { query ->
                                viewModel.navigateToSearch(query)
                            },
                            onNavigateToNotifications = { viewModel.navigateTo(ScreenView.NOTIFICATIONS) },
                            onNavigateToProfile = { viewModel.navigateTo(ScreenView.PROFILE) },
                            onSelectArtist = { viewModel.openArtist(it) },
                            onShowToast = { viewModel.showToast(it) }
                        )
                    }

                    ScreenView.EXPLORE -> {
                        ExploreScreen(
                            artists = artists,
                            playlists = playlists,
                            onNavigateToSearch = { viewModel.navigateToSearch(it) },
                            onOpenPlaylist = { viewModel.openPlaylist(it) },
                            onSelectArtist = { artistName ->
                                val found = artists.find { it.name.equals(artistName, ignoreCase = true) || it.full.contains(artistName, ignoreCase = true) }
                                if (found != null) viewModel.openArtist(found)
                                else viewModel.navigateToSearch(artistName)
                            },
                            onPlayFeatured = {
                                if (songs.isNotEmpty()) viewModel.playSong(songs[0])
                            },
                            onShowToast = { viewModel.showToast(it) }
                        )
                    }

                    ScreenView.SEARCH -> {
                        SearchScreen(
                            initialQuery = searchInitialQuery,
                            localSongs = songs,
                            localArtists = artists,
                            localPlaylists = playlists,
                            recentSearches = recentSearches,
                            jioSaavnService = viewModel.jioSaavnService,
                            spotifyTracks = spotifyTracks,
                            spotifyAlbums = spotifyAlbums,
                            spotifyArtists = spotifyArtists,
                            spotifyPlaylists = spotifyPlaylists,
                            isSpotifySearching = isSpotifySearching,
                            onSearchSpotify = { q, offset, isLoadMore ->
                                viewModel.searchSpotify(q, offset, isLoadMore)
                            },
                            onPlaySpotifyTrack = { track ->
                                viewModel.playSpotifyTrack(track)
                            },
                            onPlaySpotifyPlaylist = { pl ->
                                viewModel.playSpotifyPlaylist(pl)
                            },
                            onPlaySong = { viewModel.playSong(it) },
                            onOpenPlaylist = { viewModel.openPlaylist(it) },
                            onSelectArtist = { viewModel.openArtist(it) },
                            onSelectMusicBrainzArtist = { mbArtist ->
                                val mappedArtist = artists.find { it.name.equals(mbArtist.name, ignoreCase = true) }
                                    ?: Artist(
                                        id = mbArtist.mbid,
                                        name = mbArtist.name,
                                        full = mbArtist.name,
                                        image = "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?auto=format&fit=crop&w=400&q=80",
                                        followers = "100K",
                                        monthlyListeners = "1M"
                                    )
                                viewModel.selectMusicBrainzArtist(mbArtist)
                                viewModel.openArtist(mappedArtist)
                            },
                            onAddRecentSearch = { viewModel.addRecentSearch(it) },
                            onRemoveRecentSearch = { viewModel.removeRecentSearch(it) },
                            onClearRecentSearches = { viewModel.clearRecentSearches() },
                            onShowToast = { viewModel.showToast(it) }
                        )
                    }

                    ScreenView.LIBRARY -> {
                        LibraryScreen(
                            playlists = playlists,
                            likedSongIds = likedSongIds,
                            songs = songs,
                            artists = artists,
                            onOpenPlaylist = {
                                if (it == "liked-songs") viewModel.navigateTo(ScreenView.LIKED_SONGS)
                                else viewModel.openPlaylist(it)
                            },
                            onOpenCreateModal = { viewModel.setCreatePlaylistOpen(true) },
                            onSelectArtist = { viewModel.navigateToSearch(it) },
                            onPlaySong = { viewModel.playSong(it) },
                            onShowToast = { viewModel.showToast(it) }
                        )
                    }

                    ScreenView.PLAYLIST_DETAILS -> {
                        PlaylistDetailsScreen(
                            playlistId = selectedPlaylistId,
                            playlists = playlists,
                            allSongs = songs,
                            likedSongIds = likedSongIds,
                            currentTrackId = currentSong.id,
                            onBack = { viewModel.navigateTo(ScreenView.LIBRARY) },
                            onPlaySong = { viewModel.playSong(it) },
                            onPlayAll = { viewModel.playPlaylist(it) },
                            onShuffleAll = { viewModel.playbackManager.shufflePlaylist(it) },
                            onToggleLike = { viewModel.toggleLikedSong(it) },
                            onShare = {
                                onShareText("Check out this playlist on Veyra Music!", "Share Playlist")
                            },
                            onShowToast = { viewModel.showToast(it) }
                        )
                    }

                    ScreenView.ARTIST -> {
                        val currentArtist = selectedArtist ?: artists[0]
                        val artistSongs = songs.filter { it.artist.contains(currentArtist.name, ignoreCase = true) || it.artist.contains(currentArtist.full, ignoreCase = true) }.ifEmpty { songs }
                        val selectedMbArtist by viewModel.selectedMbArtist.collectAsState()
                        val artistReleaseGroups by viewModel.artistReleaseGroups.collectAsState()
                        val isReleaseGroupsLoading by viewModel.isReleaseGroupsLoading.collectAsState()
                        val hasMoreReleaseGroups by viewModel.hasMoreReleaseGroups.collectAsState()
                        val selectedDiscographyType by viewModel.selectedDiscographyType.collectAsState()
                        val releaseGroupTracks by viewModel.releaseGroupTracks.collectAsState()
                        val loadingTracksGroupMbid by viewModel.loadingTracksGroupMbid.collectAsState()
                        val musicBrainzSearchResults by viewModel.musicBrainzArtistSearchResults.collectAsState()
                        val isMusicBrainzSearching by viewModel.isMusicBrainzSearching.collectAsState()

                        ArtistScreen(
                            artist = currentArtist,
                            popularSongs = artistSongs,
                            selectedMbArtist = selectedMbArtist,
                            releaseGroups = artistReleaseGroups,
                            isReleaseGroupsLoading = isReleaseGroupsLoading,
                            hasMoreReleaseGroups = hasMoreReleaseGroups,
                            selectedDiscographyType = selectedDiscographyType,
                            releaseGroupTracks = releaseGroupTracks,
                            loadingTracksGroupMbid = loadingTracksGroupMbid,
                            musicBrainzSearchResults = musicBrainzSearchResults,
                            isMusicBrainzSearching = isMusicBrainzSearching,
                            onSearchMusicBrainz = { viewModel.searchMusicBrainzArtists(it) },
                            onSelectMusicBrainzArtist = { viewModel.selectMusicBrainzArtist(it) },
                            onFilterDiscographyType = { viewModel.setDiscographyFilterType(it) },
                            onLoadMoreReleaseGroups = {
                                selectedMbArtist?.mbid?.let { mbid ->
                                    viewModel.loadArtistDiscography(mbid, selectedDiscographyType, isLoadMore = true)
                                }
                            },
                            onLoadReleaseGroupTracks = { viewModel.loadReleaseGroupTracks(it) },
                            onPlayTrack = { viewModel.playMusicBrainzTrack(it) },
                            onBack = { viewModel.navigateTo(ScreenView.HOME) },
                            onPlaySong = { viewModel.playSong(it) },
                            onShowToast = { viewModel.showToast(it) }
                        )
                    }

                    ScreenView.ALBUM -> {
                        val albumData = selectedAlbum ?: Triple("Rockstar", "Anirudh Ravichander", "https://images.unsplash.com/photo-1514525253161-7a46d19cd819?auto=format&fit=crop&w=400&q=80")
                        val albumSongs = songs.take(8)
                        AlbumScreen(
                            albumTitle = albumData.first,
                            artistName = albumData.second,
                            coverUrl = albumData.third,
                            songs = albumSongs,
                            onBack = { viewModel.navigateTo(ScreenView.HOME) },
                            onPlayAll = { viewModel.playPlaylist(albumSongs) },
                            onPlaySong = { viewModel.playSong(it) },
                            onShowToast = { viewModel.showToast(it) }
                        )
                    }

                    ScreenView.PROFILE -> {
                        ProfileScreen(
                            userName = viewModel.prefs.userName,
                            userEmail = viewModel.prefs.userEmail,
                            likedCount = likedSongIds.size,
                            playlistsCount = playlists.size,
                            activeTheme = currentTheme,
                            onOpenThemeModal = { viewModel.setThemeModalOpen(true) },
                            onNavigateToSettings = { viewModel.navigateTo(ScreenView.SETTINGS) },
                            onNavigateToLanguage = { viewModel.navigateTo(ScreenView.LANGUAGE_SELECTION) },
                            onNavigateToNotifications = { viewModel.navigateTo(ScreenView.NOTIFICATIONS) },
                            onSignOut = { viewModel.signOut() },
                            onShowToast = { viewModel.showToast(it) }
                        )
                    }

                    ScreenView.SETTINGS -> {
                        SettingsScreen(
                            activeTheme = currentTheme,
                            audioQuality = audioQuality,
                            pauseOnHeadphonesDisconnected = pauseOnHeadphonesDisconnected,
                            resumeOnHeadphonesConnected = resumeOnHeadphonesConnected,
                            onTogglePauseOnDisconnect = { viewModel.setPauseOnHeadphonesDisconnected(it) },
                            onToggleResumeOnConnect = { viewModel.setResumeOnHeadphonesConnected(it) },
                            onSetAudioQuality = { viewModel.setAudioQuality(it) },
                            onBack = { viewModel.navigateTo(ScreenView.PROFILE) },
                            onOpenThemeModal = { viewModel.setThemeModalOpen(true) },
                            onShowToast = { viewModel.showToast(it) }
                        )
                    }

                    ScreenView.LANGUAGE_SELECTION -> {
                        LanguageSelectionScreen(
                            currentLanguage = userLanguage,
                            onBack = { viewModel.navigateTo(ScreenView.SETTINGS) },
                            onSaveLanguage = { viewModel.setUserLanguage(it) },
                            onShowToast = { viewModel.showToast(it) }
                        )
                    }

                    ScreenView.LIKED_SONGS -> {
                        val likedSongsList = songs.filter { likedSongIds.contains(it.id) }
                        LikedSongsScreen(
                            likedSongs = likedSongsList,
                            onBack = { viewModel.navigateTo(ScreenView.LIBRARY) },
                            onShufflePlay = { viewModel.playbackManager.shufflePlaylist(likedSongsList) },
                            onPlaySong = { viewModel.playSong(it) },
                            onShowToast = { viewModel.showToast(it) }
                        )
                    }

                    ScreenView.DOWNLOADED_SONGS -> {
                        val downloadedList = songs.filter { likedSongIds.contains(it.id) }
                        DownloadedSongsScreen(
                            downloadedSongs = downloadedList,
                            onBack = { viewModel.navigateTo(ScreenView.LIBRARY) },
                            onShufflePlay = { viewModel.playbackManager.shufflePlaylist(downloadedList) },
                            onPlaySong = { viewModel.playSong(it) },
                            onShowToast = { viewModel.showToast(it) }
                        )
                    }

                    ScreenView.NOTIFICATIONS -> {
                        NotificationsScreen(
                            onBack = { viewModel.navigateTo(ScreenView.HOME) },
                            onShowToast = { viewModel.showToast(it) }
                        )
                    }

                    ScreenView.OFFLINE_SCREEN -> {
                        OfflineScreen(
                            onRetry = { viewModel.navigateTo(ScreenView.HOME) },
                            onBack = { viewModel.navigateTo(ScreenView.HOME) },
                            onShowToast = { viewModel.showToast(it) }
                        )
                    }
                }
            }

            // Full Screen Player Modal
            FullScreenPlayer(
                isOpen = isFullScreenPlayerOpen,
                song = currentSong,
                isPlaying = isPlaying,
                currentTimeSec = currentTimeSec,
                isLiked = likedSongIds.contains(currentSong.id),
                isShuffle = isShuffle,
                isRepeat = isRepeat,
                onCollapse = { viewModel.setFullScreenPlayerOpen(false) },
                onTogglePlay = { viewModel.playbackManager.togglePlayPause() },
                onNext = { viewModel.playbackManager.playNext() },
                onPrev = { viewModel.playbackManager.playPrevious() },
                onToggleLike = { viewModel.toggleLikedSong(currentSong.id) },
                onToggleShuffle = { viewModel.playbackManager.toggleShuffle() },
                onToggleRepeat = { viewModel.playbackManager.toggleRepeat() },
                onSeek = { seconds -> viewModel.playbackManager.seekTo(seconds) },
                onOpenLyrics = { viewModel.setLyricsDrawerOpen(true) },
                onOpenQueue = { viewModel.setQueueDrawerOpen(true) },
                onOpenAddToPlaylist = { viewModel.setAddToPlaylistOpen(true) },
                onStartRadio = { viewModel.startSongRadio(currentSong) },
                onShare = {
                    val link = if (!currentSong.streamUrl.isNullOrBlank()) "\nListen: ${currentSong.streamUrl}" else ""
                    onShareText(
                        "Listening to \"${currentSong.title}\" by ${currentSong.artist} on Veyra Music!$link",
                        "Share Song"
                    )
                },
                onShowToast = { viewModel.showToast(it) },
                isSubOverlayOpen = isLyricsDrawerOpen || isQueueDrawerOpen || isAddToPlaylistOpen
            )

            // Add To Playlist Sheet
            AddToPlaylistSheet(
                isOpen = isAddToPlaylistOpen,
                song = currentSong,
                playlists = playlists,
                onAddToPlaylist = { plId ->
                    viewModel.addSongToPlaylist(plId, currentSong)
                },
                onCreatePlaylistWithSong = { title, desc ->
                    viewModel.createPlaylistAndAddSong(title, desc, currentSong)
                },
                onClose = { viewModel.setAddToPlaylistOpen(false) }
            )

            // Live Synchronized Karaoke Lyrics Drawer
            LyricsDrawer(
                isOpen = isLyricsDrawerOpen,
                song = currentSong,
                currentTimeSec = currentTimeSec,
                durationSec = durationSec,
                onClose = { viewModel.setLyricsDrawerOpen(false) }
            )

            // Up Next Queue Drawer
            QueueDrawer(
                isOpen = isQueueDrawerOpen,
                queue = playlistQueue.ifEmpty { songs },
                currentIndex = queueIndex,
                onSelectTrack = { index ->
                    val queue = playlistQueue.ifEmpty { songs }
                    viewModel.playbackManager.playPlaylist(queue, index)
                    viewModel.setQueueDrawerOpen(false)
                },
                onClose = { viewModel.setQueueDrawerOpen(false) }
            )

            // 18 Visual Themes Swatch Modal
            ThemeSelectorModal(
                isOpen = isThemeModalOpen,
                currentThemeId = currentTheme.id,
                onSelectTheme = { theme ->
                    viewModel.selectTheme(theme)
                    viewModel.setThemeModalOpen(false)
                },
                onClose = { viewModel.setThemeModalOpen(false) }
            )

            // Create Playlist Dialog
            CreatePlaylistDialog(
                isOpen = isCreatePlaylistOpen,
                onCreate = { title, desc ->
                    viewModel.createPlaylist(title, desc)
                    viewModel.setCreatePlaylistOpen(false)
                },
                onClose = { viewModel.setCreatePlaylistOpen(false) }
            )

            // Ambient Toast Notifications
            toastMessage?.let { msg ->
                Toast.makeText(androidx.compose.ui.platform.LocalContext.current, msg, Toast.LENGTH_SHORT).show()
            }
        }
    }
}
