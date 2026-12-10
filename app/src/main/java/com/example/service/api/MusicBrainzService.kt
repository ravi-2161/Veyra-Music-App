package com.example.service.api

import android.util.Log
import com.example.model.MusicBrainzArtist
import com.example.model.MusicBrainzRelease
import com.example.model.MusicBrainzReleaseGroup
import com.example.model.MusicBrainzTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

class MusicBrainzService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    private val userAgent = "VeyraMusic/1.0.0 ( contact@veyramusic.com )"
    private val rateLimitMutex = Mutex()
    private var lastRequestTimestamp = 0L

    private suspend fun throttle() {
        rateLimitMutex.withLock {
            val now = System.currentTimeMillis()
            val timeSinceLast = now - lastRequestTimestamp
            if (timeSinceLast < 850L) {
                delay(850L - timeSinceLast)
            }
            lastRequestTimestamp = System.currentTimeMillis()
        }
    }

    private fun formatDurationMs(ms: Long): String {
        if (ms <= 0L) return "--:--"
        val totalSec = ms / 1000
        val m = totalSec / 60
        val s = totalSec % 60
        return "%d:%02d".format(m, s)
    }

    suspend fun searchArtists(
        query: String,
        limit: Int = 20,
        offset: Int = 0
    ): Result<List<MusicBrainzArtist>> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) {
            return@withContext Result.success(emptyList())
        }

        try {
            throttle()
            // MusicBrainz Lucene query syntax
            val encodedQuery = URLEncoder.encode("artist:\"$trimmed\" OR artist:$trimmed OR \"$trimmed\"", "UTF-8")
            val url = "https://musicbrainz.org/ws/2/artist/?query=$encodedQuery&fmt=json&limit=$limit&offset=$offset"

            val request = Request.Builder()
                .url(url)
                .header("User-Agent", userAgent)
                .header("Accept", "application/json")
                .get()
                .build()

            val response = client.newCall(request).execute()
            val code = response.code
            val body = response.body?.string() ?: ""

            if (!response.isSuccessful) {
                if (code == 429 || code == 503) {
                    return@withContext Result.failure(Exception("MusicBrainz rate limit reached. Please try again in a moment."))
                }
                return@withContext Result.failure(Exception("MusicBrainz API error (HTTP $code)"))
            }

            val json = JSONObject(body)
            val artistsArray = json.optJSONArray("artists") ?: JSONArray()
            val results = mutableListOf<MusicBrainzArtist>()

            for (i in 0 until artistsArray.length()) {
                val artistObj = artistsArray.optJSONObject(i) ?: continue
                val id = artistObj.optString("id", "")
                val name = artistObj.optString("name", "")
                if (id.isBlank() || name.isBlank()) continue

                val sortName = artistObj.optString("sort-name", name)
                val country = artistObj.optString("country", "")
                val areaObj = artistObj.optJSONObject("area")
                val area = areaObj?.optString("name", "") ?: ""
                val type = artistObj.optString("type", "Artist")
                val disambiguation = artistObj.optString("disambiguation", "")
                val score = artistObj.optInt("score", 100)

                val lifeSpanObj = artistObj.optJSONObject("life-span")
                val begin = lifeSpanObj?.optString("begin", "") ?: ""
                val end = lifeSpanObj?.optString("end", "") ?: ""
                val ended = lifeSpanObj?.optBoolean("ended", false) ?: false

                val lifeSpanText = when {
                    begin.isNotBlank() && end.isNotBlank() -> "$begin – $end"
                    begin.isNotBlank() && !ended -> "Active since $begin"
                    begin.isNotBlank() -> "Began $begin"
                    else -> ""
                }

                results.add(
                    MusicBrainzArtist(
                        mbid = id,
                        name = name,
                        sortName = sortName,
                        country = country,
                        area = area,
                        artistType = type,
                        disambiguation = disambiguation,
                        musicbrainzUrl = "https://musicbrainz.org/artist/$id",
                        lifeSpan = lifeSpanText,
                        isEnded = ended,
                        score = score,
                        lastFetchedAt = System.currentTimeMillis()
                    )
                )
            }

            Result.success(results)
        } catch (e: Exception) {
            Log.e("MusicBrainzService", "Artist search failed: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun getArtistReleaseGroups(
        artistMbid: String,
        type: String? = null,
        limit: Int = 50,
        offset: Int = 0
    ): Result<List<MusicBrainzReleaseGroup>> = withContext(Dispatchers.IO) {
        if (artistMbid.isBlank()) return@withContext Result.success(emptyList())

        try {
            throttle()
            val typeParam = if (!type.isNullOrBlank()) "&type=${type.lowercase()}" else ""
            val url = "https://musicbrainz.org/ws/2/release-group/?artist=$artistMbid$typeParam&fmt=json&limit=$limit&offset=$offset"

            val request = Request.Builder()
                .url(url)
                .header("User-Agent", userAgent)
                .header("Accept", "application/json")
                .get()
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                return@withContext Result.failure(Exception("MusicBrainz error (HTTP ${response.code})"))
            }

            val body = response.body?.string() ?: ""
            val json = JSONObject(body)
            val releaseGroups = json.optJSONArray("release-groups") ?: JSONArray()
            val list = mutableListOf<MusicBrainzReleaseGroup>()

            for (i in 0 until releaseGroups.length()) {
                val rg = releaseGroups.optJSONObject(i) ?: continue
                val id = rg.optString("id", "")
                val title = rg.optString("title", "")
                if (id.isBlank() || title.isBlank()) continue

                val primaryType = rg.optString("primary-type", "Album")
                val firstReleaseDate = rg.optString("first-release-date", "")

                val secondaryArray = rg.optJSONArray("secondary-types") ?: JSONArray()
                val secondaryTypes = mutableListOf<String>()
                for (j in 0 until secondaryArray.length()) {
                    secondaryTypes.add(secondaryArray.optString(j))
                }

                val artistCreditArray = rg.optJSONArray("artist-credit")
                val artistCredit = if (artistCreditArray != null && artistCreditArray.length() > 0) {
                    artistCreditArray.optJSONObject(0)?.optString("name", "") ?: ""
                } else ""

                val coverUrl = "https://coverartarchive.org/release-group/$id/front-250.jpg"

                list.add(
                    MusicBrainzReleaseGroup(
                        mbid = id,
                        title = title,
                        primaryType = primaryType,
                        secondaryTypes = secondaryTypes,
                        firstReleaseDate = firstReleaseDate,
                        artistCredit = artistCredit,
                        coverArtUrl = coverUrl,
                        lastFetchedAt = System.currentTimeMillis()
                    )
                )
            }

            Result.success(list)
        } catch (e: Exception) {
            Log.e("MusicBrainzService", "getArtistReleaseGroups failed: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun getReleaseGroupReleases(
        releaseGroupMbid: String
    ): Result<List<MusicBrainzRelease>> = withContext(Dispatchers.IO) {
        if (releaseGroupMbid.isBlank()) return@withContext Result.success(emptyList())

        try {
            throttle()
            val url = "https://musicbrainz.org/ws/2/release-group/$releaseGroupMbid?inc=releases&fmt=json"

            val request = Request.Builder()
                .url(url)
                .header("User-Agent", userAgent)
                .header("Accept", "application/json")
                .get()
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                return@withContext Result.failure(Exception("MusicBrainz error (HTTP ${response.code})"))
            }

            val body = response.body?.string() ?: ""
            val json = JSONObject(body)
            val releasesArray = json.optJSONArray("releases") ?: JSONArray()
            val list = mutableListOf<MusicBrainzRelease>()

            for (i in 0 until releasesArray.length()) {
                val rel = releasesArray.optJSONObject(i) ?: continue
                val id = rel.optString("id", "")
                val title = rel.optString("title", "")
                val date = rel.optString("date", "")
                val country = rel.optString("country", "")
                val trackCount = rel.optInt("track-count", 0)

                list.add(
                    MusicBrainzRelease(
                        mbid = id,
                        title = title,
                        date = date,
                        country = country,
                        trackCount = trackCount,
                        lastFetchedAt = System.currentTimeMillis()
                    )
                )
            }

            Result.success(list)
        } catch (e: Exception) {
            Log.e("MusicBrainzService", "getReleaseGroupReleases failed: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun getReleaseTracks(
        releaseMbid: String
    ): Result<List<MusicBrainzTrack>> = withContext(Dispatchers.IO) {
        if (releaseMbid.isBlank()) return@withContext Result.success(emptyList())

        try {
            throttle()
            val url = "https://musicbrainz.org/ws/2/release/$releaseMbid?inc=recordings+artist-credits&fmt=json"

            val request = Request.Builder()
                .url(url)
                .header("User-Agent", userAgent)
                .header("Accept", "application/json")
                .get()
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                return@withContext Result.failure(Exception("MusicBrainz error (HTTP ${response.code})"))
            }

            val body = response.body?.string() ?: ""
            val json = JSONObject(body)
            val mediaArray = json.optJSONArray("media") ?: JSONArray()
            val trackList = mutableListOf<MusicBrainzTrack>()

            for (m in 0 until mediaArray.length()) {
                val media = mediaArray.optJSONObject(m) ?: continue
                val discNumber = media.optInt("position", m + 1)
                val tracksArray = media.optJSONArray("tracks") ?: JSONArray()

                for (t in 0 until tracksArray.length()) {
                    val track = tracksArray.optJSONObject(t) ?: continue
                    val trackId = track.optString("id", "")
                    val position = track.optInt("position", t + 1)
                    val title = track.optString("title", "")
                    val lengthMs = track.optLong("length", 0L)

                    val rec = track.optJSONObject("recording")
                    val recId = rec?.optString("id", trackId) ?: trackId
                    val recTitle = rec?.optString("title", title) ?: title
                    val recLength = if (lengthMs > 0L) lengthMs else (rec?.optLong("length", 0L) ?: 0L)

                    val artistCreditArray = track.optJSONArray("artist-credit")
                    val artistCredit = if (artistCreditArray != null && artistCreditArray.length() > 0) {
                        artistCreditArray.optJSONObject(0)?.optString("name", "") ?: ""
                    } else ""

                    trackList.add(
                        MusicBrainzTrack(
                            mbid = recId,
                            title = recTitle.ifBlank { title },
                            lengthMs = recLength,
                            formattedDuration = formatDurationMs(recLength),
                            position = position,
                            discNumber = discNumber,
                            artistCredit = artistCredit,
                            lastFetchedAt = System.currentTimeMillis()
                        )
                    )
                }
            }

            Result.success(trackList)
        } catch (e: Exception) {
            Log.e("MusicBrainzService", "getReleaseTracks failed: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun getArtistRecordings(
        artistMbid: String,
        limit: Int = 30,
        offset: Int = 0
    ): Result<List<MusicBrainzTrack>> = withContext(Dispatchers.IO) {
        if (artistMbid.isBlank()) return@withContext Result.success(emptyList())

        try {
            throttle()
            val url = "https://musicbrainz.org/ws/2/recording/?artist=$artistMbid&fmt=json&limit=$limit&offset=$offset"

            val request = Request.Builder()
                .url(url)
                .header("User-Agent", userAgent)
                .header("Accept", "application/json")
                .get()
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                return@withContext Result.failure(Exception("MusicBrainz error (HTTP ${response.code})"))
            }

            val body = response.body?.string() ?: ""
            val json = JSONObject(body)
            val recordingsArray = json.optJSONArray("recordings") ?: JSONArray()
            val list = mutableListOf<MusicBrainzTrack>()

            for (i in 0 until recordingsArray.length()) {
                val rec = recordingsArray.optJSONObject(i) ?: continue
                val id = rec.optString("id", "")
                val title = rec.optString("title", "")
                if (id.isBlank() || title.isBlank()) continue

                val lengthMs = rec.optLong("length", 0L)
                val artistCreditArray = rec.optJSONArray("artist-credit")
                val artistCredit = if (artistCreditArray != null && artistCreditArray.length() > 0) {
                    artistCreditArray.optJSONObject(0)?.optString("name", "") ?: ""
                } else ""

                list.add(
                    MusicBrainzTrack(
                        mbid = id,
                        title = title,
                        lengthMs = lengthMs,
                        formattedDuration = formatDurationMs(lengthMs),
                        position = i + 1,
                        artistCredit = artistCredit,
                        lastFetchedAt = System.currentTimeMillis()
                    )
                )
            }

            Result.success(list)
        } catch (e: Exception) {
            Log.e("MusicBrainzService", "getArtistRecordings failed: ${e.message}", e)
            Result.failure(e)
        }
    }
}
