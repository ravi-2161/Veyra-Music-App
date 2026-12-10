package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.Artist
import com.example.model.MusicBrainzArtist
import com.example.model.MusicBrainzReleaseGroup
import com.example.model.MusicBrainzTrack
import com.example.model.Song
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.VeyraBackground
import com.example.ui.theme.VeyraBorderGlass
import com.example.ui.theme.VeyraOnPrimaryContainer
import com.example.ui.theme.VeyraOnSurface
import com.example.ui.theme.VeyraOnSurfaceVariant
import com.example.ui.theme.VeyraPrimary
import com.example.ui.theme.VeyraPrimaryContainer
import com.example.ui.theme.VeyraSecondary
import com.example.ui.theme.VeyraSecondaryContainer
import com.example.ui.theme.VeyraSpacing
import com.example.ui.theme.VeyraSurfaceContainer
import com.example.ui.theme.VeyraSurfaceContainerHigh
import com.example.ui.theme.VeyraSurfaceContainerLow

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ArtistScreen(
    artist: Artist,
    popularSongs: List<Song>,
    selectedMbArtist: MusicBrainzArtist? = null,
    releaseGroups: List<MusicBrainzReleaseGroup> = emptyList(),
    isReleaseGroupsLoading: Boolean = false,
    hasMoreReleaseGroups: Boolean = false,
    selectedDiscographyType: String = "All",
    releaseGroupTracks: Map<String, List<MusicBrainzTrack>> = emptyMap(),
    loadingTracksGroupMbid: String? = null,
    musicBrainzSearchResults: List<MusicBrainzArtist> = emptyList(),
    isMusicBrainzSearching: Boolean = false,
    onSearchMusicBrainz: (String) -> Unit = {},
    onSelectMusicBrainzArtist: (MusicBrainzArtist) -> Unit = {},
    onFilterDiscographyType: (String) -> Unit = {},
    onLoadMoreReleaseGroups: () -> Unit = {},
    onLoadReleaseGroupTracks: (String) -> Unit = {},
    onPlayTrack: (MusicBrainzTrack) -> Unit = {},
    onBack: () -> Unit,
    onPlaySong: (Song) -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf("Popular") }
    val tabs = listOf("Popular", "Discography", "Albums", "About")

    var expandedReleaseGroupMbid by remember { mutableStateOf<String?>(null) }
    var isLinkArtistDialogOpen by remember { mutableStateOf(false) }
    var searchArtistInput by remember { mutableStateOf(artist.name) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VeyraBackground)
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .testTag("screen_artist")
    ) {
        // Header Navigation
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(VeyraSurfaceContainerLow)
                    .border(1.dp, VeyraBorderGlass, CircleShape)
                    .testTag("btn_back_artist")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = VeyraOnSurface
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.GraphicEq,
                    contentDescription = null,
                    tint = VeyraPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "VEYRA",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    letterSpacing = 2.sp,
                    color = VeyraPrimary
                )
            }

            IconButton(
                onClick = { onShowToast("Artist options: Share • Radio") },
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

        Spacer(modifier = Modifier.height(14.dp))

        // Hero Artist Avatar & Details
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                Box(
                    modifier = Modifier
                        .size(136.dp)
                        .clip(CircleShape)
                        .shadow(24.dp, CircleShape, spotColor = VeyraPrimary.copy(alpha = 0.45f))
                        .background(
                            Brush.linearGradient(
                                listOf(VeyraPrimary, VeyraSecondaryContainer)
                            )
                        )
                        .padding(3.dp)
                ) {
                    AsyncImage(
                        model = artist.image,
                        contentDescription = artist.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }

                // Verified Badge
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(VeyraBackground)
                        .border(1.5.dp, VeyraPrimary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Verified,
                        contentDescription = "Verified",
                        tint = VeyraPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = artist.name,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                letterSpacing = (-0.02).sp,
                color = VeyraOnSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (selectedMbArtist != null) "${selectedMbArtist.artistType} • ${selectedMbArtist.country.ifBlank { "Global" }}" else "Artist",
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
                    text = "${artist.monthlyListeners} Monthly Listeners",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = VeyraSecondary
                )
            }

            // Verified MusicBrainz ID chip if linked
            if (selectedMbArtist != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(VeyraSurfaceContainerHigh)
                        .border(1.dp, VeyraBorderGlass, RoundedCornerShape(12.dp))
                        .clickable {
                            try {
                                val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(selectedMbArtist.musicbrainzUrl))
                                context.startActivity(browserIntent)
                            } catch (_: Exception) {
                                onShowToast("MBID: ${selectedMbArtist.mbid}")
                            }
                        }
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Public,
                        contentDescription = null,
                        tint = Color(0xFFF5A623),
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "MusicBrainz: ${selectedMbArtist.mbid.take(8)}...",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFF5A623)
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        tint = Color(0xFFF5A623),
                        modifier = Modifier.size(11.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Pills: Play All & Shuffle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        if (popularSongs.isNotEmpty()) {
                            onPlaySong(popularSongs.first())
                            onShowToast("Playing tracks by ${artist.name}")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VeyraPrimaryContainer,
                        contentColor = VeyraOnPrimaryContainer
                    ),
                    shape = CircleShape,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Play All",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                OutlinedButton(
                    onClick = {
                        if (popularSongs.isNotEmpty()) {
                            onPlaySong(popularSongs.shuffled().first())
                            onShowToast("Shuffling tracks by ${artist.name}")
                        }
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = VeyraPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shuffle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Shuffle",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Tabs Segment (Popular, Discography, Albums, About)
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            items(tabs) { tab ->
                val isSelected = selectedTab == tab
                Column(
                    modifier = Modifier
                        .clickable { selectedTab = tab }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (tab == "Discography") "Discography (MusicBrainz)" else tab,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color(0xFFF5A623) else VeyraOnSurfaceVariant
                    )
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .size(width = 24.dp, height = 2.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF5A623))
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .size(width = 24.dp, height = 2.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Tab Content
        when (selectedTab) {
            "Popular" -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = VeyraSpacing.screenBottomSpacing),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(popularSongs) { index, song ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(VeyraSurfaceContainerLow.copy(alpha = 0.5f))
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
                                        text = song.album.ifEmpty { "Single" },
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 11.sp,
                                        color = VeyraOnSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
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

            "Discography" -> {
                // Official MusicBrainz Discography View
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = VeyraSpacing.screenBottomSpacing),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Artist Selection / Disambiguation Box
                    if (selectedMbArtist == null || isLinkArtistDialogOpen) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(VeyraSurfaceContainerHigh)
                                    .border(1.dp, Color(0xFFF5A623).copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                                    .padding(16.dp)
                            ) {
                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Public,
                                            contentDescription = null,
                                            tint = Color(0xFFF5A623),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = "MusicBrainz Artist Discovery",
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = Color.White
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = "Search and select the official MusicBrainz artist to view release groups, track listings, and disambiguation details.",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 12.sp,
                                        color = VeyraOnSurfaceVariant
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = searchArtistInput,
                                            onValueChange = { searchArtistInput = it },
                                            placeholder = {
                                                Text(
                                                    "Search artist name...",
                                                    fontSize = 13.sp,
                                                    color = VeyraOnSurfaceVariant
                                                )
                                            },
                                            singleLine = true,
                                            colors = TextFieldDefaults.colors(
                                                focusedContainerColor = VeyraSurfaceContainerLow,
                                                unfocusedContainerColor = VeyraSurfaceContainerLow,
                                                focusedIndicatorColor = Color(0xFFF5A623),
                                                unfocusedIndicatorColor = VeyraBorderGlass,
                                                focusedTextColor = Color.White,
                                                unfocusedTextColor = Color.White
                                            ),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.weight(1f)
                                        )

                                        Button(
                                            onClick = { onSearchMusicBrainz(searchArtistInput) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFFF5A623),
                                                contentColor = Color(0xFF140E02)
                                            ),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.height(52.dp)
                                        ) {
                                            if (isMusicBrainzSearching) {
                                                CircularProgressIndicator(
                                                    color = Color(0xFF140E02),
                                                    strokeWidth = 2.dp,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Default.Search,
                                                    contentDescription = "Search",
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }

                                    // Display candidates with disambiguation
                                    if (musicBrainzSearchResults.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Text(
                                            text = "Matching Artists (${musicBrainzSearchResults.size}):",
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFFF5A623)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))

                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            musicBrainzSearchResults.take(6).forEach { candidate ->
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(VeyraSurfaceContainerLow)
                                                        .border(1.dp, VeyraBorderGlass, RoundedCornerShape(12.dp))
                                                        .clickable {
                                                            onSelectMusicBrainzArtist(candidate)
                                                            isLinkArtistDialogOpen = false
                                                            onShowToast("Selected: ${candidate.name} (${candidate.disambiguation.ifBlank { candidate.country }})")
                                                        }
                                                        .padding(12.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                                        Text(
                                                            text = candidate.name,
                                                            fontFamily = PlusJakartaSansFontFamily,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 13.5.sp,
                                                            color = Color.White
                                                        )

                                                        if (candidate.disambiguation.isNotBlank()) {
                                                            Text(
                                                                text = candidate.disambiguation,
                                                                fontFamily = PlusJakartaSansFontFamily,
                                                                fontSize = 11.5.sp,
                                                                fontWeight = FontWeight.Medium,
                                                                color = Color(0xFFF5A623)
                                                            )
                                                        }

                                                        Row(
                                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Text(
                                                                text = listOfNotNull(
                                                                    candidate.artistType.ifBlank { null },
                                                                    candidate.country.ifBlank { null },
                                                                    candidate.lifeSpan.ifBlank { null }
                                                                ).joinToString(" • "),
                                                                fontFamily = PlusJakartaSansFontFamily,
                                                                fontSize = 11.sp,
                                                                color = VeyraOnSurfaceVariant
                                                            )
                                                        }
                                                    }

                                                    Icon(
                                                        imageVector = Icons.Default.CheckCircle,
                                                        contentDescription = "Select",
                                                        tint = Color(0xFFF5A623),
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Artist Info & Discography Header
                    if (selectedMbArtist != null) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(VeyraSurfaceContainerHigh)
                                    .border(1.dp, VeyraBorderGlass, RoundedCornerShape(16.dp))
                                    .padding(14.dp)
                            ) {
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Verified,
                                                    contentDescription = null,
                                                    tint = Color(0xFFF5A623),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = selectedMbArtist.name,
                                                    fontFamily = PlusJakartaSansFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 15.sp,
                                                    color = Color.White
                                                )
                                            }
                                            if (selectedMbArtist.disambiguation.isNotBlank()) {
                                                Text(
                                                    text = selectedMbArtist.disambiguation,
                                                    fontFamily = PlusJakartaSansFontFamily,
                                                    fontSize = 11.5.sp,
                                                    color = Color(0xFFF5A623)
                                                )
                                            }
                                        }

                                        Text(
                                            text = if (isLinkArtistDialogOpen) "Close" else "Change Artist",
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFFF5A623),
                                            modifier = Modifier.clickable {
                                                isLinkArtistDialogOpen = !isLinkArtistDialogOpen
                                                if (isLinkArtistDialogOpen) {
                                                    onSearchMusicBrainz(selectedMbArtist.name)
                                                }
                                            }
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Discography Type Filter Chips
                                    val filterTypes = listOf("All", "Album", "Single", "EP", "Compilation", "Soundtrack")
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        items(filterTypes) { type ->
                                            val isSelected = selectedDiscographyType.equals(type, ignoreCase = true)
                                            FilterChip(
                                                selected = isSelected,
                                                onClick = { onFilterDiscographyType(type) },
                                                label = {
                                                    Text(
                                                        text = type,
                                                        fontSize = 11.5.sp,
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                                    )
                                                },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = Color(0xFFF5A623),
                                                    selectedLabelColor = Color(0xFF140E02),
                                                    containerColor = VeyraSurfaceContainerLow,
                                                    labelColor = VeyraOnSurfaceVariant
                                                ),
                                                border = FilterChipDefaults.filterChipBorder(
                                                    borderColor = if (isSelected) Color(0xFFF5A623) else VeyraBorderGlass,
                                                    selectedBorderColor = Color(0xFFF5A623),
                                                    enabled = true,
                                                    selected = isSelected
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Release Groups List
                        if (isReleaseGroupsLoading && releaseGroups.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(120.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        color = Color(0xFFF5A623),
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        } else if (releaseGroups.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "No release groups found for '$selectedDiscographyType'",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 13.sp,
                                        color = VeyraOnSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            items(releaseGroups) { group ->
                                val isExpanded = expandedReleaseGroupMbid == group.mbid
                                val tracks = releaseGroupTracks[group.mbid]
                                val isLoadingTracks = loadingTracksGroupMbid == group.mbid

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(VeyraSurfaceContainerLow)
                                        .border(1.dp, VeyraBorderGlass, RoundedCornerShape(14.dp))
                                        .padding(12.dp)
                                ) {
                                    Column {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    expandedReleaseGroupMbid = if (isExpanded) null else group.mbid
                                                    if (!isExpanded && tracks == null) {
                                                        onLoadReleaseGroupTracks(group.mbid)
                                                    }
                                                },
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                modifier = Modifier.weight(1f).padding(end = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                // Cover art or album icon
                                                Box(
                                                    modifier = Modifier
                                                        .size(52.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(VeyraSurfaceContainerHigh),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    AsyncImage(
                                                        model = group.coverArtUrl,
                                                        contentDescription = group.title,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                    Icon(
                                                        imageVector = Icons.Default.Album,
                                                        contentDescription = null,
                                                        tint = VeyraOnSurfaceVariant.copy(alpha = 0.3f),
                                                        modifier = Modifier.size(28.dp)
                                                    )
                                                }

                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = group.title,
                                                        fontFamily = PlusJakartaSansFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 14.sp,
                                                        color = Color.White,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )

                                                    Text(
                                                        text = listOfNotNull(
                                                            group.primaryType.ifBlank { "Release" },
                                                            group.firstReleaseDate.ifBlank { null }
                                                        ).joinToString(" • "),
                                                        fontFamily = PlusJakartaSansFontFamily,
                                                        fontSize = 11.5.sp,
                                                        color = Color(0xFFF5A623)
                                                    )

                                                    if (group.artistCredit.isNotBlank() && group.artistCredit != artist.name) {
                                                        Text(
                                                            text = group.artistCredit,
                                                            fontFamily = PlusJakartaSansFontFamily,
                                                            fontSize = 11.sp,
                                                            color = VeyraOnSurfaceVariant,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                            }

                                            Icon(
                                                imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                                contentDescription = if (isExpanded) "Collapse" else "Expand",
                                                tint = Color(0xFFF5A623),
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }

                                        // Expanded Tracks Section
                                        AnimatedVisibility(
                                            visible = isExpanded,
                                            enter = fadeIn() + expandVertically(),
                                            exit = fadeOut() + shrinkVertically()
                                        ) {
                                            Column(modifier = Modifier.padding(top = 12.dp)) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(1.dp)
                                                        .background(VeyraBorderGlass)
                                                )

                                                Spacer(modifier = Modifier.height(8.dp))

                                                if (isLoadingTracks) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(vertical = 12.dp),
                                                        horizontalArrangement = Arrangement.Center,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        CircularProgressIndicator(
                                                            color = Color(0xFFF5A623),
                                                            strokeWidth = 2.dp,
                                                            modifier = Modifier.size(20.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Text(
                                                            text = "Fetching release tracks...",
                                                            fontSize = 12.sp,
                                                            color = VeyraOnSurfaceVariant
                                                        )
                                                    }
                                                } else if (tracks.isNullOrEmpty()) {
                                                    Text(
                                                        text = "No detailed tracks available for this release.",
                                                        fontSize = 12.sp,
                                                        color = VeyraOnSurfaceVariant,
                                                        modifier = Modifier.padding(vertical = 8.dp)
                                                    )
                                                } else {
                                                    tracks.forEach { track ->
                                                        Row(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .clickable { onPlayTrack(track) }
                                                                .padding(vertical = 6.dp, horizontal = 4.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.SpaceBetween
                                                        ) {
                                                            Row(
                                                                modifier = Modifier.weight(1f).padding(end = 8.dp),
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                            ) {
                                                                Text(
                                                                    text = "${track.position}",
                                                                    fontSize = 12.sp,
                                                                    color = VeyraOnSurfaceVariant,
                                                                    modifier = Modifier.width(20.dp)
                                                                )

                                                                Column(modifier = Modifier.weight(1f)) {
                                                                    Text(
                                                                        text = track.title,
                                                                        fontSize = 13.sp,
                                                                        fontWeight = FontWeight.SemiBold,
                                                                        color = Color.White,
                                                                        maxLines = 1,
                                                                        overflow = TextOverflow.Ellipsis
                                                                    )
                                                                    if (track.artistCredit.isNotBlank()) {
                                                                        Text(
                                                                            text = track.artistCredit,
                                                                            fontSize = 11.sp,
                                                                            color = VeyraOnSurfaceVariant,
                                                                            maxLines = 1,
                                                                            overflow = TextOverflow.Ellipsis
                                                                        )
                                                                    }
                                                                }
                                                            }

                                                            Row(
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                            ) {
                                                                if (track.formattedDuration.isNotBlank()) {
                                                                    Text(
                                                                        text = track.formattedDuration,
                                                                        fontSize = 11.sp,
                                                                        color = VeyraOnSurfaceVariant
                                                                    )
                                                                }

                                                                // Play Button
                                                                Box(
                                                                    modifier = Modifier
                                                                        .size(30.dp)
                                                                        .clip(CircleShape)
                                                                        .background(
                                                                            if (track.matchedVeyraSong != null) Color(0xFFF5A623)
                                                                            else VeyraSurfaceContainerHigh
                                                                        )
                                                                        .clickable { onPlayTrack(track) },
                                                                    contentAlignment = Alignment.Center
                                                                ) {
                                                                    Icon(
                                                                        imageVector = Icons.Default.PlayArrow,
                                                                        contentDescription = "Play",
                                                                        tint = if (track.matchedVeyraSong != null) Color(0xFF140E02) else Color.White,
                                                                        modifier = Modifier.size(16.dp)
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Load More Releases Pagination
                            if (hasMoreReleaseGroups) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Button(
                                            onClick = onLoadMoreReleaseGroups,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = VeyraSurfaceContainerHigh,
                                                contentColor = Color(0xFFF5A623)
                                            ),
                                            shape = RoundedCornerShape(20.dp),
                                            modifier = Modifier.height(42.dp)
                                        ) {
                                            if (isReleaseGroupsLoading) {
                                                CircularProgressIndicator(
                                                    color = Color(0xFFF5A623),
                                                    strokeWidth = 2.dp,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            } else {
                                                Text(
                                                    text = "Load More Releases",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "Albums" -> {
                val albums = remember(popularSongs) {
                    popularSongs.filter { it.album.isNotBlank() }.distinctBy { it.album }
                }
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = VeyraSpacing.screenBottomSpacing),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(albums) { _, song ->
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
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AsyncImage(
                                    model = song.artworkUrl,
                                    contentDescription = song.album,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Column {
                                    Text(
                                        text = song.album,
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = VeyraOnSurface
                                    )
                                    Text(
                                        text = "Album • ${song.artist}",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 11.sp,
                                        color = VeyraOnSurfaceVariant
                                    )
                                }
                            }

                            Text(
                                text = "Play >",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = VeyraPrimary
                            )
                        }
                    }
                }
            }

            else -> {
                // About tab
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 10.dp, bottom = VeyraSpacing.screenBottomSpacing)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(VeyraSurfaceContainerLow.copy(alpha = 0.6f))
                            .border(1.dp, VeyraBorderGlass, RoundedCornerShape(18.dp))
                            .padding(18.dp)
                    ) {
                        Column {
                            Text(
                                text = "About ${artist.name}",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = VeyraOnSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (selectedMbArtist?.disambiguation?.isNotBlank() == true) {
                                    "${selectedMbArtist.disambiguation}. Renowned for chart-shattering viral hits, intricate acoustic fusion, and cutting-edge electronic beats across Indian and international cinema."
                                } else {
                                    "One of the most celebrated and prolific musical artists in modern Indian cinema. Renowned for chart-shattering viral hits, intricate acoustic fusion, and cutting-edge sound engineering."
                                },
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 13.sp,
                                color = VeyraOnSurfaceVariant,
                                lineHeight = 20.sp
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(24.dp)
                            ) {
                                Column {
                                    Text(
                                        text = artist.monthlyListeners,
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = VeyraPrimary
                                    )
                                    Text(
                                        text = "Monthly Listeners",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 11.sp,
                                        color = VeyraOnSurfaceVariant
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Lossless",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = VeyraSecondary
                                    )
                                    Text(
                                        text = "Studio Audio",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 11.sp,
                                        color = VeyraOnSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
