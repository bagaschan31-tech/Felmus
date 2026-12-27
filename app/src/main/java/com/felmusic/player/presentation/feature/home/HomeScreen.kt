package com.felmusic.player.presentation.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.felmusic.player.core.ui.FelAdaptiveMetrics
import com.felmusic.player.designsystem.components.FelMusicLogo
import com.felmusic.player.designsystem.components.GlassButton
import com.felmusic.player.designsystem.components.GlassCard
import com.felmusic.player.designsystem.components.SectionHeader
import com.felmusic.player.designsystem.theme.FelColors
import com.felmusic.player.designsystem.theme.FelMusicThemeTokens
import com.felmusic.player.domain.model.Track
import com.felmusic.player.presentation.common.EmptyLibraryCard
import com.felmusic.player.presentation.common.QualityBadge
import com.felmusic.player.presentation.common.TrackCover
import com.felmusic.player.presentation.common.TrackRow

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    adaptiveMetrics: FelAdaptiveMetrics,
    bottomContentPadding: Dp,
    onPickFolder: () -> Unit,
    onOpenSettings: () -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onPlayAll: (List<Track>, Boolean) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddToPlaylist: (String, String) -> Unit,
    onCreatePlaylistAndAdd: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = FelMusicThemeTokens.glassColors
    val library = uiState.library
    val player = uiState.player
    val heroTrack = player.currentTrack
        ?: library.historyTracks().firstOrNull()
        ?: library.favoriteTracks().firstOrNull()
        ?: library.recentlyAdded(1).firstOrNull()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .testTag("home_screen_list"),
        contentPadding = PaddingValues(
            start = adaptiveMetrics.horizontalPadding,
            end = adaptiveMetrics.horizontalPadding,
            top = 18.dp,
            bottom = bottomContentPadding
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "home_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FelMusicLogo(size = 44.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = uiState.greeting,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Feel Every Note.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = glass.subtleText
                    )
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Buka pengaturan",
                        tint = glass.subtleText
                    )
                }
            }
        }

        if (library.tracks.isEmpty()) {
            item(key = "home_empty") {
                EmptyLibraryCard(
                    isScanning = library.isScanning,
                    scanFoundCount = library.scanFoundCount,
                    scanError = library.scanError,
                    hasFolder = library.hasFolder,
                    onPickFolder = onPickFolder
                )
            }
        } else {
            if (heroTrack != null) {
                item(key = "home_hero") {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hero_featured_card"),
                        shape = RoundedCornerShape(28.dp),
                        tintColor = FelColors.Lavender
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            TrackCover(track = heroTrack, size = 96.dp)
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (player.currentTrack?.id == heroTrack.id) {
                                        "TERAKHIR DIPUTAR"
                                    } else {
                                        "SIAP DIPUTAR"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = glass.subtleText
                                )
                                Text(
                                    text = heroTrack.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${heroTrack.artist} · ${heroTrack.album}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = glass.subtleText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                QualityBadge(label = heroTrack.qualityLabel)
                                GlassButton(
                                    onClick = { onPlayTrack(heroTrack, library.tracks) },
                                    accentColor = FelColors.Lavender
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text("Putar")
                                }
                            }
                        }
                    }
                }
            }

            item(key = "home_stats") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatChip(
                        value = library.tracks.size.toString(),
                        label = "Lagu",
                        modifier = Modifier.weight(1f)
                    )
                    StatChip(
                        value = library.tracks.count { it.formatLabel == "FLAC" }.toString(),
                        label = "FLAC",
                        modifier = Modifier.weight(1f)
                    )
                    StatChip(
                        value = library.favorites.size.toString(),
                        label = "Favorit",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item(key = "home_play_all") {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GlassButton(
                        onClick = { onPlayAll(library.tracks, false) },
                        accentColor = FelColors.Mint,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Text("Putar Semua")
                    }
                    GlassButton(
                        onClick = { onPlayAll(library.tracks, true) },
                        accentColor = FelColors.SoftPink,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Text("Acak")
                    }
                }
            }

            val history = library.historyTracks()
            if (history.isNotEmpty()) {
                item(key = "home_history_header") {
                    SectionHeader(title = "Terakhir Diputar", badgeText = "${history.size} lagu")
                }
                items(items = history.take(5), key = { "history_${it.id}" }) { track ->
                    TrackRow(
                        track = track,
                        isCurrent = player.currentTrack?.id == track.id,
                        isPlaying = player.isPlaying,
                        isFavorite = track.id in library.favorites,
                        playlists = library.playlists,
                        onPlay = { onPlayTrack(track, history) },
                        onToggleFavorite = { onToggleFavorite(track.id) },
                        onAddToPlaylist = { playlistId -> onAddToPlaylist(playlistId, track.id) },
                        onCreatePlaylistAndAdd = { onCreatePlaylistAndAdd(track.id) }
                    )
                }
            }

            item(key = "home_recent_header") {
                SectionHeader(title = "Baru Ditambahkan", badgeText = library.folderName)
            }
            items(items = library.recentlyAdded(8), key = { "recent_${it.id}" }) { track ->
                TrackRow(
                    track = track,
                    isCurrent = player.currentTrack?.id == track.id,
                    isPlaying = player.isPlaying,
                    isFavorite = track.id in library.favorites,
                    playlists = library.playlists,
                    onPlay = { onPlayTrack(track, library.recentlyAdded(8)) },
                    onToggleFavorite = { onToggleFavorite(track.id) },
                    onAddToPlaylist = { playlistId -> onAddToPlaylist(playlistId, track.id) },
                    onCreatePlaylistAndAdd = { onCreatePlaylistAndAdd(track.id) }
                )
            }

            val favorites = library.favoriteTracks()
            if (favorites.isNotEmpty()) {
                item(key = "home_favorites_header") {
                    SectionHeader(title = "Favorit", badgeText = "${favorites.size} lagu")
                }
                items(items = favorites.take(5), key = { "fav_${it.id}" }) { track ->
                    TrackRow(
                        track = track,
                        isCurrent = player.currentTrack?.id == track.id,
                        isPlaying = player.isPlaying,
                        isFavorite = true,
                        playlists = library.playlists,
                        onPlay = { onPlayTrack(track, favorites) },
                        onToggleFavorite = { onToggleFavorite(track.id) },
                        onAddToPlaylist = { playlistId -> onAddToPlaylist(playlistId, track.id) },
                        onCreatePlaylistAndAdd = { onCreatePlaylistAndAdd(track.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun StatChip(value: String, label: String, modifier: Modifier = Modifier) {
    val glass = FelMusicThemeTokens.glassColors
    GlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        tintColor = FelColors.Cream,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = glass.subtleText
            )
        }
    }
}
