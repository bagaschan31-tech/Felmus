package com.felmusic.player.presentation.feature.player

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.felmusic.player.domain.model.PrototypeAlbum
import com.felmusic.player.domain.repository.CatalogRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@Immutable
data class MiniPlayerUiState(
    val activeAlbumId: String,
    val title: String,
    val artist: String,
    @DrawableRes val artworkResId: Int,
    val accentColor: Color,
    val isPreviewActive: Boolean = false
)

/**
 * Phase 1 UI-only state holder for the MiniPlayerPlaceholder dock.
 * No audio decoding or playback service is bound in Phase 1.
 */
class MiniPlayerViewModel(
    catalogRepository: CatalogRepository
) : ViewModel() {

    private val prototypeAlbums: List<PrototypeAlbum> = catalogRepository.getAllPrototypeAlbums()
    private var currentIndex: Int = 0

    private val _uiState = MutableStateFlow(
        prototypeAlbums.first().toMiniPlayerState(isPreviewActive = false)
    )
    val uiState: StateFlow<MiniPlayerUiState> = _uiState.asStateFlow()

    fun selectAlbumPreview(album: PrototypeAlbum) {
        val index = prototypeAlbums.indexOfFirst { it.id == album.id }
        if (index >= 0) {
            currentIndex = index
        }
        _uiState.value = album.toMiniPlayerState(isPreviewActive = true)
    }

    fun togglePreview() {
        _uiState.update { it.copy(isPreviewActive = !it.isPreviewActive) }
    }

    fun nextPreview() {
        if (prototypeAlbums.isEmpty()) return
        currentIndex = (currentIndex + 1) % prototypeAlbums.size
        val nextAlbum = prototypeAlbums[currentIndex]
        _uiState.value = nextAlbum.toMiniPlayerState(isPreviewActive = _uiState.value.isPreviewActive)
    }

    private fun PrototypeAlbum.toMiniPlayerState(isPreviewActive: Boolean) = MiniPlayerUiState(
        activeAlbumId = id,
        title = title,
        artist = artist,
        artworkResId = artworkResId,
        accentColor = accentColor,
        isPreviewActive = isPreviewActive
    )

    companion object {
        fun factory(catalogRepository: CatalogRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return MiniPlayerViewModel(catalogRepository) as T
                }
            }
    }
}
