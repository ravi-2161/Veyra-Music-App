package com.example.service.audio

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.example.R

/**
 * AndroidX Media3 MediaSessionService that provides:
 * 1. Native lock-screen & notification media controls with artwork and transport actions.
 * 2. Background audio playback foreground service lifecycle.
 * 3. Bluetooth headset, earbud, and car audio system MediaSession command routing.
 */
class VeyraMediaPlaybackService : MediaSessionService() {

    private var mediaSession: MediaSession? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()

        try {
            val player = AudioPlaybackManager.getSharedPlayer(applicationContext)
            mediaSession = AudioPlaybackManager.getSharedSession(this, player)

            val notificationProvider = DefaultMediaNotificationProvider.Builder(this)
                .setChannelId(NOTIFICATION_CHANNEL_ID)
                .setChannelName(R.string.app_name)
                .build()
            setMediaNotificationProvider(notificationProvider)
            Log.d(TAG, "VeyraMediaPlaybackService initialized successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize MediaSession in service", e)
        }
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaSession?.player
        // If not playing or queue is empty when app task is swiped away, release and stop service
        if (player == null || !player.playWhenReady || player.mediaItemCount == 0) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        Log.d(TAG, "VeyraMediaPlaybackService onDestroy")
        try {
            mediaSession?.run {
                release()
                mediaSession = null
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error releasing mediaSession on service destroy", e)
        }
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            if (notificationManager != null && notificationManager.getNotificationChannel(NOTIFICATION_CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    NOTIFICATION_CHANNEL_ID,
                    getString(R.string.app_name),
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Veyra Background Media Playback"
                    setShowBadge(false)
                }
                notificationManager.createNotificationChannel(channel)
            }
        }
    }

    companion object {
        private const val TAG = "VeyraPlaybackService"
        const val NOTIFICATION_CHANNEL_ID = "veyra_media_playback_channel"
    }
}
