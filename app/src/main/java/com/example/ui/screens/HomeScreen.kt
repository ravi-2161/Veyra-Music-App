package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.CatalogData
import com.example.model.Artist
import com.example.model.HomeFeedState
import com.example.model.Song
import com.example.ui.components.GopuramLogo
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.VeyraBackground
import com.example.ui.theme.VeyraBorderGlass
import com.example.ui.theme.VeyraOnPrimaryContainer
import com.example.ui.theme.VeyraOnSurface
import com.example.ui.theme.VeyraOnSurfaceVariant
import com.example.ui.theme.VeyraPrimary
import com.example.ui.theme.VeyraPrimaryContainer
import com.example.ui.theme.VeyraSecondaryContainer
import com.example.ui.theme.VeyraSpacing
import com.example.ui.theme.VeyraSurfaceContainer
import com.example.ui.theme.VeyraSurfaceContainerHigh
import com.example.ui.theme.VeyraSurfaceContainerLow
import java.util.Calendar

@Composable
fun HomeScreen(
    userName: String,
    homeFeedState: HomeFeedState,
    likedSongIds: List<String> = emptyList(),
    onToggleLike: (String) -> Unit = {},
    onPlaySong: (Song) -> Unit,
    onRefreshHome: () -> Unit,
    onNavigateToSearch: (query: String?) -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onSelectArtist: (Artist) -> Unit,
    onShowToast: (String) -> Unit
) {
    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when (hour) {
            in 4..11 -> "Good Morning"
            in 12..16 -> "Good Afternoon"
            in 17..21 -> "Good Evening"
            else -> "Good Night"
        }
    }

    // Dynamic categorized music sections from smartly generated HomeFeedState
    val popularListSongs = homeFeedState.popularSongs
    val latestSongs = homeFeedState.latestSongs
    val trendingSongs = homeFeedState.trendingSongs
    val tamilHits = homeFeedState.tamilHits
    val loveSongs = homeFeedState.loveSongs
    val feelGoodSongs = homeFeedState.feelGoodSongs
    val artists = homeFeedState.featuredArtists

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VeyraBackground)
            .verticalScroll(rememberScrollState())
            .testTag("screen_home")
    ) {
        Spacer(modifier = Modifier.height(4.dp))

        // 1. Top Header: Veyra Logo, Greeting, Search & Profile Actions
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = VeyraSpacing.screenHorizontalPadding, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GopuramLogo(
                    size = 32.dp,
                    primaryColor = VeyraPrimary,
                    secondaryColor = VeyraPrimaryContainer
                )
                Column {
                    Text(
                        text = "VEYRA",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp,
                        letterSpacing = 2.sp,
                        color = VeyraOnSurface
                    )
                    Text(
                        text = "$greeting, ${if (userName.isNotBlank()) userName else "Listener"}",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 11.sp,
                        color = VeyraOnSurfaceVariant
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Refresh Feed button
                val spinRotation by animateFloatAsState(
                    targetValue = if (homeFeedState.isRefreshing) 360f else 0f,
                    animationSpec = tween(durationMillis = 350, easing = LinearEasing),
                    label = "home_refresh_spin"
                )

                IconButton(
                    onClick = onRefreshHome,
                    enabled = !homeFeedState.isRefreshing,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(VeyraSurfaceContainerLow)
                        .border(1.dp, VeyraBorderGlass, CircleShape)
                        .testTag("btn_home_refresh")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Refresh Feed",
                        tint = if (homeFeedState.isRefreshing) VeyraPrimary else VeyraOnSurface,
                        modifier = Modifier
                            .size(19.dp)
                            .rotate(spinRotation)
                    )
                }

                // Search button
                IconButton(
                    onClick = { onNavigateToSearch(null) },
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(VeyraSurfaceContainerLow)
                        .border(1.dp, VeyraBorderGlass, CircleShape)
                        .testTag("btn_home_search")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search",
                        tint = VeyraOnSurface,
                        modifier = Modifier.size(19.dp)
                    )
                }

                // Notifications button
                IconButton(
                    onClick = onNavigateToNotifications,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(VeyraSurfaceContainerLow)
                        .border(1.dp, VeyraBorderGlass, CircleShape)
                        .testTag("btn_home_notifications")
                ) {
                    Icon(
                        imageVector = Icons.Filled.NotificationsActive,
                        contentDescription = "Notifications",
                        tint = VeyraOnSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Profile button
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, VeyraPrimary, CircleShape)
                        .clickable(onClick = onNavigateToProfile)
                        .testTag("btn_home_profile"),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=150&q=80",
                        contentDescription = "Profile",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 1. Section: Popular Songs (Exact same visual template as Latest Songs)
        SongSectionTemplate(
            title = "Popular Songs",
            subtitle = "All Time Favorites & Top Streams",
            songs = popularListSongs,
            actionText = "See All",
            onActionClick = { onNavigateToSearch("Popular") },
            onPlaySong = onPlaySong
        )

        // 2. Section: Latest Songs (Directly after Popular Songs)
        SongSectionTemplate(
            title = "Latest Songs",
            subtitle = "Fresh Releases & New Drops",
            songs = latestSongs,
            actionText = "See All",
            onActionClick = { onNavigateToSearch("Latest") },
            onPlaySong = onPlaySong
        )

        // 3. Section: Trending Songs (Horizontal Cards)
        SongSectionTemplate(
            title = "Trending Songs",
            subtitle = "Top Chartbusters",
            songs = trendingSongs,
            actionText = "See All",
            onActionClick = { onNavigateToSearch("Trending") },
            onPlaySong = onPlaySong
        )

        // 4. Section: Tamil Hits (Horizontal Cards)
        SongSectionTemplate(
            title = "Tamil Hits",
            subtitle = "K-Town Blockbusters",
            songs = tamilHits,
            actionText = "See All",
            onActionClick = { onNavigateToSearch("Tamil Hits") },
            onPlaySong = onPlaySong
        )

        // 5. Section: Love Songs (Horizontal Cards)
        SongSectionTemplate(
            title = "Love Songs",
            subtitle = "Soulful Acoustic & Romance",
            songs = loveSongs,
            actionText = "See All",
            onActionClick = { onNavigateToSearch("Love Songs") },
            onPlaySong = onPlaySong
        )

        // 6. Section: Feel Good / Party (Horizontal Cards)
        SongSectionTemplate(
            title = "Feel Good",
            subtitle = "High Bass & Energy Beats",
            songs = feelGoodSongs,
            actionText = "See All",
            onActionClick = { onNavigateToSearch("Party") },
            onPlaySong = onPlaySong
        )

        // 7. Section: Featured Artists
        if (artists.isNotEmpty()) {
            HomeSectionHeader(
                title = "Featured Artists",
                subtitle = "Iconic Composers & Singers",
                actionText = "See All",
                onActionClick = { onNavigateToSearch("Artists") }
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = VeyraSpacing.screenHorizontalPadding),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(artists, key = { it.name }) { artist ->
                    val artistImg = CatalogData.resolveArtistImage(artist.name, artist.image)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(86.dp)
                            .clickable { onSelectArtist(artist) }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(VeyraPrimary, VeyraSecondaryContainer)
                                    )
                                )
                                .padding(2.dp)
                        ) {
                            AsyncImage(
                                model = artistImg,
                                contentDescription = artist.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = artist.name,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = VeyraOnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Artist",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 10.sp,
                            color = VeyraOnSurfaceVariant
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(26.dp))
        }

        Spacer(modifier = Modifier.height(VeyraSpacing.screenBottomSpacing))
    }
}

