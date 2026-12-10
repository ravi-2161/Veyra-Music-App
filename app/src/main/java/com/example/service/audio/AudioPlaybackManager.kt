package com.example.service.audio

import android.app.PendingIntent
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.Looper
import android.util.Log
import android.view.KeyEvent
import androidx.core.content.ContextCompat
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.ForwardingPlayer
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.session.MediaSession
import com.example.MainActivity
import com.example.data.CatalogData
import com.example.data.UserPreferencesRepository
import com.example.model.Song
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Native Android music player engine for Veyra powered by AndroidX Media3 ExoPlayer and MediaSession.
 *
 * Provides:
 * - High-fidelity streaming with HTTP redirects and wake-locks for uninterrupted background audio.
 * - MediaSession integration with system notification, lock screen, and Bluetooth controls.
 * - Hardware button handling (wired headsets, Bluetooth earbuds, AVRCP car audio).
 * - Audio focus management (automatic pause on phone calls, ducking on alerts).
 * - Becoming-noisy headphone disconnect detection with user preference toggles.
 * - Clean synchronization across Compose UI and Android system controllers.
 */
class AudioPlaybackManager(private val context: Context) {
    private val scope = CoroutineScope(Dispatchers.Main + Job())
    private var progressJob: Job? = null
    private var playbackErrorListener: ((String) -> Unit)? = null
    private val prefs = UserPreferencesRepository(context)

    private val _queue = MutableStateFlow(CatalogData.SONGS)
    val queue: StateFlow<List<Song>> = _queue.asStateFlow()

    private val _currentTrackIndex = MutableStateFlow(0)
    val currentTrackIndex: StateFlow<Int> = _currentTrackIndex.asStateFlow()

    private val _currentSong = MutableStateFlow(CatalogData.SONGS.first())
    val currentSong: StateFlow<Song> = _currentSong.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentTimeSec = MutableStateFlow(0)
    val currentTimeSec: StateFlow<Int> = _currentTimeSec.asStateFlow()

    private val _durationSec = MutableStateFlow(CatalogData.SONGS.first().durationSec)
    val durationSec: StateFlow<Int> = _durationSec.asStateFlow()

    private val _isShuffle = MutableStateFlow(false)
    val isShuffle: StateFlow<Boolean> = _isShuffle.asStateFlow()

