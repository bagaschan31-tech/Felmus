package com.felmusic.player.domain.model

import androidx.compose.runtime.Immutable

/**
 * A real audio file found by scanning the user-picked folder (Phase 2).
 * [id] is the SAF document URI string, which is also the playback identity.
 * Quality fields are only filled when actually read from the file
 * (FLAC STREAMINFO / WAV fmt chunk / MediaMetadataRetriever) — never guessed.
 */
@Immutable
data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val formatLabel: String,
    val sampleRateHz: Int? = null,
    val bitDepth: Int? = null,
    val bitrateKbps: Int? = null,
    val coverPath: String? = null,
    val lastModified: Long = 0L,
    val sizeBytes: Long = 0L
) {
    /** Honest quality badge, e.g. "FLAC · 24-bit · 96 kHz" or just "MP3 · 320 kbps". */
    val qualityLabel: String
        get() {
            val parts = mutableListOf(formatLabel)
            bitDepth?.let { parts += "$it-bit" }
            sampleRateHz?.let { hz ->
                parts += if (hz % 1000 == 0) "${hz / 1000} kHz"
                else String.format(java.util.Locale.US, "%.1f kHz", hz / 1000.0)
            }
            if (bitDepth == null && sampleRateHz == null) {
                bitrateKbps?.let { parts += "$it kbps" }
            }
            return parts.joinToString(" · ")
        }
}

@Immutable
data class UserPlaylist(
    val id: String,
    val name: String,
    val trackIds: List<String> = emptyList(),
    val createdAt: Long = 0L
)
