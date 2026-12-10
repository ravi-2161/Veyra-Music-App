package com.example.data

import android.util.Log
import com.example.model.MusicBrainzArtist
import com.example.model.MusicBrainzRelease
import com.example.model.MusicBrainzReleaseGroup
import com.example.model.MusicBrainzTrack
import com.example.model.Song
import com.example.service.api.MusicBrainzService
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

class MusicBrainzCacheRepository(
    private val musicBrainzService: MusicBrainzService = MusicBrainzService()
) {
    private val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    // Configurable cache expiration: 7 days
    private val cacheTtlMillis = 7 * 24 * 60 * 60 * 1000L

    // In-memory cache
    private val memoryArtistCache = ConcurrentHashMap<String, MusicBrainzArtist>()
    private val memoryReleaseGroupsCache = ConcurrentHashMap<String, List<MusicBrainzReleaseGroup>>()
    private val memoryTracksCache = ConcurrentHashMap<String, List<MusicBrainzTrack>>()

    /**
     * Resolves matching songs in Veyra's catalog for any MusicBrainz track.
     */
    fun matchTracksWithCatalogue(
        tracks: List<MusicBrainzTrack>,
        catalogueSongs: List<Song>
    ): List<MusicBrainzTrack> {
        if (tracks.isEmpty() || catalogueSongs.isEmpty()) return tracks

        fun normalize(str: String): String {
            return str.lowercase()
                .replace(Regex("[^a-z0-9]"), "")
                .trim()
        }

        return tracks.map { track ->
            val normTrack = normalize(track.title)
            val matchedSong = catalogueSongs.find { song ->
                val normSong = normalize(song.title)
                normTrack.isNotEmpty() && (normSong == normTrack || normSong.contains(normTrack) || normTrack.contains(normSong))
            }
            track.copy(matchedVeyraSong = matchedSong)
        }
    }

    /**
     * Searches artists via MusicBrainz API.
     */
    suspend fun searchArtists(
        query: String,
        limit: Int = 20,
        offset: Int = 0
    ): Result<List<MusicBrainzArtist>> {
        return musicBrainzService.searchArtists(query, limit, offset)
    }

    /**
     * Retrieves an artist's metadata, checking Firestore and Memory first before requesting MusicBrainz.
     */
    suspend fun getArtist(mbid: String): Result<MusicBrainzArtist> = withContext(Dispatchers.IO) {
        if (mbid.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("MBID must not be blank"))
        }

        // 1. Check in-memory cache
        val memCached = memoryArtistCache[mbid]
        if (memCached != null && (System.currentTimeMillis() - memCached.lastFetchedAt) < cacheTtlMillis) {
            return@withContext Result.success(memCached)
        }

        // 2. Check Firestore cache
        try {
            val doc = firestore.collection("artists").document(mbid).get().await()
            if (doc.exists()) {
                val artist = doc.toObject(MusicBrainzArtist::class.java)
                if (artist != null) {
                    val age = System.currentTimeMillis() - artist.lastFetchedAt
                    if (age < cacheTtlMillis) {
                        memoryArtistCache[mbid] = artist
                        return@withContext Result.success(artist)
                    }
                }
            }
        } catch (e: Exception) {
            Log.d("MusicBrainzCache", "Firestore read failed for artist $mbid: ${e.message}")
        }

        // 3. Fallback: Search or construct from query/fetch
        val searchRes = musicBrainzService.searchArtists(mbid, limit = 1)
        val fetched = searchRes.getOrNull()?.firstOrNull { it.mbid == mbid }
        if (fetched != null) {
            saveArtistToCache(fetched)
            return@withContext Result.success(fetched)
        }

        memCached?.let { return@withContext Result.success(it) }
        Result.failure(Exception("Artist $mbid not found"))
    }

    /**
     * Saves artist metadata to Firestore and memory cache.
     */
    suspend fun saveArtistToCache(artist: MusicBrainzArtist) = withContext(Dispatchers.IO) {
        if (artist.mbid.isBlank()) return@withContext
        memoryArtistCache[artist.mbid] = artist

        try {
            firestore.collection("artists").document(artist.mbid)
                .set(artist, SetOptions.merge())
                .await()
        } catch (e: Exception) {
            Log.d("MusicBrainzCache", "Failed to cache artist in Firestore: ${e.message}")
        }
    }

    /**
     * Retrieves release groups for an artist, respecting Firestore and in-memory caching.
     */
    suspend fun getReleaseGroups(
        artistMbid: String,
        type: String? = null,
        limit: Int = 50,
        offset: Int = 0,
        forceRefresh: Boolean = false
    ): Result<List<MusicBrainzReleaseGroup>> = withContext(Dispatchers.IO) {
        if (artistMbid.isBlank()) return@withContext Result.success(emptyList())

        val cacheKey = "$artistMbid:${type ?: "all"}:$offset:$limit"

        // 1. Check in-memory
        if (!forceRefresh) {
            val memList = memoryReleaseGroupsCache[cacheKey]
            if (!memList.isNullOrEmpty()) {
                return@withContext Result.success(memList)
            }

            // 2. Check Firestore
            try {
                val col = firestore.collection("artists").document(artistMbid)
                    .collection("releaseGroups")
                    .limit(limit.toLong())
                    .get()
                    .await()

                if (!col.isEmpty) {
                    val firestoreList = col.toObjects(MusicBrainzReleaseGroup::class.java)
                    if (firestoreList.isNotEmpty()) {
                        val freshest = firestoreList.maxOfOrNull { it.lastFetchedAt } ?: 0L
                        if (System.currentTimeMillis() - freshest < cacheTtlMillis) {
                            memoryReleaseGroupsCache[cacheKey] = firestoreList
                            return@withContext Result.success(firestoreList)
                        }
                    }
                }
            } catch (e: Exception) {
                Log.d("MusicBrainzCache", "Firestore releaseGroups read failed: ${e.message}")
            }
        }

        // 3. Fetch from MusicBrainz API
        val apiResult = musicBrainzService.getArtistReleaseGroups(artistMbid, type, limit, offset)
        if (apiResult.isSuccess) {
            val fetchedGroups = apiResult.getOrNull() ?: emptyList()
            memoryReleaseGroupsCache[cacheKey] = fetchedGroups

            // Cache to Firestore asynchronously
            try {
                val batch = firestore.batch()
                for (group in fetchedGroups.take(25)) {
                    val docRef = firestore.collection("artists").document(artistMbid)
                        .collection("releaseGroups").document(group.mbid)
                    batch.set(docRef, group, SetOptions.merge())
                }
                batch.commit().await()
            } catch (e: Exception) {
                Log.d("MusicBrainzCache", "Failed to cache release groups in Firestore: ${e.message}")
            }

            return@withContext Result.success(fetchedGroups)
        }

        memoryReleaseGroupsCache[cacheKey]?.let { return@withContext Result.success(it) }
        apiResult
    }

    /**
     * Retrieves track recordings for a release group or release, with caching.
     */
    suspend fun getReleaseGroupTracks(
        releaseGroupMbid: String
    ): Result<List<MusicBrainzTrack>> = withContext(Dispatchers.IO) {
        if (releaseGroupMbid.isBlank()) return@withContext Result.success(emptyList())

        // 1. Check memory
        val memTracks = memoryTracksCache[releaseGroupMbid]
        if (!memTracks.isNullOrEmpty()) {
            return@withContext Result.success(memTracks)
        }

        // 2. Fetch releases for this release-group
        val releasesRes = musicBrainzService.getReleaseGroupReleases(releaseGroupMbid)
        val releases = releasesRes.getOrNull() ?: emptyList()
        val firstRelease = releases.firstOrNull()

        if (firstRelease == null) {
            return@withContext Result.success(emptyList())
        }

        // 3. Fetch tracks for the release
        val tracksRes = musicBrainzService.getReleaseTracks(firstRelease.mbid)
        if (tracksRes.isSuccess) {
            val tracks = tracksRes.getOrNull() ?: emptyList()
            memoryTracksCache[releaseGroupMbid] = tracks
            return@withContext Result.success(tracks)
        }

        tracksRes
    }

    /**
     * Retrieves all recordings for an artist directly with pagination.
     */
    suspend fun getArtistRecordings(
        artistMbid: String,
        limit: Int = 30,
        offset: Int = 0
    ): Result<List<MusicBrainzTrack>> = withContext(Dispatchers.IO) {
        musicBrainzService.getArtistRecordings(artistMbid, limit, offset)
    }
}
