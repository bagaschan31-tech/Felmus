package com.felmusic.player.presentation.feature.playlists

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@Immutable
data class PlannedPlaylistCard(
    val title: String,
    val description: String
)

@Immutable
data class PlaylistsUiState(
    val plannedCollections: List<PlannedPlaylistCard> = listOf(
        PlannedPlaylistCard(
            title = "Lossless 24-bit Masters",
            description = "Smart rule filtering tracks with >= 24-bit depth"
        ),
        PlannedPlaylistCard(
            title = "Recently Added Mix",
            description = "Auto-curated collection synced with Phase 2 local scanner"
        ),
        PlannedPlaylistCard(
            title = "Custom Offline Playlists",
            description = "Create, reorder, and export local M3U8 playlists"
        )
    )
)

class PlaylistsViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(PlaylistsUiState())
    val uiState: StateFlow<PlaylistsUiState> = _uiState.asStateFlow()
}
