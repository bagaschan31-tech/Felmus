package com.felmusic.player.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.felmusic.player.designsystem.components.GlassButton
import com.felmusic.player.designsystem.components.GlassCard
import com.felmusic.player.designsystem.theme.FelColors
import com.felmusic.player.designsystem.theme.FelMusicThemeTokens
import com.felmusic.player.domain.model.Track
import com.felmusic.player.domain.model.UserPlaylist
import java.io.File

fun formatDuration(durationMs: Long): String {
    if (durationMs <= 0L) return "--:--"
    val totalSeconds = durationMs / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return if (minutes >= 60) {
        String.format("%d:%02d:%02d", minutes / 60, minutes % 60, seconds)
    } else {
        String.format("%d:%02d", minutes, seconds)
    }
}

@Composable
fun TrackCover(
    track: Track?,
    size: Dp = 52.dp,
    modifier: Modifier = Modifier
) {
    val glass = FelMusicThemeTokens.glassColors
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.linearGradient(
                    listOf(FelColors.Lavender, FelColors.SoftPink, FelColors.BabyBlue)
                )
            )
            .border(1.dp, glass.glassBorderHighlight, RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        val coverPath = track?.coverPath
        if (coverPath != null) {
            AsyncImage(
                model = File(coverPath),
                contentDescription = "Sampul ${track.title}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.MusicNote,
                contentDescription = null,
                tint = FelColors.LavenderDeep,
                modifier = Modifier.size(size * 0.45f)
            )
        }
    }
}

@Composable
fun QualityBadge(label: String, modifier: Modifier = Modifier) {
    val glass = FelMusicThemeTokens.glassColors
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(glass.chipFill)
            .border(0.8.dp, glass.glassBorderHighlight, RoundedCornerShape(999.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = glass.subtleText,
            maxLines = 1
        )
    }
}

/**
 * One real track row: tap to play, heart to favorite, overflow menu to
 * add to a user playlist. Every visible control is wired.
 */
@Composable
fun TrackRow(
    track: Track,
    isCurrent: Boolean,
    isPlaying: Boolean,
    isFavorite: Boolean,
    playlists: List<UserPlaylist>,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToPlaylist: (playlistId: String) -> Unit,
    onCreatePlaylistAndAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = FelMusicThemeTokens.glassColors
    var menuExpanded by remember { mutableStateOf(false) }

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        tintColor = if (isCurrent) FelColors.Lavender else null,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        onClick = onPlay
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                TrackCover(track = track)
                if (isCurrent) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(FelColors.LavenderDeep.copy(alpha = 0.85f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.GraphicEq
                            else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "Sedang diputar" else "Dijeda",
                            tint = androidx.compose.ui.graphics.Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${track.artist} · ${track.album}",
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.subtleText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    QualityBadge(label = track.qualityLabel)
                    Text(
                        text = formatDuration(track.durationMs),
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.subtleText
                    )
                }
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Favorite
                    else Icons.Rounded.FavoriteBorder,
                    contentDescription = if (isFavorite) "Hapus dari favorit"
                    else "Tambah ke favorit",
                    tint = if (isFavorite) FelColors.SoftPinkDeep else glass.subtleText
                )
            }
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
                    playlists.forEach { playlist ->
                        DropdownMenuItem(
                            text = { Text("Tambah ke \"${playlist.name}\"") },
                            onClick = {
                                menuExpanded = false
                                onAddToPlaylist(playlist.id)
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("Playlist baru + tambah lagu ini") },
                        onClick = {
                            menuExpanded = false
                            onCreatePlaylistAndAdd()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyLibraryCard(
    isScanning: Boolean,
    scanFoundCount: Int,
    scanError: String?,
    hasFolder: Boolean,
    onPickFolder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = FelMusicThemeTokens.glassColors
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        tintColor = FelColors.BabyBlue
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(
                imageVector = Icons.Rounded.FolderOpen,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = when {
                    isScanning -> "Memindai folder… $scanFoundCount file ditemukan"
                    hasFolder -> "Belum ada lagu yang terbaca"
                    else -> "Pilih folder musikmu"
                },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = scanError ?: "FelMusic memutar file lokal dari folder pilihanmu " +
                    "(FLAC, MP3, M4A, OGG, OPUS, WAV). Tanpa akun, tanpa internet.",
                style = MaterialTheme.typography.bodyMedium,
                color = glass.subtleText
            )
            if (!isScanning) {
                GlassButton(onClick = onPickFolder, accentColor = FelColors.BabyBlue) {
                    Text(if (hasFolder) "Ganti Folder Musik" else "Pilih Folder Musik")
                }
            }
        }
    }
}
