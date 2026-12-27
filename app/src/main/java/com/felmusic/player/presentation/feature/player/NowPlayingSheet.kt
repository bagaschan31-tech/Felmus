package com.felmusic.player.presentation.feature.player

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.felmusic.player.designsystem.theme.FelColors
import com.felmusic.player.designsystem.theme.FelMusicThemeTokens
import com.felmusic.player.playback.RepeatMode
import com.felmusic.player.presentation.common.QualityBadge
import com.felmusic.player.presentation.common.TrackCover
import com.felmusic.player.presentation.common.formatDuration

/**
 * Now Playing sheet: big cover, seek bar, full transport controls,
 * shuffle / repeat off-all-one, favorite, add-to-playlist, and the queue.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingSheet(
    uiState: MiniPlayerUiState,
    onDismiss: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddToPlaylist: (String, String) -> Unit,
    onCreatePlaylistAndAdd: (String) -> Unit,
    onPlayQueueItem: (Int) -> Unit
) {
    val player = uiState.player
    val track = player.currentTrack ?: return
    val glass = FelMusicThemeTokens.glassColors
    var menuExpanded by remember { mutableStateOf(false) }
    var scrubbing by remember(track.id) { mutableStateOf(false) }
    var scrubValue by remember(track.id) { mutableFloatStateOf(0f) }

    val duration = player.durationMs.coerceAtLeast(0L)
    val shownPosition = if (scrubbing) scrubValue.toLong() else player.positionMs

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("now_playing_sheet")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 720.dp)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "np_header") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TrackCover(track = track, size = 220.dp)
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${track.artist} · ${track.album}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = glass.subtleText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    QualityBadge(label = track.qualityLabel)
                }
            }

            item(key = "np_seek") {
                Column {
                    Slider(
                        value = if (duration > 0) {
                            (shownPosition.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
                        } else 0f,
                        onValueChange = { fraction ->
                            scrubbing = true
                            scrubValue = fraction * duration.toFloat()
                        },
                        onValueChangeFinished = {
                            onSeekTo(scrubValue.toLong())
                            scrubbing = false
                        },
                        enabled = duration > 0,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatDuration(shownPosition),
                            style = MaterialTheme.typography.labelMedium,
                            color = glass.subtleText
                        )
                        Text(
                            text = formatDuration(duration),
                            style = MaterialTheme.typography.labelMedium,
                            color = glass.subtleText
                        )
                    }
                }
            }

            item(key = "np_controls") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onToggleShuffle) {
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = "Acak",
                            tint = if (player.shuffleEnabled) FelColors.LavenderDeep
                            else glass.subtleText
                        )
                    }
                    IconButton(onClick = onPrevious) {
                        Icon(
                            imageVector = Icons.Rounded.SkipPrevious,
                            contentDescription = "Lagu sebelumnya",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    IconButton(onClick = onTogglePlayPause) {
                        Icon(
                            imageVector = if (player.isPlaying) Icons.Rounded.Pause
                            else Icons.Rounded.PlayArrow,
                            contentDescription = if (player.isPlaying) "Jeda" else "Putar",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(56.dp)
                        )
                    }
                    IconButton(onClick = onNext) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Lagu berikutnya",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    IconButton(onClick = onCycleRepeat) {
                        Icon(
                            imageVector = if (player.repeatMode == RepeatMode.ONE) {
                                Icons.Rounded.RepeatOne
                            } else Icons.Rounded.Repeat,
                            contentDescription = when (player.repeatMode) {
                                RepeatMode.OFF -> "Ulangi mati"
                                RepeatMode.ALL -> "Ulangi semua"
                                RepeatMode.ONE -> "Ulangi satu lagu"
                            },
                            tint = if (player.repeatMode != RepeatMode.OFF) {
                                FelColors.LavenderDeep
                            } else glass.subtleText
                        )
                    }
                }
            }

            item(key = "np_actions") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { onToggleFavorite(track.id) }) {
                        Icon(
                            imageVector = if (uiState.isCurrentFavorite) {
                                Icons.Rounded.Favorite
                            } else Icons.Rounded.FavoriteBorder,
                            contentDescription = if (uiState.isCurrentFavorite) {
                                "Hapus dari favorit"
                            } else "Tambah ke favorit",
                            tint = if (uiState.isCurrentFavorite) FelColors.SoftPinkDeep
                            else glass.subtleText
                        )
                    }
                    Text(
                        text = "Antrean ${player.currentIndex + 1} dari ${player.queue.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = glass.subtleText
                    )
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = "Opsi lagu",
                                tint = glass.subtleText
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            uiState.playlists.forEach { playlist ->
                                DropdownMenuItem(
                                    text = { Text("Tambah ke \"${playlist.name}\"") },
                                    onClick = {
                                        menuExpanded = false
                                        onAddToPlaylist(playlist.id, track.id)
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("Playlist baru + tambah lagu ini") },
                                onClick = {
                                    menuExpanded = false
                                    onCreatePlaylistAndAdd(track.id)
                                }
                            )
                        }
                    }
                }
            }

            itemsIndexed(
                items = player.queue,
                key = { index, queueTrack -> "queue_${index}_${queueTrack.id}" }
            ) { index, queueTrack ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPlayQueueItem(index) }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TrackCover(track = queueTrack, size = 40.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = queueTrack.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (index == player.currentIndex) {
                                FelColors.LavenderDeep
                            } else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = queueTrack.artist,
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.subtleText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = formatDuration(queueTrack.durationMs),
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.subtleText
                    )
                }
            }
        }
    }
}
