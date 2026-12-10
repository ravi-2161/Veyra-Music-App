package com.example.data

import android.util.Log
import com.example.model.Playlist
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

class FirestoreSyncRepository {
    private val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    private val currentUserId: String?
        get() = auth.currentUser?.uid

    suspend fun saveLikedSong(songId: String, isLiked: Boolean) {
        val uid = currentUserId ?: return
        try {
            val docRef = firestore.collection("users").document(uid)
            if (isLiked) {
                docRef.set(
                    mapOf("likedSongIds" to FieldValue.arrayUnion(songId)),
                    SetOptions.merge()
                ).await()
            } else {
                docRef.set(
                    mapOf("likedSongIds" to FieldValue.arrayRemove(songId)),
                    SetOptions.merge()
                ).await()
            }
        } catch (e: Exception) {
            Log.w("FirestoreSyncRepository", "Failed to sync liked song to Firestore: ${e.message}")
        }
    }

    suspend fun loadRemoteLikedSongs(): List<String>? {
        val uid = currentUserId ?: return null
        return try {
            val snapshot = firestore.collection("users").document(uid).get().await()
            val list = snapshot.get("likedSongIds") as? List<*>
            list?.filterIsInstance<String>()
        } catch (e: Exception) {
            Log.w("FirestoreSyncRepository", "Failed to fetch remote liked songs: ${e.message}")
            null
        }
    }

    suspend fun savePlaylist(playlist: Playlist) {
        val uid = currentUserId ?: return
        try {
            val data = mapOf(
                "id" to playlist.id,
                "title" to playlist.title,
                "description" to playlist.description,
                "songIds" to playlist.songIds,
                "creator" to playlist.creator,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            firestore.collection("users").document(uid)
                .collection("playlists").document(playlist.id)
                .set(data, SetOptions.merge()).await()
        } catch (e: Exception) {
            Log.w("FirestoreSyncRepository", "Failed to save playlist to Firestore: ${e.message}")
        }
    }

    suspend fun loadRemotePlaylists(): List<Playlist>? {
        val uid = currentUserId ?: return null
        return try {
            val snapshot = firestore.collection("users").document(uid)
                .collection("playlists").get().await()
            snapshot.documents.mapNotNull { doc ->
                val id = doc.getString("id") ?: doc.id
                val title = doc.getString("title") ?: return@mapNotNull null
                val desc = doc.getString("description") ?: ""
                val songIds = (doc.get("songIds") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
                val creator = doc.getString("creator") ?: "You"
                Playlist(
                    id = id,
                    title = title,
                    description = desc,
                    coverUrl = "https://images.unsplash.com/photo-1514525253161-7a46d19cd819?auto=format&fit=crop&w=400&q=80",
                    songIds = songIds,
                    creator = creator,
                    isCustom = true
                )
            }
        } catch (e: Exception) {
            Log.w("FirestoreSyncRepository", "Failed to load remote playlists: ${e.message}")
            null
        }
    }
}
