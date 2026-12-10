package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.Artist
import com.example.model.Playlist
import com.example.model.Song
import com.example.service.api.JioSaavnService
import com.example.service.search.SearchEngine
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.VeyraBackground
import com.example.ui.theme.VeyraBorderGlass
import com.example.ui.theme.VeyraOnPrimaryContainer
import com.example.ui.theme.VeyraOnSurface
import com.example.ui.theme.VeyraOnSurfaceVariant
import com.example.ui.theme.VeyraPrimary
import com.example.ui.theme.VeyraPrimaryContainer
import com.example.ui.theme.VeyraSpacing
import com.example.ui.theme.VeyraSurfaceContainer
import com.example.ui.theme.VeyraSurfaceContainerHigh
import com.example.ui.theme.VeyraSurfaceContainerLow
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import com.example.data.MusicBrainzCacheRepository
import com.example.model.MusicBrainzArtist
import com.example.model.SpotifyAlbum
import com.example.model.SpotifyArtist
import com.example.model.SpotifyPlaylist
import com.example.model.SpotifyTrack
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    initialQuery: String?,
    localSongs: List<Song>,
    localArtists: List<Artist>,
    localPlaylists: List<Playlist>,
    recentSearches: List<String> = emptyList(),
    jioSaavnService: JioSaavnService,
    spotifyTracks: List<SpotifyTrack> = emptyList(),
    spotifyAlbums: List<SpotifyAlbum> = emptyList(),
    spotifyArtists: List<SpotifyArtist> = emptyList(),
    spotifyPlaylists: List<SpotifyPlaylist> = emptyList(),
    isSpotifySearching: Boolean = false,
    onSearchSpotify: (query: String, offset: Int, isLoadMore: Boolean) -> Unit = { _, _, _ -> },
    onPlaySpotifyTrack: (SpotifyTrack) -> Unit = {},
    onPlaySpotifyPlaylist: (SpotifyPlaylist) -> Unit = {},
    onPlaySong: (Song) -> Unit,
    onOpenPlaylist: (String) -> Unit,
    onSelectArtist: (Artist) -> Unit = {},
    onSelectMusicBrainzArtist: (MusicBrainzArtist) -> Unit = {},
    musicBrainzRepo: MusicBrainzCacheRepository = remember { MusicBrainzCacheRepository() },
    onAddRecentSearch: (String) -> Unit = {},
    onRemoveRecentSearch: (String) -> Unit = {},
    onClearRecentSearches: () -> Unit = {},
    onShowToast: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf(initialQuery ?: "") }
    var activeTab by remember { mutableStateOf("All") }
    val tabs = listOf("All", "Spotify", "Songs", "Artists", "MusicBrainz", "Albums", "Playlists")
    val coroutineScope = rememberCoroutineScope()

    var isSearching by remember { mutableStateOf(false) }
    var isLoadingMore by remember { mutableStateOf(false) }
    var currentPage by remember { mutableStateOf(1) }
    var hasMoreApiResults by remember { mutableStateOf(true) }

    var visibleSongsLimit by remember { mutableStateOf(15) }
    var visibleArtistsLimit by remember { mutableStateOf(15) }
    var visibleAlbumsLimit by remember { mutableStateOf(15) }
    var visiblePlaylistsLimit by remember { mutableStateOf(15) }

    var apiSongs by remember { mutableStateOf<List<Song>>(emptyList()) }
    var apiArtists by remember { mutableStateOf<List<Artist>>(emptyList()) }
    var apiPlaylists by remember { mutableStateOf<List<Playlist>>(emptyList()) }
    var mbArtists by remember { mutableStateOf<List<MusicBrainzArtist>>(emptyList()) }
    var isMbSearching by remember { mutableStateOf(false) }

    // Live debounced search: Instant local results + 250ms debounced remote enrichment
    LaunchedEffect(searchQuery) {
        val q = searchQuery.trim()
        currentPage = 1
        hasMoreApiResults = true
        visibleSongsLimit = 15
        visibleArtistsLimit = 15
        visibleAlbumsLimit = 15
        visiblePlaylistsLimit = 15

        if (q.length < 2) {
            apiSongs = emptyList()
            apiArtists = emptyList()
            apiPlaylists = emptyList()
            mbArtists = emptyList()
            isSearching = false
            isMbSearching = false
            onSearchSpotify("", 0, false)
            return@LaunchedEffect
        }

        delay(250) // Debounce network query
        isSearching = true
        isMbSearching = true
        onSearchSpotify(q, 0, false)

        coroutineScope.launch {
            try {
                val mbRes = musicBrainzRepo.searchArtists(q, limit = 20)
                mbArtists = mbRes.getOrNull() ?: emptyList()
            } catch (_: Exception) {
                mbArtists = emptyList()
            } finally {
                isMbSearching = false
            }
        }

        try {
            val results = jioSaavnService.searchGlobal(q, page = 1)
            apiSongs = results.first
            apiArtists = results.second
            apiPlaylists = results.third
        } catch (_: Exception) {
            apiSongs = emptyList()
            apiArtists = emptyList()
            apiPlaylists = emptyList()
        }
        isSearching = false
    }

    // High-performance intelligent ranked song matches with typo-tolerance & multi-token scoring
    val matchedSongs = remember(searchQuery, apiSongs, localSongs) {
        val q = searchQuery.trim()
        if (q.isBlank()) emptyList()
        else {
            val allCandidates = (localSongs + apiSongs).distinctBy {
                "${it.title.lowercase().trim()}-${it.artist.lowercase().trim()}"
            }
            SearchEngine.searchSongs(q, allCandidates)
        }
    }

    // High-performance artist matches
    val matchedArtists = remember(searchQuery, apiArtists, localArtists) {
        val q = searchQuery.trim()
        if (q.isBlank()) emptyList()
        else {
            val allCandidates = (localArtists + apiArtists).distinctBy { it.name.lowercase().trim() }
            SearchEngine.searchArtists(q, allCandidates)
        }
    }

    // High-performance playlist matches
    val matchedPlaylists = remember(searchQuery, apiPlaylists, localPlaylists) {
        val q = searchQuery.trim()
        if (q.isBlank()) emptyList()
        else {
            val allCandidates = (localPlaylists + apiPlaylists).distinctBy { it.title.lowercase().trim() }
            SearchEngine.searchPlaylists(q, allCandidates)
        }
    }

    // Albums derived from matched songs
    val matchedAlbums = remember(matchedSongs) {
        matchedSongs.mapNotNull { song ->
            if (song.album.isNotBlank()) {
                Triple(song.album, song.artist, song.artworkUrl)
            } else null
        }.distinctBy { it.first.lowercase().trim() }
    }

    val trendingTags = listOf(
        "Naan Pizhai", "Anirudh", "A.R. Rahman", "Vaathi Coming",
        "Hukum", "Arabic Kuthu", "Badass Leo", "Sid Sriram", "Chaleya"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VeyraBackground)
            .padding(horizontal = VeyraSpacing.screenHorizontalPadding, vertical = 8.dp)
            .testTag("screen_search")
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Search & Explore",
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                letterSpacing = (-0.02).sp,
                color = VeyraOnSurface
            )

            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(VeyraSurfaceContainerLow)
                    .border(1.dp, VeyraBorderGlass, CircleShape)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Radio,
                    contentDescription = null,
                    tint = VeyraPrimary,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = "Live Stream Engine",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = VeyraPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Search Input Capsule (48dp height)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(CircleShape)
                    .background(VeyraSurfaceContainer.copy(alpha = 0.85f))
                    .border(1.dp, VeyraBorderGlass, CircleShape)
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search",
                        tint = VeyraOnSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = TextStyle(
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = VeyraOnSurface
                        ),
                        cursorBrush = SolidColor(VeyraPrimary),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                if (searchQuery.isNotBlank()) {
                                    onAddRecentSearch(searchQuery)
                                }
                            }
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("search_input_field"),
                        decorationBox = { innerTextField ->
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Search songs, artists, albums...",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        color = VeyraOnSurfaceVariant.copy(alpha = 0.7f),
                                        fontSize = 13.sp
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )

                    if (isSearching) {
                        CircularProgressIndicator(
                            color = VeyraPrimary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                    } else if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Clear",
                                tint = VeyraOnSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            if (searchQuery.isNotEmpty()) {
                Text(
                    text = "Cancel",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = VeyraPrimary,
                    modifier = Modifier
                        .clickable { searchQuery = "" }
                        .padding(horizontal = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Filter Pills
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(tabs) { tab ->
                val isSelected = activeTab == tab
                Box(
                    modifier = Modifier
                        .height(34.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) VeyraPrimaryContainer else VeyraSurfaceContainerLow)
                        .border(
                            1.dp,
                            if (isSelected) VeyraPrimary else VeyraBorderGlass,
                            CircleShape
                        )
                        .clickable { activeTab = tab }
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) VeyraOnPrimaryContainer else VeyraOnSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Search Results or Empty Discovery View
        if (searchQuery.isBlank()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = VeyraSpacing.screenBottomSpacing)
            ) {
                // 1. RECENT SEARCHES (if available)
                if (recentSearches.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "RECENT SEARCHES",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = VeyraOnSurfaceVariant
                        )
                        Text(
                            text = "Clear all",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = VeyraPrimary,
                            modifier = Modifier
                                .clickable { onClearRecentSearches() }
                                .padding(vertical = 4.dp, horizontal = 6.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        recentSearches.forEach { term ->
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(VeyraSurfaceContainerHigh.copy(alpha = 0.85f))
                                    .border(1.dp, VeyraBorderGlass, CircleShape)
                                    .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = term,
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 12.sp,
                                        color = VeyraOnSurface,
                                        modifier = Modifier.clickable { searchQuery = term }
                                    )
                                    IconButton(
                                        onClick = { onRemoveRecentSearch(term) },
                                        modifier = Modifier.size(20.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "Remove $term",
                                            tint = VeyraOnSurfaceVariant,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }

                // 2. TRENDING SEARCHES
                Text(
                    text = "TRENDING SEARCHES",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = VeyraOnSurfaceVariant
                )

                Spacer(modifier = Modifier.height(10.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    trendingTags.forEach { tag ->
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(VeyraSurfaceContainerLow.copy(alpha = 0.8f))
                                .border(1.dp, VeyraBorderGlass, CircleShape)
                                .clickable {
                                    searchQuery = tag
                                    onAddRecentSearch(tag)
                                }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = null,
                                    tint = VeyraPrimary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = tag,
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 12.sp,
                                    color = VeyraOnSurface
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                // 3. BROWSE CATEGORIES
                Text(
                    text = "BROWSE CATEGORIES",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = VeyraOnSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CategoryBanner(
                        title = "Tamil Pop",
                        subtitle = "Fresh Chartbusters",
                        modifier = Modifier.weight(1f)
                    ) {
                        searchQuery = "Tamil Pop"
                        onAddRecentSearch("Tamil Pop")
                    }

                    CategoryBanner(
                        title = "Kuthu & Party",
                        subtitle = "High Bass Beats",
                        modifier = Modifier.weight(1f)
                    ) {
                        searchQuery = "Kuthu"
                        onAddRecentSearch("Kuthu")
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CategoryBanner(
                        title = "Melody & Rain",
                        subtitle = "Soulful Vocals",
                        modifier = Modifier.weight(1f)
                    ) {
                        searchQuery = "Melody"
                        onAddRecentSearch("Melody")
                    }

                    CategoryBanner(
                        title = "Temple Hymns",
                        subtitle = "Traditional Devotional",
                        modifier = Modifier.weight(1f)
                    ) {
                        searchQuery = "Devotional"
                        onAddRecentSearch("Devotional")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = VeyraSpacing.screenBottomSpacing),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top Result Section (Shown in 'All' or 'Songs' tabs when matchedSongs is non-empty)
                if ((activeTab == "All" || activeTab == "Songs") && matchedSongs.isNotEmpty()) {
                    val topSong = matchedSongs.first()
                    item {
                        Column {
                            Text(
                                text = "Top Result",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = VeyraOnSurface
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(VeyraSurfaceContainer.copy(alpha = 0.7f))
                                    .border(1.dp, VeyraBorderGlass, RoundedCornerShape(16.dp))
                                    .clickable {
                                        onPlaySong(topSong)
                                        if (searchQuery.isNotBlank()) onAddRecentSearch(searchQuery)
                                    }
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    AsyncImage(
                                        model = topSong.artworkUrl,
                                        contentDescription = topSong.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(60.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = topSong.title,
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = VeyraOnSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${topSong.artist} • Track",
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 12.sp,
                                            color = VeyraOnSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(VeyraPrimaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = "Play",
                                        tint = VeyraOnPrimaryContainer,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Songs list
                if (activeTab == "All" || activeTab == "Songs") {
                    if (matchedSongs.isNotEmpty()) {
                        item {
                            Text(
                                text = "Songs (${matchedSongs.size})",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = VeyraOnSurface
                            )
                        }

                        val displayedSongs = if (activeTab == "All") {
                            matchedSongs.take(minOf(6, visibleSongsLimit))
                        } else {
                            matchedSongs.take(visibleSongsLimit)
                        }

                        items(displayedSongs, key = { it.id }) { song ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(VeyraSurfaceContainerLow.copy(alpha = 0.5f))
                                    .border(1.dp, VeyraBorderGlass, RoundedCornerShape(12.dp))
                                    .clickable {
                                        onPlaySong(song)
                                        if (searchQuery.isNotBlank()) onAddRecentSearch(searchQuery)
                                    }
                                    .padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    AsyncImage(
                                        model = song.artworkUrl,
                                        contentDescription = song.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = song.title,
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = VeyraOnSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = song.artist,
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 11.sp,
                                            color = VeyraOnSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = song.duration,
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 11.sp,
                                        color = VeyraOnSurfaceVariant
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.MoreVert,
                                        contentDescription = "Options",
                                        tint = VeyraOnSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        // Load More in Songs tab
                        if (activeTab == "Songs") {
                            val canLoadMoreLocal = visibleSongsLimit < matchedSongs.size
                            val canLoadMoreApi = hasMoreApiResults && searchQuery.trim().length >= 2

                            if (canLoadMoreLocal || canLoadMoreApi) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isLoadingMore) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(VeyraSurfaceContainerHigh)
                                                    .border(1.dp, VeyraBorderGlass, CircleShape)
                                                    .padding(horizontal = 20.dp, vertical = 10.dp)
                                            ) {
                                                CircularProgressIndicator(
                                                    color = VeyraPrimary,
                                                    strokeWidth = 2.dp,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = "Loading more songs...",
                                                    fontFamily = PlusJakartaSansFontFamily,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = VeyraOnSurface
                                                )
                                            }
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(VeyraPrimaryContainer)
                                                    .clickable {
                                                        if (canLoadMoreLocal) {
                                                            visibleSongsLimit += 15
                                                        }
                                                        if (canLoadMoreApi) {
                                                            coroutineScope.launch {
                                                                isLoadingMore = true
                                                                val nextPage = currentPage + 1
                                                                try {
                                                                    val more = jioSaavnService.searchSongs(searchQuery.trim(), page = nextPage, limit = 20)
                                                                    if (more.isEmpty()) {
                                                                        hasMoreApiResults = false
                                                                    } else {
                                                                        currentPage = nextPage
                                                                        apiSongs = (apiSongs + more).distinctBy {
                                                                            "${it.title.lowercase().trim()}-${it.artist.lowercase().trim()}"
                                                                        }
                                                                        visibleSongsLimit += more.size
                                                                    }
                                                                } catch (_: Exception) {
                                                                    hasMoreApiResults = false
                                                                }
                                                                isLoadingMore = false
                                                            }
                                                        }
                                                    }
                                                    .padding(horizontal = 24.dp, vertical = 12.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "Load More Songs",
                                                    fontFamily = PlusJakartaSansFontFamily,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = VeyraOnPrimaryContainer
                                                )
                                            }
                                        }
                                    }
                                }
                            } else if (matchedSongs.size > 10) {
                                item {
                                    Text(
                                        text = "✓ All ${matchedSongs.size} songs loaded",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 11.sp,
                                        color = VeyraOnSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 12.dp)
                                    )
                                }
                            }
                        } else if (activeTab == "All" && matchedSongs.size > 6) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "See all ${matchedSongs.size} songs →",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = VeyraPrimary,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .clickable { activeTab = "Songs" }
                                            .padding(horizontal = 14.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Spotify Metadata & Catalogue Matching Section
                if (activeTab == "Spotify" || (activeTab == "All" && (spotifyTracks.isNotEmpty() || isSpotifySearching))) {
                    item {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Spotify Discoveries",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp,
                                        color = VeyraOnSurface
                                    )
                                    val availableCount = spotifyTracks.count { it.available }
                                    if (spotifyTracks.isNotEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(VeyraPrimary.copy(alpha = 0.15f))
                                                .border(1.dp, VeyraPrimary.copy(alpha = 0.35f), CircleShape)
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "$availableCount/${spotifyTracks.size} Available",
                                                fontFamily = PlusJakartaSansFontFamily,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = VeyraPrimary
                                            )
                                        }
                                    }
                                }

                                if (isSpotifySearching) {
                                    CircularProgressIndicator(
                                        color = VeyraPrimary,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Spotify metadata matched with authorized legal streaming catalogue",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 11.sp,
                                color = VeyraOnSurfaceVariant
                            )
                        }
                    }

                    val displayedSpotifyTracks = if (activeTab == "All") spotifyTracks.take(5) else spotifyTracks

                    items(displayedSpotifyTracks, key = { "sp_${it.spotifyTrackId}" }) { track ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(VeyraSurfaceContainer.copy(alpha = 0.65f))
                                .border(
                                    1.dp,
                                    if (track.available) VeyraBorderGlass else Color.White.copy(alpha = 0.05f),
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable {
                                    if (track.available) {
                                        onPlaySpotifyTrack(track)
                                    } else {
                                        onShowToast("Track \"${track.title}\" is unavailable in authorized catalogue")
                                    }
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box {
                                    AsyncImage(
                                        model = track.artworkUrl,
                                        contentDescription = track.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    )
                                    if (!track.available) {
                                        Box(
                                            modifier = Modifier
                                                .size(52.dp)
                                                .background(Color.Black.copy(alpha = 0.5f))
                                                .clip(RoundedCornerShape(10.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Lock,
                                                contentDescription = "Unavailable",
                                                tint = Color.White.copy(alpha = 0.7f),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = track.title,
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = if (track.available) VeyraOnSurface else VeyraOnSurface.copy(alpha = 0.6f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${track.artistName} • ${track.albumName.ifBlank { "Single" }}",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 12.sp,
                                        color = VeyraOnSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (track.available) {
                                            Row(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(999.dp))
                                                    .background(VeyraPrimary.copy(alpha = 0.15f))
                                                    .border(0.5.dp, VeyraPrimary.copy(alpha = 0.4f), RoundedCornerShape(999.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Check,
                                                    contentDescription = null,
                                                    tint = VeyraPrimary,
                                                    modifier = Modifier.size(10.dp)
                                                )
                                                Text(
                                                    text = "AVAILABLE",
                                                    fontFamily = PlusJakartaSansFontFamily,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = VeyraPrimary
                                                )
                                            }
                                        } else {
                                            Row(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(999.dp))
                                                    .background(Color.White.copy(alpha = 0.06f))
                                                    .border(0.5.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(999.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Close,
                                                    contentDescription = null,
                                                    tint = Color.Gray,
                                                    modifier = Modifier.size(10.dp)
                                                )
                                                Text(
                                                    text = "UNAVAILABLE",
                                                    fontFamily = PlusJakartaSansFontFamily,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.Gray
                                                )
                                            }
                                        }

                                        if (track.matchConfidence > 0f) {
                                            Text(
                                                text = "${(track.matchConfidence * 100).toInt()}% • ${track.matchSource}",
                                                fontFamily = PlusJakartaSansFontFamily,
                                                fontSize = 9.sp,
                                                color = VeyraOnSurfaceVariant.copy(alpha = 0.7f)
                                            )
                                        }
                                    }
                                }
                            }

                            // Play button strictly only for AVAILABLE tracks
                            if (track.available) {
                                IconButton(
                                    onClick = { onPlaySpotifyTrack(track) },
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(VeyraPrimary)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = "Play Track",
                                        tint = Color.Black,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (activeTab == "Spotify" && spotifyTracks.isNotEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Button(
                                    onClick = { onSearchSpotify(searchQuery, spotifyTracks.size, true) },
                                    enabled = !isSpotifySearching,
                                    colors = ButtonDefaults.buttonColors(containerColor = VeyraSurfaceContainerHigh),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, VeyraBorderGlass)
                                ) {
                                    if (isSpotifySearching) {
                                        CircularProgressIndicator(
                                            color = VeyraPrimary,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                    }
                                    Text(
                                        text = "Load More Spotify Tracks",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                        color = VeyraOnSurface
                                    )
                                }
                            }
                        }
                    } else if (activeTab == "All" && spotifyTracks.size > 5) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "See all ${spotifyTracks.size} Spotify results →",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VeyraPrimary,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { activeTab = "Spotify" }
                                        .padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Artists Section
                if ((activeTab == "All" || activeTab == "Artists") && matchedArtists.isNotEmpty()) {
                    val displayedArtists = if (activeTab == "All") matchedArtists.take(4) else matchedArtists.take(visibleArtistsLimit)

                    item {
                        Text(
                            text = "Artists (${matchedArtists.size})",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = VeyraOnSurface
                        )
                    }

                    items(displayedArtists) { artist ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(VeyraSurfaceContainerLow.copy(alpha = 0.5f))
                                .border(1.dp, VeyraBorderGlass, RoundedCornerShape(12.dp))
                                .clickable {
                                    onSelectArtist(artist)
                                    onAddRecentSearch(artist.name)
                                }
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AsyncImage(
                                    model = artist.image,
                                    contentDescription = artist.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .border(1.dp, VeyraPrimary, CircleShape)
                                )
                                Column {
                                    Text(
                                        text = artist.name,
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = VeyraOnSurface
                                    )
                                    Text(
                                        text = "Artist • Verified",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 11.sp,
                                        color = VeyraPrimary
                                    )
                                }
                            }

                            Icon(
                                imageVector = Icons.Filled.ChevronRight,
                                contentDescription = null,
                                tint = VeyraOnSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    if (activeTab == "Artists" && visibleArtistsLimit < matchedArtists.size) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Button(
                                    onClick = { visibleArtistsLimit += 15 },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = VeyraSurfaceContainerHigh,
                                        contentColor = VeyraPrimary
                                    ),
                                    shape = CircleShape,
                                    modifier = Modifier.testTag("load_more_artists_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ArrowDropDown,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Load More Artists (${matchedArtists.size - visibleArtistsLimit} more)",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    } else if (activeTab == "All" && matchedArtists.size > 4) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "See all ${matchedArtists.size} artists →",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VeyraPrimary,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { activeTab = "Artists" }
                                        .padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // MusicBrainz Verified Artists Section
                if ((activeTab == "All" || activeTab == "Artists" || activeTab == "MusicBrainz") && (mbArtists.isNotEmpty() || isMbSearching)) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Public,
                                    contentDescription = null,
                                    tint = Color(0xFFF5A623),
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = "MusicBrainz Artists (${mbArtists.size})",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = Color.White
                                )
                            }
                            if (isMbSearching) {
                                CircularProgressIndicator(
                                    color = Color(0xFFF5A623),
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    val displayedMb = if (activeTab == "All") mbArtists.take(4) else mbArtists
                    items(displayedMb) { mbArtist ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(VeyraSurfaceContainerLow.copy(alpha = 0.6f))
                                .border(1.dp, Color(0xFFF5A623).copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                                .clickable {
                                    onSelectMusicBrainzArtist(mbArtist)
                                    onAddRecentSearch(mbArtist.name)
                                }
                                .padding(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = mbArtist.name,
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.5.sp,
                                            color = Color.White
                                        )
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(Color(0xFFF5A623).copy(alpha = 0.2f))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "MBID",
                                                fontFamily = PlusJakartaSansFontFamily,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFF5A623)
                                            )
                                        }
                                    }

                                    if (mbArtist.disambiguation.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = mbArtist.disambiguation,
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = Color(0xFFF5A623)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = listOfNotNull(
                                            mbArtist.artistType.ifBlank { null },
                                            mbArtist.country.ifBlank { null },
                                            mbArtist.lifeSpan.ifBlank { null }
                                        ).joinToString(" • "),
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 11.5.sp,
                                        color = VeyraOnSurfaceVariant
                                    )
                                }

                                Button(
                                    onClick = {
                                        onSelectMusicBrainzArtist(mbArtist)
                                        onAddRecentSearch(mbArtist.name)
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFF5A623),
                                        contentColor = Color(0xFF140E02)
                                    ),
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    Text(
                                        text = "Discography",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // Albums Section
                if ((activeTab == "All" || activeTab == "Albums") && matchedAlbums.isNotEmpty()) {
                    val displayedAlbums = if (activeTab == "All") matchedAlbums.take(4) else matchedAlbums.take(visibleAlbumsLimit)

                    item {
                        Text(
                            text = "Albums (${matchedAlbums.size})",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = VeyraOnSurface
                        )
                    }

                    items(displayedAlbums) { albumTriple ->
                        val (albumName, albumArtist, albumCover) = albumTriple
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(VeyraSurfaceContainerLow.copy(alpha = 0.5f))
                                .border(1.dp, VeyraBorderGlass, RoundedCornerShape(12.dp))
                                .clickable {
                                    searchQuery = albumName
                                    activeTab = "Songs"
                                    onAddRecentSearch(albumName)
                                }
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AsyncImage(
                                    model = albumCover,
                                    contentDescription = albumName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Column {
                                    Text(
                                        text = albumName,
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = VeyraOnSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "$albumArtist • Album",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 11.sp,
                                        color = VeyraOnSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Icon(
                                imageVector = Icons.Filled.ChevronRight,
                                contentDescription = null,
                                tint = VeyraOnSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    if (activeTab == "Albums" && visibleAlbumsLimit < matchedAlbums.size) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Button(
                                    onClick = { visibleAlbumsLimit += 15 },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = VeyraSurfaceContainerHigh,
                                        contentColor = VeyraPrimary
                                    ),
                                    shape = CircleShape,
                                    modifier = Modifier.testTag("load_more_albums_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ArrowDropDown,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Load More Albums (${matchedAlbums.size - visibleAlbumsLimit} more)",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    } else if (activeTab == "All" && matchedAlbums.size > 4) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "See all ${matchedAlbums.size} albums →",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VeyraPrimary,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { activeTab = "Albums" }
                                        .padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Playlists Section
                if ((activeTab == "All" || activeTab == "Playlists") && matchedPlaylists.isNotEmpty()) {
                    val displayedPlaylists = if (activeTab == "All") matchedPlaylists.take(4) else matchedPlaylists.take(visiblePlaylistsLimit)

                    item {
                        Text(
                            text = "Playlists (${matchedPlaylists.size})",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = VeyraOnSurface
                        )
                    }

                    items(displayedPlaylists) { pl ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(VeyraSurfaceContainerLow.copy(alpha = 0.5f))
                                .border(1.dp, VeyraBorderGlass, RoundedCornerShape(12.dp))
                                .clickable {
                                    onOpenPlaylist(pl.id)
                                    if (searchQuery.isNotBlank()) onAddRecentSearch(searchQuery)
                                }
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AsyncImage(
                                    model = pl.coverUrl,
                                    contentDescription = pl.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Column {
                                    Text(
                                        text = pl.title,
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = VeyraOnSurface
                                    )
                                    Text(
                                        text = "Playlist • ${pl.songIds.size} songs",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 11.sp,
                                        color = VeyraOnSurfaceVariant
                                    )
                                }
                            }

                            Icon(
                                imageVector = Icons.Filled.ChevronRight,
                                contentDescription = null,
                                tint = VeyraOnSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    if (activeTab == "Playlists" && visiblePlaylistsLimit < matchedPlaylists.size) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Button(
                                    onClick = { visiblePlaylistsLimit += 15 },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = VeyraSurfaceContainerHigh,
                                        contentColor = VeyraPrimary
                                    ),
                                    shape = CircleShape,
                                    modifier = Modifier.testTag("load_more_playlists_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ArrowDropDown,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Load More Playlists (${matchedPlaylists.size - visiblePlaylistsLimit} more)",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    } else if (activeTab == "All" && matchedPlaylists.size > 4) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "See all ${matchedPlaylists.size} playlists →",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VeyraPrimary,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { activeTab = "Playlists" }
                                        .padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Empty results check
                val hasAnyResults = matchedSongs.isNotEmpty() || matchedArtists.isNotEmpty() ||
                        matchedPlaylists.isNotEmpty() || matchedAlbums.isNotEmpty()

                if (!hasAnyResults && !isSearching) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "No results found for \"$searchQuery\"",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = VeyraOnSurface,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Try checking the spelling, or search for an artist, song title, or album",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 12.sp,
                                color = VeyraOnSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 24.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(VeyraPrimaryContainer)
                                    .clickable { searchQuery = "" }
                                    .padding(horizontal = 18.dp, vertical = 9.dp)
                            ) {
                                Text(
                                    text = "Clear Search",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VeyraOnPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryBanner(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .height(82.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(VeyraSurfaceContainerHigh.copy(alpha = 0.7f))
            .border(1.dp, VeyraBorderGlass, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = title,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = VeyraOnSurface
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = subtitle,
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 11.sp,
            color = VeyraOnSurfaceVariant
        )
    }
}
