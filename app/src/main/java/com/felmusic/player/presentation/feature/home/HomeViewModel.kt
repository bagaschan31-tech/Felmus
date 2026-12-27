package com.felmusic.player.presentation.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.felmusic.player.data.repository.MusicRepository
import com.felmusic.player.domain.model.Track
import com.felmusic.player.playback.PlaybackController
import java.util.Calendar
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(
    private val repository: MusicRepository,
    private val playback: PlaybackController
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        repository.state,
        playback.state
    ) { library, player ->
        HomeUiState(
            greeting = timeOfDayGreeting(),
            library = library,
            player = player
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = HomeUiState(
            greeting = timeOfDayGreeting(),
            library = repository.state.value,
            player = playback.state.value
        )
    )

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

    private fun timeOfDayGreeting(): String =
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Selamat pagi"
            in 12..16 -> "Selamat siang"
            in 17..21 -> "Selamat malam"
            else -> "Masih terjaga?"
        }

    companion object {
        fun factory(
            repository: MusicRepository,
            playback: PlaybackController
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HomeViewModel(repository, playback) as T
            }
        }
    }
}
