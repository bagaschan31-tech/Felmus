package com.felmusic.player.presentation.feature.home

import androidx.compose.runtime.Immutable
import com.felmusic.player.data.repository.MusicLibraryState
import com.felmusic.player.playback.PlayerUiState

@Immutable
data class HomeUiState(
    val greeting: String = "Feel Every Note.",
    val library: MusicLibraryState = MusicLibraryState(),
    val player: PlayerUiState = PlayerUiState()
)
