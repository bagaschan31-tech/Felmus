package com.felmusic.player.data.repository

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import com.felmusic.player.data.local.MusicStore
import com.felmusic.player.data.scanner.FolderScanner
import com.felmusic.player.domain.model.Track
import com.felmusic.player.domain.model.UserPlaylist
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MusicLibraryState(
    val tracks: List<Track> = emptyList(),
    val favorites: Set<String> = emptySet(),
    val playlists: List<UserPlaylist> = emptyList(),
    val historyIds: List<String> = emptyList(),
    val folderName: String? = null,
    val hasFolder: Boolean = false,
    val isScanning: Boolean = false,
    val scanFoundCount: Int = 0,
    val scanError: String? = null
) {
    fun trackById(id: String?): Track? = tracks.firstOrNull { it.id == id }
    fun favoriteTracks(): List<Track> = tracks.filter { it.id in favorites }
    fun historyTracks(): List<Track> = historyIds.mapNotNull { trackById(it) }
    fun recentlyAdded(limit: Int = 20): List<Track> =
        tracks.sortedByDescending { it.lastModified }.take(limit)
    fun playlistTracks(playlist: UserPlaylist): List<Track> =
        playlist.trackIds.mapNotNull { trackById(it) }
}

/**
 * Single source of truth for the real local library (Phase 2).
 * Owns scanning, favorites, playlists and play history; persistence via
 * [MusicStore]. A null [context] keeps it inert for unit tests.
 */
class MusicRepository(
    private val context: Context?,
    private val store: MusicStore
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val scanner: FolderScanner? = context?.let { FolderScanner(it.applicationContext) }

    private val _state = MutableStateFlow(
        MusicLibraryState(
            favorites = store.favorites(),
            playlists = store.playlists(),
            historyIds = store.history(),
            folderName = store.folderName,
            hasFolder = store.folderUri != null
        )
    )
    val state: StateFlow<MusicLibraryState> = _state.asStateFlow()

    init {
        // Rescan the remembered folder on launch so the library is real
        // immediately, without the user picking the folder again.
        store.folderUri?.let { uriString ->
            val uri = runCatching { Uri.parse(uriString) }.getOrNull()
            if (uri != null && hasPersistedPermission(uri)) {
                scan(uri)
            } else {
                _state.update { it.copy(hasFolder = false, folderName = null) }
            }
        }
    }

    fun onFolderPicked(uri: Uri) {
        val ctx = context ?: return
        runCatching {
            ctx.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        val name = DocumentFile.fromTreeUri(ctx, uri)?.name ?: "Folder musik"
        store.folderUri = uri.toString()
        store.folderName = name
        _state.update { it.copy(hasFolder = true, folderName = name, scanError = null) }
        scan(uri)
    }

    fun rescan() {
        val uriString = store.folderUri ?: return
        runCatching { Uri.parse(uriString) }.getOrNull()?.let { scan(it) }
    }

    private fun scan(uri: Uri) {
        val activeScanner = scanner ?: return
        if (_state.value.isScanning) return
        _state.update { it.copy(isScanning = true, scanFoundCount = 0, scanError = null) }
        scope.launch {
            runCatching {
                activeScanner.scan(uri) { found ->
                    _state.update { it.copy(scanFoundCount = found) }
                }
            }.onSuccess { tracks ->
                _state.update {
                    it.copy(
                        tracks = tracks,
                        isScanning = false,
                        scanFoundCount = tracks.size,
                        scanError = if (tracks.isEmpty()) {
                            "Tidak ada file audio di folder ini. Coba folder lain."
                        } else null
                    )
                }
            }.onFailure { error ->
                _state.update {
                    it.copy(
                        isScanning = false,
                        scanError = "Gagal membaca folder: ${error.message ?: "izin mungkin dicabut"}"
                    )
                }
            }
        }
    }

    private fun hasPersistedPermission(uri: Uri): Boolean {
        val ctx = context ?: return false
        return ctx.contentResolver.persistedUriPermissions.any {
            it.uri == uri && it.isReadPermission
        }
    }

    fun toggleFavorite(trackId: String) {
        val next = _state.value.favorites.toMutableSet()
        if (!next.add(trackId)) next.remove(trackId)
        store.saveFavorites(next)
        _state.update { it.copy(favorites = next) }
    }

    fun isFavorite(trackId: String): Boolean = trackId in _state.value.favorites

    fun recordPlayed(trackId: String) {
        val next = (listOf(trackId) + _state.value.historyIds.filter { it != trackId }).take(30)
        store.saveHistory(next)
        _state.update { it.copy(historyIds = next) }
    }

    fun createPlaylist(name: String): UserPlaylist {
        val playlist = UserPlaylist(
            id = UUID.randomUUID().toString(),
            name = name.trim().ifBlank { "Playlist baru" },
            createdAt = System.currentTimeMillis()
        )
        val next = _state.value.playlists + playlist
        store.savePlaylists(next)
        _state.update { it.copy(playlists = next) }
        return playlist
    }

    fun deletePlaylist(playlistId: String) {
        val next = _state.value.playlists.filter { it.id != playlistId }
        store.savePlaylists(next)
        _state.update { it.copy(playlists = next) }
    }

    fun addToPlaylist(playlistId: String, trackId: String) {
        val next = _state.value.playlists.map { playlist ->
            if (playlist.id == playlistId && trackId !in playlist.trackIds) {
                playlist.copy(trackIds = playlist.trackIds + trackId)
            } else playlist
        }
        store.savePlaylists(next)
        _state.update { it.copy(playlists = next) }
    }

    fun removeFromPlaylist(playlistId: String, trackId: String) {
        val next = _state.value.playlists.map { playlist ->
            if (playlist.id == playlistId) {
                playlist.copy(trackIds = playlist.trackIds.filter { it != trackId })
            } else playlist
        }
        store.savePlaylists(next)
        _state.update { it.copy(playlists = next) }
    }
}
