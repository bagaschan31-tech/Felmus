package com.felmusic.player.playback

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.BitmapFactory
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import android.support.v4.media.MediaMetadataCompat
import android.support.v4.media.session.MediaSessionCompat
import android.support.v4.media.session.PlaybackStateCompat
import com.felmusic.player.FelMusicApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import com.felmusic.player.MainActivity
import com.felmusic.player.R

/**
 * Foreground service that keeps FelMusic playing in the background and
 * shows the media notification (play/pause/next/previous + stop).
 * Playback itself lives in [PlaybackController]; this service only
 * reflects its state and forwards notification actions to it.
 */
class PlaybackService : Service() {

    private var mediaSession: MediaSessionCompat? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var lastNotifiedKey: String? = null

    private val playback: PlaybackController
        get() = (application as FelMusicApp).container.playbackController

    override fun onCreate() {
        super.onCreate()
        createChannel()
        mediaSession = MediaSessionCompat(this, "FelMusicSession").apply {
            setCallback(object : MediaSessionCompat.Callback() {
                override fun onPlay() = playback.play()
                override fun onPause() = playback.pause()
                override fun onSkipToNext() = playback.next()
                override fun onSkipToPrevious() = playback.previous()
                override fun onSeekTo(pos: Long) = playback.seekTo(pos)
                override fun onStop() = stopPlayback()
            })
            isActive = true
        }
        // Reflect track / play-state changes in the notification even while
        // the app UI is in the background (position ticks are ignored).
        serviceScope.launch {
            playback.state.collect { state ->
                val key = "${state.currentTrack?.id}|${state.isPlaying}"
                if (state.hasQueue && key != lastNotifiedKey) {
                    lastNotifiedKey = key
                    showForegroundNotification()
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_TOGGLE -> playback.togglePlayPause()
            ACTION_NEXT -> playback.next()
            ACTION_PREVIOUS -> playback.previous()
            ACTION_STOP -> {
                stopPlayback()
                return START_NOT_STICKY
            }
        }
        showForegroundNotification()
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        serviceScope.cancel()
        mediaSession?.release()
        mediaSession = null
        super.onDestroy()
    }

    private fun stopPlayback() {
        playback.stopAndClear()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun showForegroundNotification() {
        val state = playback.state.value
        val track = state.currentTrack
        updateMediaSession(state)

        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(track?.title ?: "FelMusic")
            .setContentText(
                track?.let { "${it.artist} · ${it.qualityLabel}" } ?: "Feel Every Note."
            )
            .setContentIntent(openIntent)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(state.isPlaying)
            .setOnlyAlertOnce(true)
            .addAction(
                android.R.drawable.ic_media_previous, "Sebelumnya",
                servicePendingIntent(ACTION_PREVIOUS, 1)
            )
            .addAction(
                if (state.isPlaying) android.R.drawable.ic_media_pause
                else android.R.drawable.ic_media_play,
                if (state.isPlaying) "Jeda" else "Putar",
                servicePendingIntent(ACTION_TOGGLE, 2)
            )
            .addAction(
                android.R.drawable.ic_media_next, "Berikutnya",
                servicePendingIntent(ACTION_NEXT, 3)
            )
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel, "Berhenti",
                servicePendingIntent(ACTION_STOP, 4)
            )
            .setStyle(
                androidx.media.app.NotificationCompat.MediaStyle()
                    .setShowActionsInCompactView(0, 1, 2)
                    .setMediaSession(mediaSession?.sessionToken)
            )

        track?.coverPath?.let { path ->
            runCatching { BitmapFactory.decodeFile(path) }.getOrNull()?.let { bitmap ->
                builder.setLargeIcon(bitmap)
            }
        }

        val notification: Notification = builder.build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun updateMediaSession(state: PlayerUiState) {
        val session = mediaSession ?: return
        val track = state.currentTrack
        session.setMetadata(
            MediaMetadataCompat.Builder()
                .putString(MediaMetadataCompat.METADATA_KEY_TITLE, track?.title ?: "FelMusic")
                .putString(MediaMetadataCompat.METADATA_KEY_ARTIST, track?.artist ?: "")
                .putString(MediaMetadataCompat.METADATA_KEY_ALBUM, track?.album ?: "")
                .putLong(MediaMetadataCompat.METADATA_KEY_DURATION, state.durationMs)
                .apply {
                    track?.coverPath?.let { path ->
                        runCatching { BitmapFactory.decodeFile(path) }.getOrNull()?.let {
                            putBitmap(MediaMetadataCompat.METADATA_KEY_ALBUM_ART, it)
                        }
                    }
                }
                .build()
        )
        session.setPlaybackState(
            PlaybackStateCompat.Builder()
                .setActions(
                    PlaybackStateCompat.ACTION_PLAY or PlaybackStateCompat.ACTION_PAUSE or
                        PlaybackStateCompat.ACTION_SKIP_TO_NEXT or
                        PlaybackStateCompat.ACTION_SKIP_TO_PREVIOUS or
                        PlaybackStateCompat.ACTION_SEEK_TO or PlaybackStateCompat.ACTION_STOP
                )
                .setState(
                    if (state.isPlaying) PlaybackStateCompat.STATE_PLAYING
                    else PlaybackStateCompat.STATE_PAUSED,
                    state.positionMs,
                    if (state.isPlaying) 1f else 0f
                )
                .build()
        )
    }

    private fun servicePendingIntent(action: String, requestCode: Int): PendingIntent =
        PendingIntent.getService(
            this,
            requestCode,
            Intent(this, PlaybackService::class.java).setAction(action),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    "Pemutaran FelMusic",
                    NotificationManager.IMPORTANCE_LOW
                ).apply { description = "Kontrol pemutaran musik FelMusic" }
            )
        }
    }

    companion object {
        const val ACTION_REFRESH = "com.felmusic.player.action.REFRESH"
        const val ACTION_TOGGLE = "com.felmusic.player.action.TOGGLE"
        const val ACTION_NEXT = "com.felmusic.player.action.NEXT"
        const val ACTION_PREVIOUS = "com.felmusic.player.action.PREVIOUS"
        const val ACTION_STOP = "com.felmusic.player.action.STOP"
        private const val CHANNEL_ID = "felmusic_playback"
        private const val NOTIFICATION_ID = 1001
    }
}
