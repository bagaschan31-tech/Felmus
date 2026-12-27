package com.felmusic.player.presentation.feature.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.felmusic.player.data.repository.MusicRepository
import com.felmusic.player.domain.model.Track
import com.felmusic.player.playback.PlaybackController
import com.felmusic.player.playback.PlayerUiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class MiniPlayerUiState(
    val player: PlayerUiState = PlayerUiState(),
    val favorites: Set<String> = emptySet(),
    val playlists: List<com.felmusic.player.domain.model.UserPlaylist> = emptyList()
) {
    val currentTrack: Track? get() = player.currentTrack
    val isCurrentFavorite: Boolean
        get() = currentTrack?.id in favorites
}

/**
 * Mini player + Now Playing state (Phase 2): real ExoPlayer state from
 * [PlaybackController] plus favorite/playlist actions from the repository.
 */
class MiniPlayerViewModel(
    private val repository: MusicRepository,
    private val playback: PlaybackController
) : ViewModel() {

    val uiState: StateFlow<MiniPlayerUiState> = combine(
        playback.state,
        repository.state
    ) { player, library ->
        MiniPlayerUiState(
            player = player,
            favorites = library.favorites,
            playlists = library.playlists
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = MiniPlayerUiState(
            player = playback.state.value,
            favorites = repository.state.value.favorites,
            playlists = repository.state.value.playlists
        )
    )

    fun togglePlayPause() = playback.togglePlayPause()
    fun next() = playback.next()
    fun previous() = playback.previous()
    fun seekTo(positionMs: Long) = playback.seekTo(positionMs)
    fun toggleShuffle() = playback.toggleShuffle()
    fun cycleRepeat() = playback.cycleRepeat()
    fun clearError() = playback.clearError()

    fun playQueueItem(index: Int) {
        val queue = playback.state.value.queue
        if (index in queue.indices) playback.playQueue(queue, index)
    }

    fun toggleFavorite(trackId: String) = repository.toggleFavorite(trackId)

    fun addToPlaylist(playlistId: String, trackId: String) =
        repository.addToPlaylist(playlistId, trackId)

    fun createPlaylistAndAdd(trackId: String) {
        val playlist = repository.createPlaylist("Playlist ${repository.state.value.playlists.size + 1}")
        repository.addToPlaylist(playlist.id, trackId)
    }

    companion object {
        fun factory(
            repository: MusicRepository,
            playback: PlaybackController
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MiniPlayerViewModel(repository, playback) as T
            }
        }
    }
}