/**
 * Reusable SongSectionTemplate used across Home for Popular Songs, Latest Songs,
 * and all categorized song carousels.
 */
@Composable
private fun SongSectionTemplate(
    title: String,
    subtitle: String,
    songs: List<Song>,
    actionText: String? = "See All",
    onActionClick: (() -> Unit)? = null,
    onPlaySong: (Song) -> Unit
) {
    if (songs.isEmpty()) return

    HomeSectionHeader(
        title = title,
        subtitle = subtitle,
        actionText = actionText,
        onActionClick = onActionClick
    )
    Spacer(modifier = Modifier.height(12.dp))
    LazyRow(
        contentPadding = PaddingValues(horizontal = VeyraSpacing.screenHorizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(songs, key = { it.id }) { song ->
            MusicDiscoveryCard(
                song = song,
                onPlaySong = onPlaySong
            )
        }
    }
    Spacer(modifier = Modifier.height(26.dp))
}

/**
 * Clean Section Header with Title, Subtitle, and optional Action button
 */
@Composable
private fun HomeSectionHeader(
    title: String,
    subtitle: String,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = VeyraSpacing.screenHorizontalPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = title,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp,
                letterSpacing = (-0.01).sp,
                color = VeyraOnSurface
            )
            Text(
                text = subtitle,
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 11.sp,
                color = VeyraOnSurfaceVariant
            )
        }

        if (actionText != null && onActionClick != null) {
            Text(
                text = actionText,
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = VeyraPrimary,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }
    }
}

