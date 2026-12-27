package com.felmusic.player.presentation.feature.playlists

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.felmusic.player.core.ui.FelAdaptiveMetrics
import com.felmusic.player.designsystem.components.GlassButton
import com.felmusic.player.designsystem.components.GlassCard
import com.felmusic.player.designsystem.theme.FelColors
import com.felmusic.player.designsystem.theme.FelMusicThemeTokens
import com.felmusic.player.domain.model.Track
import com.felmusic.player.presentation.common.EmptyLibraryCard
import com.felmusic.player.presentation.common.TrackRow

@Composable
fun PlaylistsScreen(
    uiState: PlaylistsUiState,
    adaptiveMetrics: FelAdaptiveMetrics,
    bottomContentPadding: Dp,
    onPickFolder: () -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onRemoveFromPlaylist: (String, String) -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onPlayAll: (List<Track>, Boolean) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddToPlaylist: (String, String) -> Unit,
    onCreatePlaylistAndAdd: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = FelMusicThemeTokens.glassColors
    val library = uiState.library
    val favorites = library.favoriteTracks()
    var expandedId by rememberSaveable { mutableStateOf<String?>(null) }
    var showCreateDialog by rememberSaveable { mutableStateOf(false) }
    var newPlaylistName by rememberSaveable { mutableStateOf("") }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Playlist baru") },
            text = {
                OutlinedTextField(
                    value = newPlaylistName,
                    onValueChange = { newPlaylistName = it },
                    placeholder = { Text("Nama playlist") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onCreatePlaylist(newPlaylistName)
                        newPlaylistName = ""
                        showCreateDialog = false
                    }
                ) { Text("Buat") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Batal") }
            }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .testTag("playlists_screen"),
        contentPadding = PaddingValues(
            start = adaptiveMetrics.horizontalPadding,
            end = adaptiveMetrics.horizontalPadding,
            top = 18.dp,
            bottom = bottomContentPadding
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "playlists_header") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Playlist",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Favorit dan playlist lokalmu",
                    style = MaterialTheme.typography.bodyLarge,
                    color = glass.subtleText
                )
            }
        }

        if (library.tracks.isEmpty()) {
            item(key = "playlists_empty") {
                EmptyLibraryCard(
                    isScanning = library.isScanning,
                    scanFoundCount = library.scanFoundCount,
                    scanError = library.scanError,
                    hasFolder = library.hasFolder,
                    onPickFolder = onPickFolder
                )
            }
        } else {
            item(key = "playlists_create") {
                GlassButton(
                    onClick = { showCreateDialog = true },
                    accentColor = FelColors.SoftPink,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Rounded.Add, contentDescription = null)
                    Text("Buat Playlist Baru")
                }
            }

            item(key = "playlist_favorites") {
                PlaylistCard(
                    title = "Favorit",
                    subtitle = "${favorites.size} lagu",
                    icon = { tint ->
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = tint
                        )
                    },
                    expanded = expandedId == FAVORITES_ID,
                    canPlay = favorites.isNotEmpty(),
                    onToggleExpand = {
                        expandedId = if (expandedId == FAVORITES_ID) null else FAVORITES_ID
                    },
                    onPlayAll = { onPlayAll(favorites, false) }
                )
            }
            if (expandedId == FAVORITES_ID) {
                if (favorites.isEmpty()) {
                    item(key = "favorites_empty") {
                        Text(
                            text = "Belum ada favorit. Ketuk hati di lagu mana pun untuk menambahkannya.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = glass.subtleText
                        )
                    }
                }
                items(items = favorites, key = { "fav_${it.id}" }) { track ->
                    TrackRow(
                        track = track,
                        isCurrent = uiState.player.currentTrack?.id == track.id,
                        isPlaying = uiState.player.isPlaying,
                        isFavorite = true,
                        playlists = library.playlists,
                        onPlay = { onPlayTrack(track, favorites) },
                        onToggleFavorite = { onToggleFavorite(track.id) },
                        onAddToPlaylist = { playlistId -> onAddToPlaylist(playlistId, track.id) },
                        onCreatePlaylistAndAdd = { onCreatePlaylistAndAdd(track.id) }
                    )
                }
            }

            items(items = library.playlists, key = { it.id }) { playlist ->
                val tracks = library.playlistTracks(playlist)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PlaylistCard(
                    title = playlist.name,
                    subtitle = "${tracks.size} lagu",
                    icon = { tint ->
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                            contentDescription = null,
                            tint = tint
                        )
                    },
                    expanded = expandedId == playlist.id,
                    canPlay = tracks.isNotEmpty(),
                    onToggleExpand = {
                        expandedId = if (expandedId == playlist.id) null else playlist.id
                    },
                    onPlayAll = { onPlayAll(tracks, false) },
                    onDelete = { onDeletePlaylist(playlist.id) }
                )
                if (expandedId == playlist.id) {
                    if (tracks.isEmpty()) {
                        Text(
                            text = "Playlist kosong. Tambahkan lagu dari menu ⋮ di daftar lagu.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = glass.subtleText
                        )
                    }
                    tracks.forEach { track ->
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            TrackRow(
                                track = track,
                                isCurrent = uiState.player.currentTrack?.id == track.id,
                                isPlaying = uiState.player.isPlaying,
                                isFavorite = track.id in library.favorites,
                                playlists = library.playlists,
                                onPlay = { onPlayTrack(track, tracks) },
                                onToggleFavorite = { onToggleFavorite(track.id) },
                                onAddToPlaylist = { playlistId ->
                                    onAddToPlaylist(playlistId, track.id)
                                },
                                onCreatePlaylistAndAdd = { onCreatePlaylistAndAdd(track.id) }
                            )
                            TextButton(
                                onClick = { onRemoveFromPlaylist(playlist.id, track.id) }
                            ) {
                                Text("Hapus dari playlist ini")
                            }
                        }
                    }
                }
                }
            }
        }
    }
}

private const val FAVORITES_ID = "__favorites__"

@Composable
private fun PlaylistCard(
    title: String,
    subtitle: String,
    icon: @Composable (androidx.compose.ui.graphics.Color) -> Unit,
    expanded: Boolean,
    canPlay: Boolean,
    onToggleExpand: () -> Unit,
    onPlayAll: () -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val glass = FelMusicThemeTokens.glassColors
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        tintColor = FelColors.SoftPink,
        onClick = onToggleExpand
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            icon(MaterialTheme.colorScheme.primary)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.subtleText
                )
            }
            if (canPlay) {
                IconButton(onClick = onPlayAll) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Putar $title",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            if (onDelete != null) {
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = "Hapus playlist $title",
                        tint = glass.subtleText
                    )
                }
            }
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess
                else Icons.Rounded.ExpandMore,
                contentDescription = if (expanded) "Tutup" else "Buka",
                tint = glass.subtleText
            )
        }
    }
}
