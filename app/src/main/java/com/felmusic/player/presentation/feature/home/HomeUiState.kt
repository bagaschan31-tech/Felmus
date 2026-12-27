package com.felmusic.player.presentation.feature.home

import androidx.compose.runtime.Immutable
import com.felmusic.player.domain.model.DataOrigin
import com.felmusic.player.domain.model.HomeCatalogSnapshot
import com.felmusic.player.domain.model.PrototypeAlbum

@Immutable
data class HomeUiState(
    val greeting: String = "Feel Every Note.",
    val isSearchExpanded: Boolean = false,
    val searchQuery: String = "",
    val catalog: HomeCatalogSnapshot? = null,
    val filteredAlbums: List<PrototypeAlbum> = emptyList(),
    val dataOrigin: DataOrigin = DataOrigin.VISUAL_PROTOTYPE
)

sealed interface HomeIntent {
    data object ToggleSearch : HomeIntent
    data class UpdateSearchQuery(val query: String) : HomeIntent
    data object ClearSearch : HomeIntent
}
