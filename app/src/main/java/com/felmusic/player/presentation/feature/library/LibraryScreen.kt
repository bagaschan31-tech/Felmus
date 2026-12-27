package com.felmusic.player.presentation.feature.library

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.felmusic.player.core.ui.FelAdaptiveMetrics
import com.felmusic.player.designsystem.components.GlassButton
import com.felmusic.player.designsystem.theme.FelColors
import com.felmusic.player.designsystem.theme.FelMusicThemeTokens
import com.felmusic.player.domain.model.Track
import com.felmusic.player.presentation.common.EmptyLibraryCard
import com.felmusic.player.presentation.common.TrackRow

@Composable
fun LibraryScreen(
    uiState: LibraryUiState,
    adaptiveMetrics: FelAdaptiveMetrics,
    bottomContentPadding: Dp,
    onPickFolder: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectSort: (LibrarySort) -> Unit,
    onSelectFormatFilter: (String?) -> Unit,
    onRescan: () -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onPlayAll: (List<Track>, Boolean) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddToPlaylist: (String, String) -> Unit,
    onCreatePlaylistAndAdd: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = FelMusicThemeTokens.glassColors
    val library = uiState.library
    val visible = uiState.visibleTracks

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .testTag("library_screen"),
        contentPadding = PaddingValues(
            start = adaptiveMetrics.horizontalPadding,
            end = adaptiveMetrics.horizontalPadding,
            top = 18.dp,
            bottom = bottomContentPadding
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "library_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Pustaka Musik",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = when {
                            library.isScanning ->
                                "Memindai… ${library.scanFoundCount} file ditemukan"
                            library.folderName != null ->
                                "${library.folderName} · ${library.tracks.size} lagu"
                            else -> "Folder musik lokalmu"
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = glass.subtleText
                    )
                }
                if (library.hasFolder) {
                    IconButton(onClick = onRescan, enabled = !library.isScanning) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Pindai ulang folder",
                            tint = glass.subtleText
                        )
                    }
                }
            }
        }

        if (library.tracks.isEmpty()) {
            item(key = "library_empty") {
                EmptyLibraryCard(
                    isScanning = library.isScanning,
                    scanFoundCount = library.scanFoundCount,
                    scanError = library.scanError,
                    hasFolder = library.hasFolder,
                    onPickFolder = onPickFolder
                )
            }
        } else {
            item(key = "library_search") {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("library_search_input"),
                    placeholder = { Text("Cari judul, artis, atau album…") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp)
                )
            }

            item(key = "library_filters") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = uiState.formatFilter == null,
                            onClick = { onSelectFormatFilter(null) },
                            label = { Text("Semua format") }
                        )
                        uiState.availableFormats.forEach { format ->
                            FilterChip(
                                selected = uiState.formatFilter == format,
                                onClick = { onSelectFormatFilter(format) },
                                label = { Text(format) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LibrarySort.entries.forEach { sort ->
                            FilterChip(
                                selected = uiState.sort == sort,
                                onClick = { onSelectSort(sort) },
                                label = { Text(sort.label) }
                            )
                        }
                    }
                }
            }

            item(key = "library_play_all") {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GlassButton(
                        onClick = { onPlayAll(visible, false) },
                        accentColor = FelColors.Mint,
                        modifier = Modifier.weight(1f),
                        enabled = visible.isNotEmpty()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Text("Putar (${visible.size})")
                    }
                    GlassButton(
                        onClick = { onPlayAll(visible, true) },
                        accentColor = FelColors.SoftPink,
                        modifier = Modifier.weight(1f),
                        enabled = visible.isNotEmpty()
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

            if (visible.isEmpty()) {
                item(key = "library_no_results") {
                    Text(
                        text = "Tidak ada lagu yang cocok dengan pencarian/filter ini.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = glass.subtleText,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            }

            items(items = visible, key = { it.id }) { track ->
                TrackRow(
                    track = track,
                    isCurrent = uiState.player.currentTrack?.id == track.id,
                    isPlaying = uiState.player.isPlaying,
                    isFavorite = track.id in library.favorites,
                    playlists = library.playlists,
                    onPlay = { onPlayTrack(track, visible) },
                    onToggleFavorite = { onToggleFavorite(track.id) },
                    onAddToPlaylist = { playlistId -> onAddToPlaylist(playlistId, track.id) },
                    onCreatePlaylistAndAdd = { onCreatePlaylistAndAdd(track.id) }
                )
            }
        }
    }
}
