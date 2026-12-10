package com.example.model

import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class MusicBrainzArtist(
    val mbid: String = "",
    val name: String = "",
    val sortName: String = "",
    val country: String = "",
    val area: String = "",
    val artistType: String = "",
    val disambiguation: String = "",
    val musicbrainzUrl: String = "",
    val lifeSpan: String = "",
    val isEnded: Boolean = false,
    val score: Int = 100,
    val lastFetchedAt: Long = System.currentTimeMillis(),
    val metadataVersion: Int = 1
)

@IgnoreExtraProperties
data class MusicBrainzReleaseGroup(
    val mbid: String = "",
    val title: String = "",
    val primaryType: String = "Album",
    val secondaryTypes: List<String> = emptyList(),
    val firstReleaseDate: String = "",
    val artistCredit: String = "",
    val coverArtUrl: String = "",
    val lastFetchedAt: Long = System.currentTimeMillis()
)

@IgnoreExtraProperties
data class MusicBrainzTrack(
    val mbid: String = "",
    val title: String = "",
    val lengthMs: Long = 0L,
    val formattedDuration: String = "",
    val position: Int = 0,
    val discNumber: Int = 1,
    val artistCredit: String = "",
    val releaseGroupMbids: List<String> = emptyList(),
    val lastFetchedAt: Long = System.currentTimeMillis(),
    val matchedVeyraSong: Song? = null
)

@IgnoreExtraProperties
data class MusicBrainzRelease(
    val mbid: String = "",
    val title: String = "",
    val date: String = "",
    val country: String = "",
    val trackCount: Int = 0,
    val trackListing: List<MusicBrainzTrack> = emptyList(),
    val lastFetchedAt: Long = System.currentTimeMillis()
)
