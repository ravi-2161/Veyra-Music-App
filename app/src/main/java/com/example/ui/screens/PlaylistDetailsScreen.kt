package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.Playlist
import com.example.model.Song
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

@Composable
fun PlaylistDetailsScreen(
    playlistId: String?,
    playlists: List<Playlist>,
    allSongs: List<Song>,
    likedSongIds: List<String>,
    currentTrackId: String,
    onBack: () -> Unit,
    onPlaySong: (Song) -> Unit,
    onPlayAll: (List<Song>) -> Unit,
    onShuffleAll: (List<Song>) -> Unit,
    onToggleLike: (String) -> Unit,
    onShare: () -> Unit,
    onShowToast: (String) -> Unit
) {
    var isPlaylistLiked by remember { mutableStateOf(false) }
    val isLikedCollection = playlistId == "liked-songs"

    val currentPlaylist = remember(playlistId, playlists) {
        if (isLikedCollection) {
            Playlist(
                id = "liked-songs",
                title = "Liked Songs",
                description = "Your favorite tracks in one place • Pinned Collection",
                coverUrl = "https://images.unsplash.com/photo-1518609878373-06d740f60d8b?auto=format&fit=crop&w=600&q=80",
                songIds = likedSongIds,
                creator = "You"
            )
        } else {
            playlists.find { it.id == playlistId } ?: playlists.firstOrNull() ?: Playlist(
                id = playlistId ?: "custom-pl",
                title = "My Playlist",
                description = "Custom Playlist",
                coverUrl = "https://images.unsplash.com/photo-1514525253161-7a46d19cd819?auto=format&fit=crop&w=600&q=80",
                songIds = emptyList(),
                creator = "You",
                isCustom = true
            )
        }
    }

    val displaySongs = remember(currentPlaylist, allSongs, likedSongIds) {
        if (isLikedCollection) {
            allSongs.filter { likedSongIds.contains(it.id) }
        } else {
            allSongs.filter { currentPlaylist.songIds.contains(it.id) }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VeyraBackground)
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .testTag("screen_playlist_details"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Nav Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(VeyraSurfaceContainerLow)
                            .border(1.dp, VeyraBorderGlass, CircleShape)
                            .testTag("btn_back_playlist")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = VeyraOnSurface
                        )
                    }

                    Text(
                        text = "Playlist",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = VeyraOnSurface
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = { onShowToast("Playlist options: Download • Duplicate • Share") },
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(VeyraSurfaceContainerLow)
                            .border(1.dp, VeyraBorderGlass, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MoreVert,
                            contentDescription = "Options",
                            tint = VeyraOnSurface
                        )
                    }
                }
            }
        }

        // Hero Cover Artwork & Details
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .shadow(24.dp, RoundedCornerShape(20.dp), spotColor = VeyraPrimary.copy(alpha = 0.35f))
                        .background(VeyraSurfaceContainerHigh)
                        .border(1.dp, VeyraBorderGlass, RoundedCornerShape(20.dp))
                ) {
                    AsyncImage(
                        model = currentPlaylist.coverUrl,
                        contentDescription = currentPlaylist.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Gradient vignette
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.5f))
                                )
                            )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = currentPlaylist.title,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp,
                    letterSpacing = (-0.02).sp,
                    color = VeyraOnSurface
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (currentPlaylist.isCustom) "Custom Playlist" else "Curated Playlist",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 12.sp,
                        color = VeyraOnSurfaceVariant
                    )
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(VeyraOnSurfaceVariant)
                    )
                    Text(
                        text = "VEYRA",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = VeyraPrimary
                    )
                }

                Text(
                    text = "${displaySongs.size} tracks • 320kbps High Fidelity",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 11.sp,
                    color = VeyraOnSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        // Action Bar (Play All pill + Circle Glass Buttons)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Play All Neon Pill
                Button(
                    onClick = {
                        if (displaySongs.isNotEmpty()) {
                            onPlayAll(displaySongs)
                            onShowToast("Playing ${currentPlaylist.title}")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VeyraPrimaryContainer,
                        contentColor = VeyraOnPrimaryContainer
                    ),
                    shape = CircleShape,
                    modifier = Modifier
                        .height(46.dp)
                        .testTag("btn_play_all_tracks")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = VeyraOnPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Play All",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }

                // Secondary Glass Buttons (Like, Shuffle, Share)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = {
                            isPlaylistLiked = !isPlaylistLiked
                            onShowToast(if (isPlaylistLiked) "Saved playlist to library ❤️" else "Removed from library")
                        },
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(VeyraSurfaceContainerLow)
                            .border(1.dp, VeyraBorderGlass, CircleShape)
                    ) {
                        Icon(
                            imageVector = if (isPlaylistLiked) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Like Playlist",
                            tint = if (isPlaylistLiked) VeyraPrimaryContainer else VeyraOnSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            if (displaySongs.isNotEmpty()) {
                                onShuffleAll(displaySongs)
                                onShowToast("Shuffling ${currentPlaylist.title}")
                            }
                        },
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(VeyraSurfaceContainerLow)
                            .border(1.dp, VeyraBorderGlass, CircleShape)
                            .testTag("btn_shuffle_playlist")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shuffle,
                            contentDescription = "Shuffle",
                            tint = VeyraOnSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = onShare,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(VeyraSurfaceContainerLow)
                            .border(1.dp, VeyraBorderGlass, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = "Share",
                            tint = VeyraOnSurfaceVariant,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }

        // Decorative Gopuram Divider
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.dp)
                        .background(VeyraBorderGlass)
                )
                Text(
                    text = "▲",
                    fontSize = 8.sp,
                    color = VeyraPrimary.copy(alpha = 0.5f),
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.dp)
                        .background(VeyraBorderGlass)
                )
            }
        }

        // Tracklist
        if (displaySongs.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(VeyraSurfaceContainerHigh)
                            .border(1.dp, VeyraPrimary.copy(alpha = 0.35f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MusicNote,
                            contentDescription = null,
                            tint = VeyraPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "This playlist is empty",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = VeyraOnSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Find and add songs to start listening to this collection",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 12.sp,
                        color = VeyraOnSurfaceVariant
                    )
                }
            }
        } else {
            itemsIndexed(displaySongs) { idx, song ->
                val isPlayingThis = currentTrackId == song.id
                val isLiked = likedSongIds.contains(song.id)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isPlayingThis) VeyraSurfaceContainerHigh else VeyraSurfaceContainerLow.copy(alpha = 0.4f))
                        .border(
                            1.dp,
                            if (isPlayingThis) VeyraPrimary.copy(alpha = 0.4f) else VeyraBorderGlass,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { onPlaySong(song) }
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (isPlayingThis) {
                            Icon(
                                imageVector = Icons.Filled.GraphicEq,
                                contentDescription = "Playing",
                                tint = VeyraPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Text(
                                text = "${idx + 1}",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = VeyraOnSurfaceVariant,
                                modifier = Modifier.width(18.dp)
                            )
                        }

                        AsyncImage(
                            model = song.artworkUrl,
                            contentDescription = song.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = song.title,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (isPlayingThis) VeyraPrimary else VeyraOnSurface,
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
                        IconButton(
                            onClick = { onToggleLike(song.id) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = if (isLiked) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Like Song",
                                tint = if (isLiked) VeyraPrimaryContainer else VeyraOnSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Text(
                            text = song.duration,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 11.sp,
                            color = VeyraOnSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(VeyraSpacing.screenBottomSpacing))
        }
    }
}
