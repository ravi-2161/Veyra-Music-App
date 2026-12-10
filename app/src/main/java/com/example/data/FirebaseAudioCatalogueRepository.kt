package com.example.data

import android.util.Log
import com.example.model.ExternalAudioTrack
import com.example.model.MatchResult
import com.example.model.Song
import com.example.model.SpotifyTrack
import com.example.service.api.JioSaavnService
import com.example.service.matching.TrackMatcher
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

/**
 * Repository connecting to Firestore authorized audio catalog (`tracks/{trackId}`),
 * supplemented with local verified tracks and live legal streaming audio lookups.
 */
class FirebaseAudioCatalogueRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val jioSaavnService: JioSaavnService = JioSaavnService()
) {
    private val matchCache = ConcurrentHashMap<String, MatchResult>()
    private val firestoreTrackCache = ConcurrentHashMap<String, ExternalAudioTrack>()

    /**
     * Resolves an authorized audio stream for a given SpotifyTrack.
     */
    suspend fun resolveTrack(spotifyTrack: SpotifyTrack, preferredBitrate: String = "320kbps"): MatchResult = withContext(Dispatchers.IO) {
        // 1. Check in-memory match cache
        matchCache[spotifyTrack.spotifyTrackId]?.let { return@withContext it }

        val candidateList = mutableListOf<ExternalAudioTrack>()

        // 2. Query Firestore tracks collection
        try {
            // By exact Spotify ID
            if (spotifyTrack.spotifyTrackId.isNotBlank()) {
                val querySnapshot = firestore.collection("tracks")
                    .whereEqualTo("spotifyTrackId", spotifyTrack.spotifyTrackId)
                    .limit(1)
                    .get()
                    .await()

                for (doc in querySnapshot.documents) {
                    val track = parseFirestoreTrack(doc.id, doc.data)
                    if (track != null) {
                        candidateList.add(track)
                        firestoreTrackCache[track.audioId] = track
                    }
                }
            }

            // By exact ISRC if present and no exact Spotify ID hit
            if (candidateList.isEmpty() && !spotifyTrack.isrc.isNullOrBlank()) {
                val isrcSnapshot = firestore.collection("tracks")
                    .whereEqualTo("isrc", spotifyTrack.isrc)
                    .limit(1)
                    .get()
                    .await()

                for (doc in isrcSnapshot.documents) {
                    val track = parseFirestoreTrack(doc.id, doc.data)
                    if (track != null) {
                        candidateList.add(track)
                        firestoreTrackCache[track.audioId] = track
                    }
                }
            }
        } catch (e: Exception) {
            Log.w("FirebaseAudioCatalogue", "Firestore track lookup non-fatal error: ${e.message}")
        }

        // 3. Supplement with local built-in catalogue tracks
        val localCandidates = CatalogData.SONGS.map { song ->
            ExternalAudioTrack(
                audioId = song.id,
                title = song.title,
                artist = song.artist,
                album = song.album,
                audioUrl = song.streamUrl ?: "",
                durationMs = song.durationSec * 1000L,
                artworkUrl = song.artworkUrl,
                source = "VeyraCatalog",
                isAvailable = !song.streamUrl.isNullOrBlank()
            )
        }
        candidateList.addAll(localCandidates)

        // 4. Run TrackMatcher across loaded candidates
        var matchResult = TrackMatcher.match(spotifyTrack, candidateList)

        // 5. If not matched yet, query authorized external audio service (JioSaavn legal stream resolver)
        if (!matchResult.matched) {
            try {
                val query = "${spotifyTrack.title} ${spotifyTrack.artistName}"
                val liveSongs: List<Song> = jioSaavnService.searchSongs(
                    query = query,
                    limit = 5,
                    bitrate = preferredBitrate
                )

                val onlineCandidates = liveSongs.filter { !it.streamUrl.isNullOrBlank() }.map { song ->
                    ExternalAudioTrack(
                        audioId = song.id,
                        title = song.title,
                        artist = song.artist,
                        album = song.album,
                        audioUrl = song.streamUrl ?: "",
                        durationMs = song.durationSec * 1000L,
                        artworkUrl = song.artworkUrl,
                        source = "AuthorizedStreamCDN",
                        isAvailable = true
                    )
                }

                if (onlineCandidates.isNotEmpty()) {
                    val onlineMatch = TrackMatcher.match(spotifyTrack, onlineCandidates)
                    if (onlineMatch.matched) {
                        matchResult = onlineMatch

                        // Save mapping to Firestore in background for future fast hits if user is signed in
                        onlineMatch.playableTrack?.let { playable ->
                            saveTrackMappingSilently(
                                ExternalAudioTrack(
                                    audioId = "track_${spotifyTrack.spotifyTrackId}",
                                    spotifyTrackId = spotifyTrack.spotifyTrackId,
                                    isrc = spotifyTrack.isrc,
                                    title = spotifyTrack.title,
                                    artist = spotifyTrack.artistName,
                                    album = spotifyTrack.albumName,
                                    audioUrl = playable.audioUrl,
                                    durationMs = playable.durationMs,
                                    artworkUrl = spotifyTrack.artworkUrl,
                                    source = "AuthorizedStreamCDN",
                                    isAvailable = true
                                )
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                Log.w("FirebaseAudioCatalogue", "External catalogue search error: ${e.message}")
            }
        }

        matchCache[spotifyTrack.spotifyTrackId] = matchResult
        return@withContext matchResult
    }

    /**
     * Batch enrich a list of SpotifyTracks with availability and playable URLs.
     */
    suspend fun enrichSpotifyTracks(
        tracks: List<SpotifyTrack>,
        preferredBitrate: String = "320kbps"
    ): List<SpotifyTrack> = withContext(Dispatchers.IO) {
        tracks.map { track ->
            val match = resolveTrack(track, preferredBitrate)
            if (match.matched && match.playableTrack != null) {
                track.copy(
                    available = true,
                    matchedAudioUrl = match.playableTrack.audioUrl,
                    matchConfidence = match.confidence,
                    matchSource = match.source
                )
            } else {
                track.copy(
                    available = false,
                    matchConfidence = match.confidence,
                    matchSource = match.source
                )
            }
        }
    }

    private suspend fun saveTrackMappingSilently(track: ExternalAudioTrack) {
        val uid = auth.currentUser?.uid ?: return
        try {
            val docData = hashMapOf(
                "spotifyTrackId" to (track.spotifyTrackId ?: ""),
                "isrc" to (track.isrc ?: ""),
                "title" to track.title,
                "artist" to track.artist,
                "album" to track.album,
                "artworkUrl" to track.artworkUrl,
                "audioUrl" to track.audioUrl,
                "durationMs" to track.durationMs,
                "source" to track.source,
                "isAvailable" to track.isAvailable,
                "updatedBy" to uid,
                "timestamp" to System.currentTimeMillis()
            )
            firestore.collection("tracks")
                .document(track.audioId)
                .set(docData)
                .await()
        } catch (e: Exception) {
            Log.d("FirebaseAudioCatalogue", "Background track save skipped: ${e.message}")
        }
    }

    private fun parseFirestoreTrack(docId: String, data: Map<String, Any>?): ExternalAudioTrack? {
        if (data == null) return null
        val audioUrl = data["audioUrl"] as? String ?: return null
        if (audioUrl.isBlank()) return null

        return ExternalAudioTrack(
            audioId = docId,
            spotifyTrackId = data["spotifyTrackId"] as? String,
            isrc = data["isrc"] as? String,
            title = data["title"] as? String ?: "",
            artist = data["artist"] as? String ?: "",
            album = data["album"] as? String ?: "",
            audioUrl = audioUrl,
            durationMs = (data["durationMs"] as? Number)?.toLong() ?: 0L,
            artworkUrl = data["artworkUrl"] as? String ?: "",
            source = data["source"] as? String ?: "Firestore",
            isAvailable = data["isAvailable"] as? Boolean ?: true
        )
    }
}
