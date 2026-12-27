package com.felmusic.player.presentation.feature.playlists

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.felmusic.player.data.repository.MusicLibraryState
import com.felmusic.player.data.repository.MusicRepository
import com.felmusic.player.domain.model.Track
import com.felmusic.player.playback.PlaybackController
import com.felmusic.player.playback.PlayerUiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

@Immutable
data class PlaylistsUiState(
    val library: MusicLibraryState = MusicLibraryState(),
    val player: PlayerUiState = PlayerUiState()
)

class PlaylistsViewModel(
    private val repository: MusicRepository,
    private val playback: PlaybackController
) : ViewModel() {

    val uiState: StateFlow<PlaylistsUiState> = combine(
        repository.state,
        playback.state
    ) { library, player ->
        PlaylistsUiState(library = library, player = player)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = PlaylistsUiState(
            library = repository.state.value,
            player = playback.state.value
        )
    )

    fun createPlaylist(name: String) {
        repository.createPlaylist(name)
    }

    fun deletePlaylist(playlistId: String) = repository.deletePlaylist(playlistId)

    fun removeFromPlaylist(playlistId: String, trackId: String) =
        repository.removeFromPlaylist(playlistId, trackId)

    fun playTrack(track: Track, queue: List<Track>) = playback.playTrack(track, queue)

    fun playAll(tracks: List<Track>, shuffle: Boolean = false) {
        if (tracks.isEmpty()) return
        if (shuffle && !playback.state.value.shuffleEnabled) playback.toggleShuffle()
        playback.playQueue(tracks, 0)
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
                return PlaylistsViewModel(repository, playback) as T
            }
        }
    }
}
