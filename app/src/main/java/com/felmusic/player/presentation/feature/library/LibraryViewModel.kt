package com.felmusic.player.presentation.feature.library

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.felmusic.player.data.repository.MusicLibraryState
import com.felmusic.player.data.repository.MusicRepository
import com.felmusic.player.domain.model.Track
import com.felmusic.player.playback.PlaybackController
import com.felmusic.player.playback.PlayerUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

enum class LibrarySort(val label: String) {
    TITLE("Judul"),
    ARTIST("Artis"),
    ALBUM("Album"),
    RECENT("Terbaru"),
    DURATION("Durasi")
}

@Immutable
data class LibraryUiState(
    val library: MusicLibraryState = MusicLibraryState(),
    val player: PlayerUiState = PlayerUiState(),
    val searchQuery: String = "",
    val sort: LibrarySort = LibrarySort.TITLE,
    val formatFilter: String? = null
) {
    val visibleTracks: List<Track>
        get() {
            val query = searchQuery.trim().lowercase()
            val filtered = library.tracks.filter { track ->
                (formatFilter == null || track.formatLabel == formatFilter) &&
                    (query.isEmpty() ||
                        track.title.lowercase().contains(query) ||
                        track.artist.lowercase().contains(query) ||
                        track.album.lowercase().contains(query))
            }
            return when (sort) {
                LibrarySort.TITLE -> filtered.sortedBy { it.title.lowercase() }
                LibrarySort.ARTIST -> filtered.sortedWith(
                    compareBy({ it.artist.lowercase() }, { it.title.lowercase() })
                )
                LibrarySort.ALBUM -> filtered.sortedWith(
                    compareBy({ it.album.lowercase() }, { it.title.lowercase() })
                )
                LibrarySort.RECENT -> filtered.sortedByDescending { it.lastModified }
                LibrarySort.DURATION -> filtered.sortedByDescending { it.durationMs }
            }
        }

    val availableFormats: List<String>
        get() = library.tracks.map { it.formatLabel }.distinct().sorted()
}

class LibraryViewModel(
    private val repository: MusicRepository,
    private val playback: PlaybackController
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val sort = MutableStateFlow(LibrarySort.TITLE)
    private val formatFilter = MutableStateFlow<String?>(null)

    val uiState: StateFlow<LibraryUiState> = combine(
        repository.state,
        playback.state,
        searchQuery,
        sort,
        formatFilter
    ) { library, player, query, sortValue, format ->
        LibraryUiState(
            library = library,
            player = player,
            searchQuery = query,
            sort = sortValue,
            formatFilter = format
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = LibraryUiState(
            library = repository.state.value,
            player = playback.state.value
        )
    )

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun selectSort(value: LibrarySort) {
        sort.value = value
    }

    fun selectFormatFilter(format: String?) {
        formatFilter.value = format
    }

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

    fun rescan() = repository.rescan()

    companion object {
        fun factory(
            repository: MusicRepository,
            playback: PlaybackController
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return LibraryViewModel(repository, playback) as T
            }
        }
    }
}