    private val _isRepeat = MutableStateFlow(false)
    val isRepeat: StateFlow<Boolean> = _isRepeat.asStateFlow()

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _isPlaying.value = isPlaying
            if (isPlaying) {
                startProgressTicker()
                ensureServiceStarted()
            } else {
                stopProgressTicker()
            }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            when (playbackState) {
                Player.STATE_READY -> {
                    val p = getSharedPlayer(context)
                    val durMs = p.duration
                    if (durMs > 0) {
                        _durationSec.value = (durMs / 1000).toInt()
                    }
                }
                Player.STATE_ENDED -> {
                    if (_isRepeat.value) {
                        seekTo(0)
                        resume()
                    } else {
                        skipNext()
                    }
                }
                Player.STATE_IDLE -> {
                    _isPlaying.value = false
                }
                Player.STATE_BUFFERING -> {}
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            Log.w(TAG, "ExoPlayer error occurred: ${error.errorCodeName} (code=${error.errorCode})", error)
            handlePlaybackFailure("Unable to play \"${_currentSong.value.title}\". Please check your connection.")
        }
    }

    private var isReceiverRegistered = false
    private val audioDeviceReceiver = object : BroadcastReceiver() {
        override fun onReceive(c: Context, intent: Intent) {
            when (intent.action) {
                AudioManager.ACTION_AUDIO_BECOMING_NOISY -> {
                    // Headset unplugged or Bluetooth audio route disconnected
                    if (prefs.pauseOnHeadphonesDisconnected) {
                        Log.d(TAG, "Headphones disconnected. Pausing playback per user setting.")
                        pause()
                    }
                }
                BluetoothDevice.ACTION_ACL_CONNECTED -> {
                    // Bluetooth device connected: only resume if user enabled auto-resume
                    if (prefs.resumeOnHeadphonesConnected && !_isPlaying.value) {
                        Log.d(TAG, "Bluetooth device reconnected. Resuming playback per user setting.")
                        resume()
                    }
                }
            }
        }
    }

    init {
        activeInstance = this
        val player = getSharedPlayer(context)
        player.addListener(playerListener)
        registerAudioDeviceReceiver()
    }

    private fun registerAudioDeviceReceiver() {
        if (!isReceiverRegistered) {
            try {
                val filter = IntentFilter().apply {
                    addAction(AudioManager.ACTION_AUDIO_BECOMING_NOISY)
                    addAction(BluetoothDevice.ACTION_ACL_CONNECTED)
                }
                ContextCompat.registerReceiver(
                    context,
                    audioDeviceReceiver,
                    filter,
                    ContextCompat.RECEIVER_EXPORTED
                )
                isReceiverRegistered = true
            } catch (e: Exception) {
                Log.w(TAG, "Failed to register audio device receiver", e)
            }
        }
    }

    private fun unregisterAudioDeviceReceiver() {
        if (isReceiverRegistered) {
            try {
                context.unregisterReceiver(audioDeviceReceiver)
            } catch (_: Exception) {}
            isReceiverRegistered = false
        }
    }

    fun setOnPlaybackErrorListener(listener: (String) -> Unit) {
        playbackErrorListener = listener
    }

    /** Synchronizes URLs fetched asynchronously by the catalog/API layer into the queue. */
    fun updateCatalog(songs: List<Song>) {
        if (songs.isEmpty()) return
        val byId = songs.associateBy { it.id }
        _queue.value = _queue.value.map { queued -> byId[queued.id] ?: queued }

        val current = _currentSong.value
        byId[current.id]?.let { updated ->
            _currentSong.value = updated
            _durationSec.value = updated.durationSec
        }
    }

    fun playSong(song: Song) {
        val currentQueue = _queue.value.toMutableList()
        val idx = currentQueue.indexOfFirst { it.id == song.id }

        if (idx >= 0) {
            currentQueue[idx] = song
            _currentTrackIndex.value = idx
        } else {
            currentQueue.add(0, song)
            _currentTrackIndex.value = 0
        }

        _queue.value = currentQueue
        _currentSong.value = song
        _durationSec.value = song.durationSec
        _currentTimeSec.value = 0
        startPlayback(song)
    }

    fun playPlaylist(songs: List<Song>, startIndex: Int = 0) {
        // Enforce Queue Requirement: Never add unavailable tracks to the active playback queue
        val playableSongs = songs.filter {
            !it.streamUrl.isNullOrBlank() || CatalogData.SONGS.any { cat -> cat.id == it.id || cat.title.equals(it.title, ignoreCase = true) }
        }
        if (playableSongs.isEmpty()) {
            handlePlaybackFailure("No playable audio tracks found in this playlist.")
            return
        }
        _queue.value = playableSongs
        val validIndex = startIndex.coerceIn(0, playableSongs.lastIndex)
        _currentTrackIndex.value = validIndex
        val target = playableSongs[validIndex]
        _currentSong.value = target
        _durationSec.value = target.durationSec
        _currentTimeSec.value = 0
        startPlayback(target)
    }

    fun shufflePlaylist(songs: List<Song>) {
        if (songs.isEmpty()) return
        _isShuffle.value = true
        playPlaylist(songs.shuffled(), 0)
    }

    private fun startPlayback(song: Song) {
        stopProgressTicker()

        // Fallback to local catalog if the provided song instance lacks streamUrl
        val stream = song.streamUrl?.trim()
            ?.ifEmpty { null }
            ?: CatalogData.SONGS.find { it.id == song.id || it.title.equals(song.title, ignoreCase = true) }?.streamUrl?.trim()

        if (stream.isNullOrEmpty()) {
            handlePlaybackFailure("No playable audio source is available for \"${song.title}\".")
            return
        }

        try {
            val player = getSharedPlayer(context)

            val metadataBuilder = MediaMetadata.Builder()
                .setTitle(song.title)
                .setArtist(song.artist)
                .setAlbumTitle(song.album.ifBlank { "Single" })

            if (song.artworkUrl.isNotBlank()) {
                try {
                    metadataBuilder.setArtworkUri(Uri.parse(song.artworkUrl))
                } catch (_: Exception) {}
            }

            val mediaItem = MediaItem.Builder()
                .setMediaId(song.id)
                .setUri(Uri.parse(stream))
                .setMediaMetadata(metadataBuilder.build())
                .build()

            // Prepare and start player smoothly
            player.setMediaItem(mediaItem, /* resetPosition = */ true)
            player.prepare()
            player.play()

            _isPlaying.value = true
            _currentTimeSec.value = 0
            startProgressTicker()
            ensureServiceStarted()
        } catch (e: Exception) {
            Log.w(TAG, "Stream load failed for ${song.title}", e)
            handlePlaybackFailure("Unable to start \"${song.title}\".")
        }
    }

    private fun handlePlaybackFailure(message: String) {
        _isPlaying.value = false
        stopProgressTicker()
        try {
            getSharedPlayer(context).stop()
        } catch (_: Exception) {}
        playbackErrorListener?.invoke(message)
    }

    private fun startProgressTicker() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive && _isPlaying.value) {
                delay(500)
                try {
                    val p = getSharedPlayer(context)
                    if (p.isPlaying) {
                        _currentTimeSec.value = (p.currentPosition / 1000).toInt()
                    }
                } catch (_: Exception) {}
            }
        }
    }

    private fun stopProgressTicker() {
        progressJob?.cancel()
        progressJob = null
    }

    fun togglePlayPause() {
        if (_isPlaying.value) pause() else resume()
    }

    fun pause() {
        try {
            val p = getSharedPlayer(context)
            if (p.isPlaying) p.pause()
        } catch (_: Exception) {}
        _isPlaying.value = false
        stopProgressTicker()
    }

    fun resume() {
        try {
            val p = getSharedPlayer(context)
            if (p.playbackState == Player.STATE_IDLE) {
                startPlayback(_currentSong.value)
                return
            }
            p.play()
            _isPlaying.value = true
            startProgressTicker()
            ensureServiceStarted()
        } catch (_: Exception) {
            startPlayback(_currentSong.value)
        }
    }

    fun seekTo(seconds: Int) {
        val clamped = seconds.coerceIn(0, _durationSec.value)
        _currentTimeSec.value = clamped
        try {
            getSharedPlayer(context).seekTo(clamped * 1000L)
        } catch (_: Exception) {}
    }

    fun skipNext() {
        val q = _queue.value
        if (q.isEmpty()) return
        val nextIndex = if (_isShuffle.value) {
            q.indices.random()
        } else {
            (_currentTrackIndex.value + 1) % q.size
        }
        selectAndPlay(nextIndex)
    }

    fun skipPrev() {
        val q = _queue.value
        if (q.isEmpty()) return
        if (_currentTimeSec.value > 4) {
            seekTo(0)
            return
        }
        val previousIndex = if (_currentTrackIndex.value == 0) q.lastIndex else _currentTrackIndex.value - 1
        selectAndPlay(previousIndex)
    }

    private fun selectAndPlay(index: Int) {
        val q = _queue.value
        if (index !in q.indices) return
        _currentTrackIndex.value = index
        val song = q[index]
        _currentSong.value = song
        _durationSec.value = song.durationSec
        _currentTimeSec.value = 0
        startPlayback(song)
    }

    fun toggleShuffle() {
        _isShuffle.value = !_isShuffle.value
    }

    fun toggleRepeat() {
        _isRepeat.value = !_isRepeat.value
    }

    fun playNext() = skipNext()
    fun playPrevious() = skipPrev()

    private fun ensureServiceStarted() {
        try {
            val intent = Intent(context.applicationContext, VeyraMediaPlaybackService::class.java)
            context.applicationContext.startService(intent)
        } catch (e: Exception) {
            Log.w(TAG, "Could not start VeyraMediaPlaybackService", e)
        }
    }

    fun cleanUp() {
        stopProgressTicker()
        unregisterAudioDeviceReceiver()
        try {
            val p = getSharedPlayer(context)
            p.removeListener(playerListener)
        } catch (_: Exception) {}
    }

    companion object {
        private const val TAG = "AudioPlaybackManager"

        @Volatile
        private var sharedPlayer: ExoPlayer? = null

        @Volatile
        private var sharedSession: MediaSession? = null

        @Volatile
        private var activeInstance: AudioPlaybackManager? = null

        fun getActiveInstance(): AudioPlaybackManager? = activeInstance

        fun getSharedPlayer(context: Context): ExoPlayer {
            return sharedPlayer ?: synchronized(this) {
                sharedPlayer ?: createExoPlayer(context.applicationContext).also {
                    sharedPlayer = it
                }
            }
        }

        private fun createExoPlayer(appContext: Context): ExoPlayer {
            val httpDataSourceFactory = DefaultHttpDataSource.Factory()
                .setUserAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                .setAllowCrossProtocolRedirects(true)
                .setConnectTimeoutMs(15000)
                .setReadTimeoutMs(15000)

            val dataSourceFactory = DefaultDataSource.Factory(appContext, httpDataSourceFactory)
            val mediaSourceFactory = DefaultMediaSourceFactory(dataSourceFactory)

            val audioAttributes = AudioAttributes.Builder()
                .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                .setUsage(C.USAGE_MEDIA)
                .build()

            return ExoPlayer.Builder(appContext)
                .setLooper(Looper.getMainLooper())
                .setMediaSourceFactory(mediaSourceFactory)
                .setAudioAttributes(audioAttributes, /* handleAudioFocus = */ true)
                .setHandleAudioBecomingNoisy(false)
                .setWakeMode(C.WAKE_MODE_LOCAL)
                .build()
        }

        fun getSharedSession(serviceContext: Context, player: Player): MediaSession {
            return sharedSession ?: synchronized(this) {
                sharedSession ?: createMediaSession(serviceContext, player).also {
                    sharedSession = it
                }
            }
        }

        private fun createMediaSession(context: Context, rawPlayer: Player): MediaSession {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

            // Forwarding player intercepts system/Bluetooth headset/notification skip commands
            val forwardingPlayer = object : ForwardingPlayer(rawPlayer) {
                override fun seekToNext() {
                    activeInstance?.skipNext() ?: super.seekToNext()
                }

                override fun seekToNextMediaItem() {
                    activeInstance?.skipNext() ?: super.seekToNextMediaItem()
                }

                override fun seekToPrevious() {
                    activeInstance?.skipPrev() ?: super.seekToPrevious()
                }

                override fun seekToPreviousMediaItem() {
                    activeInstance?.skipPrev() ?: super.seekToPreviousMediaItem()
                }
            }

            val sessionCallback = object : MediaSession.Callback {
                override fun onMediaButtonEvent(
                    session: MediaSession,
                    controllerInfo: MediaSession.ControllerInfo,
                    intent: Intent
                ): Boolean {
                    val event: KeyEvent? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(Intent.EXTRA_KEY_EVENT, KeyEvent::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra(Intent.EXTRA_KEY_EVENT)
                    }

                    if (event != null && event.action == KeyEvent.ACTION_DOWN) {
                        when (event.keyCode) {
                            KeyEvent.KEYCODE_MEDIA_NEXT -> {
                                activeInstance?.skipNext()
                                return true
                            }
                            KeyEvent.KEYCODE_MEDIA_PREVIOUS -> {
                                activeInstance?.skipPrev()
                                return true
                            }
                            KeyEvent.KEYCODE_MEDIA_PLAY -> {
                                activeInstance?.resume()
                                return true
                            }
                            KeyEvent.KEYCODE_MEDIA_PAUSE -> {
                                activeInstance?.pause()
                                return true
                            }
                            KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
                            KeyEvent.KEYCODE_HEADSETHOOK -> {
                                activeInstance?.togglePlayPause()
                                return true
                            }
                        }
                    }
                    return super.onMediaButtonEvent(session, controllerInfo, intent)
                }
            }

            return MediaSession.Builder(context, forwardingPlayer)
                .setCallback(sessionCallback)
                .setSessionActivity(pendingIntent)
                .setId("veyra_media_session")
                .build()
        }

        fun releasePlayerAndSession() {
            try {
                sharedSession?.release()
                sharedSession = null
            } catch (_: Exception) {}

            try {
                sharedPlayer?.release()
                sharedPlayer = null
            } catch (_: Exception) {}
        }
    }
}
