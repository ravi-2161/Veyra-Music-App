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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.model.Song
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.VeyraBackground
import com.example.ui.theme.VeyraBorderGlass
import com.example.ui.theme.VeyraOnPrimaryContainer
import com.example.ui.theme.VeyraOnSurface
import com.example.ui.theme.VeyraOnSurfaceVariant
import com.example.ui.theme.VeyraPrimary
import com.example.ui.theme.VeyraPrimaryContainer
import com.example.ui.theme.VeyraSecondaryContainer
import com.example.ui.theme.VeyraSurfaceContainer
import com.example.ui.theme.VeyraSurfaceContainerHigh
import com.example.ui.theme.VeyraSurfaceContainerLow
import com.example.ui.theme.VeyraSpacing

@Composable
fun LikedSongsScreen(
    likedSongs: List<Song>,
    onBack: () -> Unit,
    onShufflePlay: () -> Unit,
    onPlaySong: (Song) -> Unit,
    onShowToast: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VeyraBackground)
            .padding(horizontal = VeyraSpacing.screenHorizontalPadding, vertical = 8.dp)
            .testTag("screen_liked_songs"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Nav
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
                            .testTag("btn_back_liked")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = VeyraOnSurface
                        )
                    }

                    Text(
                        text = "Liked Songs",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = VeyraOnSurface
                    )
                }

                IconButton(
                    onClick = { onShowToast("Liked songs options") },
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

        // Hero Header Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(VeyraSurfaceContainer.copy(alpha = 0.7f))
                    .border(1.dp, VeyraBorderGlass, RoundedCornerShape(20.dp))
                    .padding(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .shadow(20.dp, RoundedCornerShape(16.dp), spotColor = VeyraPrimary.copy(alpha = 0.45f))
                            .background(
                                Brush.linearGradient(
                                    listOf(VeyraPrimaryContainer, VeyraSecondaryContainer)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = VeyraOnPrimaryContainer,
                            modifier = Modifier.size(38.dp)
                        )
                    }

                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(VeyraPrimary)
                            )
                            Text(
                                text = "AUTO PLAYLIST",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                color = VeyraPrimary
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Liked Songs",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            color = VeyraOnSurface
                        )
                        Text(
                            text = "${likedSongs.size} songs • Saved for offline",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 11.sp,
                            color = VeyraOnSurfaceVariant
                        )
                    }
                }
            }
        }

        // Action Row: Shuffle Play & Download
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        if (likedSongs.isNotEmpty()) onShufflePlay()
                        else onShowToast("No liked songs to shuffle")
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (likedSongs.isNotEmpty()) VeyraPrimaryContainer else VeyraSurfaceContainerHigh,
                        contentColor = if (likedSongs.isNotEmpty()) VeyraOnPrimaryContainer else VeyraOnSurfaceVariant.copy(alpha = 0.5f)
                    ),
                    shape = CircleShape,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("btn_shuffle_liked_songs")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shuffle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Shuffle Play",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                IconButton(
                    onClick = { onShowToast("Downloading all liked songs...") },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(VeyraSurfaceContainerLow)
                        .border(1.dp, VeyraBorderGlass, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Download,
                        contentDescription = "Download All",
                        tint = VeyraOnSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Kolam Apex Linework Divider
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
                    text = "◆",
                    fontSize = 8.sp,
                    color = VeyraPrimary.copy(alpha = 0.4f),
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

        // Tracklist or Clean Empty State
        if (likedSongs.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .background(VeyraSurfaceContainerHigh)
                            .border(1.dp, VeyraPrimary.copy(alpha = 0.35f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = VeyraPrimary,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "No liked songs yet",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = VeyraOnSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tap the heart icon on any track to save your favorite music here",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 12.sp,
                        color = VeyraOnSurfaceVariant
                    )
                }
            }
        } else {
            itemsIndexed(likedSongs) { index, song ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(VeyraSurfaceContainerLow.copy(alpha = 0.4f))
                        .border(1.dp, VeyraBorderGlass, RoundedCornerShape(12.dp))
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
                        Text(
                            text = "${index + 1}",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = VeyraOnSurfaceVariant,
                            modifier = Modifier.width(18.dp)
                        )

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

                    Icon(
                        imageVector = Icons.Filled.Favorite,
                        contentDescription = "Liked",
                        tint = VeyraPrimaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(VeyraSpacing.screenBottomSpacing))
        }
    }
}
