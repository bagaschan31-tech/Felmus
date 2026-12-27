package com.felmusic.player.playback

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Immutable
import androidx.core.content.ContextCompat
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.felmusic.player.data.local.MusicStore
import com.felmusic.player.data.repository.MusicRepository
import com.felmusic.player.domain.model.Track
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class RepeatMode { OFF, ALL, ONE }

@Immutable
data class PlayerUiState(
    val queue: List<Track> = emptyList(),
    val currentIndex: Int = -1,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val errorMessage: String? = null
) {
    val currentTrack: Track? get() = queue.getOrNull(currentIndex)
    val hasQueue: Boolean get() = queue.isNotEmpty() && currentTrack != null
}

/**
 * Real playback engine (Phase 2): Media3 ExoPlayer with queue, shuffle,
 * repeat off/all/one, seek, audio focus and headphone-disconnect pause.
 * A foreground [PlaybackService] keeps playback alive in the background
 * with a media notification. Last track + position are persisted for resume.
 */
class PlaybackController(
    private val context: Context?,
    private val repository: MusicRepository,
    private val store: MusicStore
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var restored = false
    private var tickerStarted = false

    private val _state = MutableStateFlow(PlayerUiState())
    val state: StateFlow<PlayerUiState> = _state.asStateFlow()

    private val player: ExoPlayer? by lazy {
        val ctx = context ?: return@lazy null
        ExoPlayer.Builder(ctx.applicationContext).build().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                /* handleAudioFocus = */ true
            )
            setHandleAudioBecomingNoisy(true)
            setWakeMode(C.WAKE_MODE_LOCAL)
            addListener(playerListener)
        }
    }

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _state.update { it.copy(isPlaying = isPlaying) }
            if (isPlaying) {
                startService()
                startTicker()
            } else {
                saveResumePoint()
            }
            refreshNotification()
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            syncFromPlayer()
            _state.value.currentTrack?.let { track ->
                repository.recordPlayed(track.id)
                store.lastTrackId = track.id
            }
            refreshNotification()
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            syncFromPlayer()
            if (playbackState == Player.STATE_ENDED) {
                _state.update { it.copy(isPlaying = false, positionMs = it.durationMs) }
                saveResumePoint()
                refreshNotification()
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            val failed = _state.value.currentTrack
            _state.update {
                it.copy(
                    isPlaying = false,
                    errorMessage = "Gagal memutar ${failed?.title ?: "lagu"}: " +
                        (error.message ?: "format tidak didukung perangkat")
                )
            }
            // Skip a broken file instead of getting stuck on it.
            val exo = player ?: return
            if (exo.hasNextMediaItem()) {
                exo.seekToNextMediaItem()
                exo.prepare()
                exo.play()
            }
        }
    }

    init {
        // Resume: once the library scan lands, restore the last track paused
        // at its saved position so the mini player is ready immediately.
        scope.launch {
            repository.state.collect { library ->
                if (!restored && library.tracks.isNotEmpty() && !_state.value.hasQueue) {
                    val lastId = store.lastTrackId
                    val index = library.tracks.indexOfFirst { it.id == lastId }
                    if (index >= 0) {
                        restored = true
                        playQueue(
                            tracks = library.tracks,
                            startIndex = index,
                            startPositionMs = store.lastPositionMs,
                            autoplay = false
                        )
                    } else {
                        restored = true
                    }
                }
            }
        }
    }

    fun playQueue(
        tracks: List<Track>,
        startIndex: Int,
        startPositionMs: Long = 0L,
        autoplay: Boolean = true
    ) {
        val exo = player ?: return
        if (tracks.isEmpty()) return
        val index = startIndex.coerceIn(0, tracks.lastIndex)
        val items = tracks.map { track ->
            MediaItem.Builder()
                .setUri(Uri.parse(track.id))
                .setMediaId(track.id)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(track.title)
                        .setArtist(track.artist)
                        .setAlbumTitle(track.album)
                        .build()
                )
                .build()
        }
        exo.setMediaItems(items, index, startPositionMs.coerceAtLeast(0L))
        exo.prepare()
        exo.playWhenReady = autoplay
        _state.update {
            it.copy(
                queue = tracks,
                currentIndex = index,
                positionMs = startPositionMs.coerceAtLeast(0L),
                durationMs = tracks[index].durationMs,
                errorMessage = null
            )
        }
        if (autoplay) {
            repository.recordPlayed(tracks[index].id)
            store.lastTrackId = tracks[index].id
            startService()
            startTicker()
        }
        refreshNotification()
    }

    fun playTrack(track: Track, queue: List<Track>) {
        val index = queue.indexOfFirst { it.id == track.id }
        if (index >= 0) playQueue(queue, index) else playQueue(listOf(track), 0)
    }

    fun togglePlayPause() {
        val exo = player ?: return
        if (!_state.value.hasQueue) return
        if (exo.isPlaying) {
            exo.pause()
        } else {
            if (exo.playbackState == Player.STATE_ENDED) exo.seekTo(0L)
            exo.play()
            startService()
            startTicker()
        }
    }

    fun play() {
        val exo = player ?: return
        if (!_state.value.hasQueue || exo.isPlaying) return
        if (exo.playbackState == Player.STATE_ENDED) exo.seekTo(0L)
        exo.play()
        startService()
        startTicker()
    }

    fun pause() {
        player?.pause()
    }

    fun next() {
        val exo = player ?: return
        if (exo.hasNextMediaItem()) {
            exo.seekToNextMediaItem()
            exo.playWhenReady = true
        }
    }

    fun previous() {
        val exo = player ?: return
        // Restart the song first if we are more than 3s in, like most players.
        if (exo.currentPosition > 3_000L || !exo.hasPreviousMediaItem()) {
            exo.seekTo(0L)
        } else {
            exo.seekToPreviousMediaItem()
        }
        exo.playWhenReady = true
    }

    fun seekTo(positionMs: Long) {
        val exo = player ?: return
        exo.seekTo(positionMs.coerceAtLeast(0L))
        _state.update { it.copy(positionMs = positionMs.coerceAtLeast(0L)) }
        saveResumePoint()
    }

    fun toggleShuffle() {
        val exo = player ?: return
        val next = !_state.value.shuffleEnabled
        exo.shuffleModeEnabled = next
        _state.update { it.copy(shuffleEnabled = next) }
    }

    fun cycleRepeat() {
        val exo = player ?: return
        val next = when (_state.value.repeatMode) {
            RepeatMode.OFF -> RepeatMode.ALL
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.OFF
        }
        exo.repeatMode = when (next) {
            RepeatMode.OFF -> Player.REPEAT_MODE_OFF
            RepeatMode.ALL -> Player.REPEAT_MODE_ALL
            RepeatMode.ONE -> Player.REPEAT_MODE_ONE
        }
        _state.update { it.copy(repeatMode = next) }
    }

    fun stopAndClear() {
        val exo = player ?: return
        saveResumePoint()
        exo.stop()
        exo.clearMediaItems()
        _state.update { PlayerUiState(shuffleEnabled = it.shuffleEnabled, repeatMode = it.repeatMode) }
        context?.let { ctx ->
            runCatching { ctx.stopService(Intent(ctx, PlaybackService::class.java)) }
        }
    }

    fun clearError() = _state.update { it.copy(errorMessage = null) }

    private fun syncFromPlayer() {
        val exo = player ?: return
        val index = exo.currentMediaItemIndex
        _state.update {
            it.copy(
                currentIndex = if (it.queue.isEmpty()) -1 else index.coerceIn(0, it.queue.lastIndex),
                isPlaying = exo.isPlaying,
                positionMs = exo.currentPosition.coerceAtLeast(0L),
                durationMs = exo.duration.takeIf { d -> d > 0 }
                    ?: it.currentTrack?.durationMs ?: 0L
            )
        }
    }

    private fun startTicker() {
        if (tickerStarted) return
        tickerStarted = true
        scope.launch {
            var ticks = 0
            while (true) {
                delay(500L)
                val exo = player ?: continue
                if (_state.value.hasQueue) {
                    syncFromPlayer()
                    ticks++
                    if (exo.isPlaying && ticks % 10 == 0) saveResumePoint()
                }
            }
        }
    }

    private fun saveResumePoint() {
        val exo = player ?: return
        val track = _state.value.currentTrack ?: return
        store.lastTrackId = track.id
        store.lastPositionMs = exo.currentPosition.coerceAtLeast(0L)
    }

    private fun startService() {
        val ctx = context ?: return
        runCatching {
            ContextCompat.startForegroundService(ctx, Intent(ctx, PlaybackService::class.java))
        }
    }

    private fun refreshNotification() {
        val ctx = context ?: return
        if (!_state.value.hasQueue) return
        runCatching {
            ctx.startService(
                Intent(ctx, PlaybackService::class.java)
                    .setAction(PlaybackService.ACTION_REFRESH)
            )
        }
    }
}