/**
 * Compact, modern browsing music card with aspect-ratio preserved artwork,
 * circular play button overlay, and clean typography.
 */
@Composable
private fun MusicDiscoveryCard(
    song: Song,
    onPlaySong: (Song) -> Unit
) {
    Column(
        modifier = Modifier
            .width(140.dp)
            .clickable { onPlaySong(song) }
            .testTag("card_song_${song.id}")
    ) {
        // Artwork with Play overlay
        Box(
            modifier = Modifier
                .size(140.dp)
                .clip(RoundedCornerShape(16.dp))
                .shadow(elevation = 8.dp, shape = RoundedCornerShape(16.dp), spotColor = Color.Black)
                .background(VeyraSurfaceContainerHigh)
                .border(1.dp, VeyraBorderGlass, RoundedCornerShape(16.dp))
        ) {
            AsyncImage(
                model = song.artworkUrl,
                contentDescription = song.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Subtle dark bottom vignette for high-contrast controls
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.55f)
                            ),
                            startY = 60f
                        )
                    )
            )

            // Play Button Overlay
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(VeyraPrimaryContainer)
                    .shadow(4.dp, CircleShape)
                    .clickable { onPlaySong(song) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "Play",
                    tint = Color(0xFF003913),
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Song Title
        Text(
            text = song.title,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = VeyraOnSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(2.dp))

        // Artist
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

/**
 * Vertical numbered song row with consistent alignment, artwork,
 * favorite heart toggle, and play button.
 */
@Composable
private fun HomeNumberedSongRow(
    index: Int,
    song: Song,
    isLiked: Boolean,
    onPlaySong: (Song) -> Unit,
    onToggleLike: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(VeyraSurfaceContainerLow.copy(alpha = 0.5f))
            .border(1.dp, VeyraBorderGlass, RoundedCornerShape(14.dp))
            .clickable { onPlaySong(song) }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Number index (01, 02, etc.)
            Text(
                text = "%02d".format(index),
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = VeyraPrimary,
                modifier = Modifier.width(22.dp)
            )

            // Artwork
            AsyncImage(
                model = song.artworkUrl,
                contentDescription = song.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, VeyraBorderGlass, RoundedCornerShape(10.dp))
            )

            // Information
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = VeyraOnSurface
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = song.artist,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 11.sp,
                        color = VeyraOnSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "• 320k",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 10.sp,
                        color = VeyraPrimary.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Actions: Favorite + Play
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(
                onClick = { onToggleLike(song.id) },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = if (isLiked) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Like Song",
                    tint = if (isLiked) VeyraPrimary else VeyraOnSurfaceVariant,
                    modifier = Modifier.size(19.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(VeyraPrimaryContainer)
                    .clickable { onPlaySong(song) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "Play",
                    tint = Color(0xFF003913),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
