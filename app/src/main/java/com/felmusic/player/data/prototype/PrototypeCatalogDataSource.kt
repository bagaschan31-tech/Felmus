package com.felmusic.player.data.prototype

import com.felmusic.player.R
import com.felmusic.player.designsystem.theme.FelColors
import com.felmusic.player.domain.model.DataOrigin
import com.felmusic.player.domain.model.HomeCatalogSnapshot
import com.felmusic.player.domain.model.PrototypeAlbum

/**
 * Isolated Phase 1 visual prototype dataset.
 * Will be cleanly replaced/augmented by local MediaStore & FLAC metadata
 * indexing in Phase 2 without coupling UI layers to static assets.
 */
object PrototypeCatalogDataSource {

    private val featured = PrototypeAlbum(
        id = "proto_ethereal_waves",
        title = "Glass Resonance",
        artist = "Clara Vance",
        subtitle = "24-bit • 96 kHz FLAC • 11 Tracks",
        artworkResId = R.drawable.img_album_ethereal_1798306317272,
        accentColor = FelColors.Lavender,
        formatLabel = "FLAC 24/96",
        trackCount = 11,
        origin = DataOrigin.VISUAL_PROTOTYPE
    )

    private val allAlbums = listOf(
        featured,
        PrototypeAlbum(
            id = "proto_nocturne_dew",
            title = "Morning Dew",
            artist = "Kenji Takahashi",
            subtitle = "24-bit • 192 kHz FLAC • 8 Tracks",
            artworkResId = R.drawable.img_album_nocturne_1798306319217,
            accentColor = FelColors.BabyBlue,
            formatLabel = "FLAC 24/192",
            trackCount = 8,
            origin = DataOrigin.VISUAL_PROTOTYPE
        ),
        PrototypeAlbum(
            id = "proto_velvet_horizon",
            title = "Velvet Horizon",
            artist = "Sora & Mirei",
            subtitle = "16-bit • 44.1 kHz FLAC • 14 Tracks",
            artworkResId = R.drawable.img_album_velvet_1798306316747,
            accentColor = FelColors.Peach,
            formatLabel = "FLAC 16/44",
            trackCount = 14,
            origin = DataOrigin.VISUAL_PROTOTYPE
        ),
        PrototypeAlbum(
            id = "proto_aurora_prisms",
            title = "Aurora Prisms",
            artist = "Lina Lindqvist",
            subtitle = "24-bit • 96 kHz FLAC • 10 Tracks",
            artworkResId = R.drawable.img_album_aurora_1798306317958,
            accentColor = FelColors.Mint,
            formatLabel = "FLAC 24/96",
            trackCount = 10,
            origin = DataOrigin.VISUAL_PROTOTYPE
        ),
        PrototypeAlbum(
            id = "proto_pastel_echoes",
            title = "Pastel Echoes",
            artist = "Nadia Laurent",
            subtitle = "24-bit • 88.2 kHz FLAC • 9 Tracks",
            artworkResId = R.drawable.img_album_ethereal_1798306317272,
            accentColor = FelColors.SoftPink,
            formatLabel = "FLAC 24/88",
            trackCount = 9,
            origin = DataOrigin.VISUAL_PROTOTYPE
        ),
        PrototypeAlbum(
            id = "proto_cream_solstice",
            title = "Cream Solstice",
            artist = "Julian Mercer",
            subtitle = "24-bit • 96 kHz FLAC • 12 Tracks",
            artworkResId = R.drawable.img_album_velvet_1798306316747,
            accentColor = FelColors.Cream,
            formatLabel = "FLAC 24/96",
            trackCount = 12,
            origin = DataOrigin.VISUAL_PROTOTYPE
        )
    )

    fun createSnapshot(): HomeCatalogSnapshot = HomeCatalogSnapshot(
        featuredAlbum = featured,
        recentlyPlayed = listOf(allAlbums[1], allAlbums[2], allAlbums[3], allAlbums[4]),
        recentlyAdded = listOf(allAlbums[3], allAlbums[5], allAlbums[0], allAlbums[1]),
        yourAlbums = allAlbums,
        favoriteMusic = listOf(allAlbums[4], allAlbums[0], allAlbums[5], allAlbums[2]),
        origin = DataOrigin.VISUAL_PROTOTYPE
    )

    fun allPrototypeAlbums(): List<PrototypeAlbum> = allAlbums
}
