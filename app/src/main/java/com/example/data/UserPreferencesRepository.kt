package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.AudioQuality
import com.example.model.Playlist
import org.json.JSONArray
import org.json.JSONObject

class UserPreferencesRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("veyra_preferences", Context.MODE_PRIVATE)

    var currentThemeId: String
        get() = prefs.getString("current_theme_id", "neon-green") ?: "neon-green"
        set(value) = prefs.edit().putString("current_theme_id", value).apply()

    var audioQuality: AudioQuality
        get() = AudioQuality.fromBitrate(prefs.getString("audio_quality", "320kbps") ?: "320kbps")
        set(value) = prefs.edit().putString("audio_quality", value.bitrate).apply()

    var userName: String
        get() = prefs.getString("user_name", "") ?: ""
        set(value) = prefs.edit().putString("user_name", value).apply()

    var userEmail: String
        get() = prefs.getString("user_email", "") ?: ""
        set(value) = prefs.edit().putString("user_email", value).apply()

    var isAuthenticated: Boolean
        get() = prefs.getBoolean("is_authenticated", false)
        set(value) = prefs.edit().putBoolean("is_authenticated", value).apply()

    var isOledBlackMode: Boolean
        get() = prefs.getBoolean("is_oled_black_mode", true)
        set(value) = prefs.edit().putBoolean("is_oled_black_mode", value).apply()

    var isGaplessPlayback: Boolean
        get() = prefs.getBoolean("is_gapless_playback", true)
        set(value) = prefs.edit().putBoolean("is_gapless_playback", value).apply()

    var pauseOnHeadphonesDisconnected: Boolean
        get() = prefs.getBoolean("pause_on_headphones_disconnected", true)
        set(value) = prefs.edit().putBoolean("pause_on_headphones_disconnected", value).apply()

    var resumeOnHeadphonesConnected: Boolean
        get() = prefs.getBoolean("resume_on_headphones_connected", false)
        set(value) = prefs.edit().putBoolean("resume_on_headphones_connected", value).apply()

    var crossfadeSeconds: Int
        get() = prefs.getInt("crossfade_seconds", 4)
        set(value) = prefs.edit().putInt("crossfade_seconds", value).apply()

    fun getLikedSongIds(): List<String> {
        val set = prefs.getStringSet("liked_song_ids", emptySet())
        return set?.toList() ?: emptyList()
    }

    fun toggleLikedSong(songId: String): Boolean {
        val current = getLikedSongIds().toMutableSet()
        val isLiked = if (current.contains(songId)) {
            current.remove(songId)
            false
        } else {
            current.add(songId)
            true
        }
        prefs.edit().putStringSet("liked_song_ids", current).apply()
        return isLiked
    }

    fun getCustomPlaylists(): List<Playlist> {
        val jsonStr = prefs.getString("custom_playlists", null) ?: return emptyList()
        return try {
            val jsonArray = JSONArray(jsonStr)
            val list = mutableListOf<Playlist>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val id = obj.getString("id")
                // Filter out any legacy hardcoded default playlists
                if (id.startsWith("pl-")) continue
                val songIdsArray = obj.optJSONArray("songIds")
                val songIds = mutableListOf<String>()
                if (songIdsArray != null) {
                    for (j in 0 until songIdsArray.length()) {
                        songIds.add(songIdsArray.getString(j))
                    }
                }
                list.add(
                    Playlist(
                        id = id,
                        title = obj.getString("title"),
                        description = obj.optString("description", ""),
                        coverUrl = obj.optString(
                            "coverUrl",
                            "https://images.unsplash.com/photo-1514525253161-7a46d19cd819?auto=format&fit=crop&w=600&q=80"
                        ),
                        songIds = songIds,
                        creator = obj.optString("creator", userName),
                        isCustom = true
                    )
                )
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun addCustomPlaylist(title: String, description: String, initialSongs: List<String>): Playlist {
        val current = getCustomPlaylists().toMutableList()
        val newPlaylist = Playlist(
            id = "custom-pl-${System.currentTimeMillis()}",
            title = title,
            description = if (description.isNotBlank()) description else "Created by you • Private Playlist",
            coverUrl = "https://images.unsplash.com/photo-1514525253161-7a46d19cd819?auto=format&fit=crop&w=600&q=80",
            songIds = initialSongs,
            creator = userName,
            isCustom = true
        )
        current.add(0, newPlaylist)
        saveCustomPlaylists(current)
        return newPlaylist
    }

    fun addSongToPlaylist(playlistId: String, songId: String): Boolean {
        val current = getCustomPlaylists().toMutableList()
        val index = current.indexOfFirst { it.id == playlistId }
        if (index != -1) {
            val target = current[index]
            if (!target.songIds.contains(songId)) {
                val updated = target.copy(songIds = target.songIds + songId)
                current[index] = updated
                saveCustomPlaylists(current)
                return true
            }
            return false // Already present
        }
        return false
    }

    fun removeSongFromPlaylist(playlistId: String, songId: String): Boolean {
        val current = getCustomPlaylists().toMutableList()
        val index = current.indexOfFirst { it.id == playlistId }
        if (index != -1) {
            val target = current[index]
            val updated = target.copy(songIds = target.songIds.filter { it != songId })
            current[index] = updated
            saveCustomPlaylists(current)
            return true
        }
        return false
    }

    private fun saveCustomPlaylists(playlists: List<Playlist>) {
        val jsonArray = JSONArray()
        for (pl in playlists) {
            val obj = JSONObject()
            obj.put("id", pl.id)
            obj.put("title", pl.title)
            obj.put("description", pl.description)
            obj.put("coverUrl", pl.coverUrl)
            obj.put("creator", pl.creator)
            obj.put("isCustom", pl.isCustom)
            val songsArr = JSONArray()
            for (sid in pl.songIds) {
                songsArr.put(sid)
            }
            obj.put("songIds", songsArr)
            jsonArray.put(obj)
        }
        prefs.edit().putString("custom_playlists", jsonArray.toString()).apply()
    }

    fun getRecentSearches(): List<String> {
        val jsonStr = prefs.getString("recent_searches_list", null) ?: return emptyList()
        return try {
            val arr = JSONArray(jsonStr)
            val list = mutableListOf<String>()
            for (i in 0 until arr.length()) {
                val q = arr.getString(i).trim()
                if (q.isNotBlank()) list.add(q)
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun addRecentSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return
        val current = getRecentSearches().toMutableList()
        current.removeAll { it.equals(trimmed, ignoreCase = true) }
        current.add(0, trimmed)
        val limited = current.take(10)
        val arr = JSONArray()
        for (q in limited) {
            arr.put(q)
        }
        prefs.edit().putString("recent_searches_list", arr.toString()).apply()
    }

    fun removeRecentSearch(query: String) {
        val current = getRecentSearches().toMutableList()
        current.removeAll { it.equals(query.trim(), ignoreCase = true) }
        val arr = JSONArray()
        for (q in current) {
            arr.put(q)
        }
        prefs.edit().putString("recent_searches_list", arr.toString()).apply()
    }

    fun clearRecentSearches() {
        prefs.edit().remove("recent_searches_list").apply()
    }

    private val defaultMbids = mapOf(
        "anirudh" to "4094bb9a-76cc-4d37-9755-9ea3c7e77a2d",
        "anirudh ravichander" to "4094bb9a-76cc-4d37-9755-9ea3c7e77a2d",
        "a. r. rahman" to "e0bba708-bdd3-478d-84ea-c706413d902e",
        "ar rahman" to "e0bba708-bdd3-478d-84ea-c706413d902e",
        "a r rahman" to "e0bba708-bdd3-478d-84ea-c706413d902e",
        "ilaiyaraaja" to "f338d8f0-32df-4200-a615-534d708307db",
        "ilayaraja" to "f338d8f0-32df-4200-a615-534d708307db",
        "harris jayaraj" to "2fa6bbf0-8914-436f-b2df-09fae48fdbff",
        "sid sriram" to "a07cb2ad-1f87-4ca7-b248-cb586e969d72",
        "yuvan shankar raja" to "5a964a32-15f1-4df2-a392-f0ba29ba51fb",
        "santhosh narayanan" to "b672a9df-6d0c-4ddf-94d0-406a19f2ba67",
        "s. p. balasubrahmanyam" to "fc290943-7f3c-4cfd-965d-209ff92f98e8",
        "spb" to "fc290943-7f3c-4cfd-965d-209ff92f98e8",
        "k. s. chithra" to "65cfda54-f903-455b-8692-75d8624be2fb",
        "shreya ghoshal" to "e6978434-d3a9-4b68-b769-cf4d207fba6b"
    )

    fun getArtistMbid(artistName: String): String? {
        val key = "mbid_" + artistName.trim().lowercase()
        return prefs.getString(key, null) ?: defaultMbids[artistName.trim().lowercase()]
    }

    fun saveArtistMbid(artistName: String, mbid: String) {
        val key = "mbid_" + artistName.trim().lowercase()
        prefs.edit().putString(key, mbid.trim()).apply()
    }
}

