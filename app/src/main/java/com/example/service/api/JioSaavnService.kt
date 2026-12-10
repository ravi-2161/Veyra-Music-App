package com.example.service.api

import android.os.Build
import android.util.Base64
import android.util.Log
import com.example.data.CatalogData
import com.example.model.Artist
import com.example.model.Playlist
import com.example.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

class JioSaavnService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    private val desKeyBytes = "38346591".toByteArray(Charsets.UTF_8)
    private val userAgent = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"

    private fun decodeHtml(input: String?): String {
        if (input == null) return ""
        return input
            .replace("&quot;", "\"")
            .replace("&#039;", "'")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&copy;", "©")
            .trim()
    }

    private fun formatDuration(seconds: Int): String {
        val m = seconds / 60
        val s = seconds % 60
        return "%d:%02d".format(m, s)
    }

    /**
     * Decrypts the DES-ECB encrypted media stream token from JioSaavn CDN
     * and maps it to the requested bitrate.
     */
    fun decryptMediaUrl(encryptedMediaUrl: String, bitrate: String = "320kbps"): String? {
        if (encryptedMediaUrl.isBlank()) return null
        return try {
            val keySpec = SecretKeySpec(desKeyBytes, "DES")
            val cipher = Cipher.getInstance("DES/ECB/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, keySpec)

            val rawEncrypted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                java.util.Base64.getDecoder().decode(encryptedMediaUrl.trim())
            } else {
                Base64.decode(encryptedMediaUrl.trim(), Base64.DEFAULT)
            }

            val decryptedBytes = cipher.doFinal(rawEncrypted)
            val rawUrl = String(decryptedBytes, Charsets.UTF_8).trim { it <= ' ' || it.code < 32 }
            if (!rawUrl.startsWith("http")) return null

            val qualitySuffix = when (bitrate) {
                "320kbps" -> "_320.mp4"
                "160kbps" -> "_160.mp4"
                "96kbps" -> "_96.mp4"
                "48kbps" -> "_48.mp4"
                else -> "_320.mp4"
            }
            rawUrl.replace(Regex("_(96|160|320)\\.mp4"), qualitySuffix)
                .replace(Regex("_(96|160|320)\\.m4a"), qualitySuffix)
        } catch (e: Exception) {
            Log.w("JioSaavnService", "DES decryption error: ${e.message}")
            null
        }
    }

    private fun mapJsonToSong(item: JSONObject, preferredBitrate: String = "320kbps"): Song {
        val id = item.optString("id", "saavn-${System.currentTimeMillis()}")
        val rawTitle = item.optString("song", item.optString("name", item.optString("title", "Untitled Track")))
        val title = decodeHtml(rawTitle)

        var artistName = item.optString("primary_artists")
        if (artistName.isBlank()) artistName = item.optString("singers")
        if (artistName.isBlank()) artistName = item.optString("music")
        if (artistName.isBlank()) artistName = item.optString("artist")
        if (artistName.isBlank()) artistName = "Unknown Artist"
        artistName = decodeHtml(artistName)

        val albumName = decodeHtml(item.optString("album", ""))
        val durationSec = item.optInt("duration", 210)
        val duration = formatDuration(durationSec)

        val rawImage = item.optString("image", "")
        val artworkUrl = if (rawImage.isNotBlank()) {
            rawImage.replace("150x150", "500x500").replace("50x50", "500x500")
        } else {
            "https://images.unsplash.com/photo-1514525253161-7a46d19cd819?auto=format&fit=crop&w=600&q=80"
        }

        val encryptedMediaUrl = item.optString("encrypted_media_url", "")
        var streamUrl = decryptMediaUrl(encryptedMediaUrl, preferredBitrate)
        if (streamUrl.isNullOrBlank()) {
            streamUrl = item.optString("media_preview_url", null)
        }

        val rawLang = item.optString("language", "Tamil")
        val language = if (rawLang.isNotBlank()) rawLang.replaceFirstChar { it.uppercase() } else "Tamil"

        val lyrics = listOf(
            "$title...",
            "Sung by $artistName",
            "From the album ${albumName.ifBlank { "Veyra Hi-Fi" }}",
            "Music connects hearts across all cultures & borders",
            "Veyra high-fidelity audio stream"
        )

        return Song(
            id = id,
            title = title,
            artist = artistName,
            album = albumName,
            duration = duration,
            durationSec = durationSec,
            language = language,
            genre = "trending",
            artworkUrl = artworkUrl,
            streamUrl = streamUrl,
            lyrics = lyrics
        )
    }

    suspend fun searchSongs(query: String, page: Int = 1, limit: Int = 20, bitrate: String = "320kbps"): List<Song> =
        withContext(Dispatchers.IO) {
            val trimmed = query.trim()
            if (trimmed.isBlank()) return@withContext emptyList()

            // 1. Check local catalog first (on page 1)
            val localMatches = if (page == 1) {
                CatalogData.SONGS.filter {
                    it.title.contains(trimmed, ignoreCase = true) ||
                            it.artist.contains(trimmed, ignoreCase = true) ||
                            it.album.contains(trimmed, ignoreCase = true)
                }
            } else emptyList()

            // 2. Fetch live results from JioSaavn public API for requested page
            val remoteSongs = mutableListOf<Song>()
            try {
                val encoded = URLEncoder.encode(trimmed, "UTF-8")
                val url = "https://www.jiosaavn.com/api.php?__call=search.getResults&_format=json&_marker=0&cc=in&p=$page&n=$limit&q=$encoded"
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", userAgent)
                    .build()
                val response = client.newCall(request).execute()
                val body = response.body?.string()
                if (!body.isNullOrBlank()) {
                    val json = JSONObject(body)
                    val results = json.optJSONArray("results")
                    if (results != null) {
                        for (i in 0 until results.length()) {
                            val item = results.getJSONObject(i)
                            val song = mapJsonToSong(item, bitrate)
                            if (!song.streamUrl.isNullOrBlank()) {
                                remoteSongs.add(song)
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                Log.w("JioSaavnService", "Live search failed: ${e.message}")
            }

            // Combine local catalog (with working streams) and live remote songs, eliminating duplicates
            val combined = (localMatches + remoteSongs).distinctBy { it.title.lowercase().trim() to it.artist.lowercase().trim() }
            if (combined.isNotEmpty()) combined else localMatches
        }

    suspend fun searchGlobal(query: String, page: Int = 1, bitrate: String = "320kbps"): Triple<List<Song>, List<Artist>, List<Playlist>> =
        withContext(Dispatchers.IO) {
            val trimmed = query.trim()
            if (trimmed.isBlank()) return@withContext Triple(emptyList(), emptyList(), emptyList())

            val songs = searchSongs(trimmed, page = page, limit = 20, bitrate = bitrate)

            val localArtists = CatalogData.ARTISTS.filter {
                it.name.contains(trimmed, ignoreCase = true) || it.full.contains(trimmed, ignoreCase = true)
            }
            val localPlaylists = CatalogData.INITIAL_PLAYLISTS.filter {
                it.title.contains(trimmed, ignoreCase = true) || it.description.contains(trimmed, ignoreCase = true)
            }

            val remoteArtists = mutableListOf<Artist>()
            val remotePlaylists = mutableListOf<Playlist>()

            try {
                val encoded = URLEncoder.encode(trimmed, "UTF-8")
                val url = "https://www.jiosaavn.com/api.php?__call=autocomplete.get&_format=json&_marker=0&cc=in&includeMetaTags=1&query=$encoded"
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", userAgent)
                    .build()
                val response = client.newCall(request).execute()
                val body = response.body?.string()
                if (!body.isNullOrBlank()) {
                    val json = JSONObject(body)

                    val artistsObj = json.optJSONObject("artists")
                    val artistsArr = artistsObj?.optJSONArray("data")
                    if (artistsArr != null) {
                        for (i in 0 until artistsArr.length()) {
                            val a = artistsArr.getJSONObject(i)
                            val name = decodeHtml(a.optString("title", a.optString("name", "")))
                            val rawImg = a.optString("image", "")
                            val img = rawImg.replace("50x50", "500x500").replace("150x150", "500x500")
                            remoteArtists.add(
                                Artist(
                                    id = a.optString("id", "artist-$i"),
                                    name = name,
                                    full = decodeHtml(a.optString("description", name)),
                                    image = img.ifBlank { "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=300&q=80" },
                                    followers = "14.2M",
                                    monthlyListeners = "20M"
                                )
                            )
                        }
                    }

                    val playlistsObj = json.optJSONObject("playlists")
                    val playlistsArr = playlistsObj?.optJSONArray("data")
                    if (playlistsArr != null) {
                        for (i in 0 until playlistsArr.length()) {
                            val p = playlistsArr.getJSONObject(i)
                            val title = decodeHtml(p.optString("title", ""))
                            val desc = decodeHtml(p.optString("description", "Veyra Curated"))
                            val rawImg = p.optString("image", "")
                            val img = rawImg.replace("50x50", "500x500").replace("150x150", "500x500")
                            remotePlaylists.add(
                                Playlist(
                                    id = p.optString("id", "pl-$i"),
                                    title = title,
                                    description = desc,
                                    coverUrl = img.ifBlank { "https://images.unsplash.com/photo-1514525253161-7a46d19cd819?auto=format&fit=crop&w=600&q=80" },
                                    songIds = emptyList(),
                                    creator = "JioSaavn"
                                )
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                Log.w("JioSaavnService", "Autocomplete failed: ${e.message}")
            }

            val finalArtists = (localArtists + remoteArtists).distinctBy { it.name.lowercase() }
            val finalPlaylists = (localPlaylists + remotePlaylists).distinctBy { it.title.lowercase() }

            Triple(songs, finalArtists, finalPlaylists)
        }
}
