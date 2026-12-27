package com.felmusic.player.domain.model

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Explicit boundary between Phase 1 visual prototype data and future Phase 2
 * device MediaStore / FLAC scanner data.
 */
enum class DataOrigin {
    VISUAL_PROTOTYPE,
    LOCAL_MEDIA_STORE
}

@Immutable
data class PrototypeAlbum(
    val id: String,
    val title: String,
    val artist: String,
    val subtitle: String,
    @DrawableRes val artworkResId: Int,
    val accentColor: Color,
    val formatLabel: String,
    val trackCount: Int,
    val origin: DataOrigin = DataOrigin.VISUAL_PROTOTYPE
)

@Immutable
data class HomeCatalogSnapshot(
    val featuredAlbum: PrototypeAlbum,
    val recentlyPlayed: List<PrototypeAlbum>,
    val recentlyAdded: List<PrototypeAlbum>,
    val yourAlbums: List<PrototypeAlbum>,
    val favoriteMusic: List<PrototypeAlbum>,
    val origin: DataOrigin = DataOrigin.VISUAL_PROTOTYPE
)
