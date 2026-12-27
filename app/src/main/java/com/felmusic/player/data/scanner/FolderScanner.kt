package com.felmusic.player.data.scanner

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import androidx.documentfile.provider.DocumentFile
import com.felmusic.player.domain.model.Track
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Recursive SAF folder scanner (Phase 2). Reads real metadata with
 * [MediaMetadataRetriever]; FLAC sample rate / bit depth come from the
 * STREAMINFO block and WAV values from the fmt chunk, so quality badges
 * are measured, never claimed. Embedded covers are cached to files.
 */
class FolderScanner(private val context: Context) {

    suspend fun scan(treeUri: Uri, onProgress: (found: Int) -> Unit = {}): List<Track> =
        withContext(Dispatchers.IO) {
            val root = DocumentFile.fromTreeUri(context, treeUri)
                ?: return@withContext emptyList()
            val files = mutableListOf<DocumentFile>()
            val stack = ArrayDeque<DocumentFile>()
            stack.add(root)
            while (stack.isNotEmpty() && files.size < MAX_FILES) {
                val dir = stack.removeLast()
                val children = runCatching { dir.listFiles() }.getOrDefault(emptyArray())
                for (child in children) {
                    when {
                        child.isDirectory -> stack.add(child)
                        child.isFile && isAudio(child.name) -> {
                            files += child
                            if (files.size % 25 == 0) onProgress(files.size)
                        }
                    }
                }
            }
            onProgress(files.size)
            files.mapNotNull { file -> readTrack(file) }
                .sortedWith(compareBy({ it.artist.lowercase() }, { it.album.lowercase() }, { it.title.lowercase() }))
        }

    private fun readTrack(file: DocumentFile): Track? {
        val name = file.name ?: return null
        val uri = file.uri
        val format = formatLabel(name)
        var title: String? = null
        var artist: String? = null
        var album: String? = null
        var durationMs = 0L
        var bitrateKbps: Int? = null
        var sampleRateHz: Int? = null
        var coverPath: String? = null

        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
            artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                ?: retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUMARTIST)
            album = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
            durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 0L
            bitrateKbps = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)
                ?.toIntOrNull()?.let { it / 1000 }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                sampleRateHz = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_SAMPLERATE)
                    ?.toIntOrNull()?.takeIf { it > 0 }
            }
            retriever.embeddedPicture?.let { bytes ->
                coverPath = cacheCover(uri.toString(), bytes)
            }
        } catch (_: Exception) {
            // Unreadable metadata: fall back to the file name below.
        } finally {
            runCatching { retriever.release() }
        }

        var bitDepth: Int? = null
        when (format) {
            "FLAC" -> parseFlacStreamInfo(uri)?.let { (rate, depth) ->
                sampleRateHz = rate
                bitDepth = depth
            }
            "WAV" -> parseWavFmt(uri)?.let { (rate, depth) ->
                sampleRateHz = rate
                bitDepth = depth
            }
        }

        val fallbackTitle = name.substringBeforeLast('.').replace('_', ' ').trim()
        return Track(
            id = uri.toString(),
            title = title?.takeIf { it.isNotBlank() } ?: fallbackTitle.ifBlank { name },
            artist = artist?.takeIf { it.isNotBlank() } ?: "Artis tidak diketahui",
            album = album?.takeIf { it.isNotBlank() } ?: "Album tidak diketahui",
            durationMs = durationMs,
            formatLabel = format,
            sampleRateHz = sampleRateHz,
            bitDepth = bitDepth,
            bitrateKbps = bitrateKbps?.takeIf { it > 0 },
            coverPath = coverPath,
            lastModified = runCatching { file.lastModified() }.getOrDefault(0L),
            sizeBytes = runCatching { file.length() }.getOrDefault(0L)
        )
    }

    private fun cacheCover(trackId: String, bytes: ByteArray): String? = runCatching {
        val dir = File(context.cacheDir, "covers").apply { mkdirs() }
        val file = File(dir, "${trackId.hashCode().toUInt().toString(16)}.jpg")
        if (!file.exists() || file.length() == 0L) file.writeBytes(bytes)
        file.absolutePath
    }.getOrNull()

    /** FLAC: "fLaC" + first metadata block (STREAMINFO, 34 bytes). */
    private fun parseFlacStreamInfo(uri: Uri): Pair<Int, Int>? = runCatching {
        context.contentResolver.openInputStream(uri)?.use { input ->
            val header = ByteArray(4 + 4 + 34)
            var read = 0
            while (read < header.size) {
                val n = input.read(header, read, header.size - read)
                if (n <= 0) break
                read += n
            }
            if (read < header.size) return@use null
            if (String(header, 0, 4, Charsets.US_ASCII) != "fLaC") return@use null
            val blockType = header[4].toInt() and 0x7F
            if (blockType != 0) return@use null
            // STREAMINFO starts at offset 8; sample rate is 20 bits at byte 10,
            // channels 3 bits, then bits-per-sample 5 bits.
            val b10 = header[18].toInt() and 0xFF
            val b11 = header[19].toInt() and 0xFF
            val b12 = header[20].toInt() and 0xFF
            val b13 = header[21].toInt() and 0xFF
            val sampleRate = (b10 shl 12) or (b11 shl 4) or (b12 shr 4)
            val bitDepth = (((b12 and 0x01) shl 4) or (b13 shr 4)) + 1
            if (sampleRate <= 0 || bitDepth <= 1) null else sampleRate to bitDepth
        }
    }.getOrNull()

    /** WAV: RIFF header, fmt chunk carries sample rate + bits per sample. */
    private fun parseWavFmt(uri: Uri): Pair<Int, Int>? = runCatching {
        context.contentResolver.openInputStream(uri)?.use { input ->
            val bytes = ByteArray(512)
            var read = 0
            while (read < bytes.size) {
                val n = input.read(bytes, read, bytes.size - read)
                if (n <= 0) break
                read += n
            }
            if (read < 44) return@use null
            if (String(bytes, 0, 4, Charsets.US_ASCII) != "RIFF") return@use null
            var offset = 12
            while (offset + 8 <= read) {
                val chunkId = String(bytes, offset, 4, Charsets.US_ASCII)
                val chunkSize = leInt(bytes, offset + 4)
                if (chunkId == "fmt " && offset + 8 + 16 <= read) {
                    val sampleRate = leInt(bytes, offset + 8 + 4)
                    val bitDepth = leShort(bytes, offset + 8 + 14)
                    return@use if (sampleRate > 0 && bitDepth > 0) sampleRate to bitDepth else null
                }
                if (chunkSize < 0) break
                offset += 8 + chunkSize + (chunkSize % 2)
            }
            null
        }
    }.getOrNull()

    private fun leInt(bytes: ByteArray, offset: Int): Int =
        (bytes[offset].toInt() and 0xFF) or
            ((bytes[offset + 1].toInt() and 0xFF) shl 8) or
            ((bytes[offset + 2].toInt() and 0xFF) shl 16) or
            ((bytes[offset + 3].toInt() and 0xFF) shl 24)

    private fun leShort(bytes: ByteArray, offset: Int): Int =
        (bytes[offset].toInt() and 0xFF) or ((bytes[offset + 1].toInt() and 0xFF) shl 8)

    companion object {
        private const val MAX_FILES = 5000
        private val AUDIO_EXTENSIONS = setOf(
            "flac", "mp3", "m4a", "aac", "ogg", "opus", "wav", "alac", "aiff", "wma"
        )

        fun isAudio(name: String?): Boolean =
            name?.substringAfterLast('.', "")?.lowercase() in AUDIO_EXTENSIONS

        fun formatLabel(name: String): String =
            when (name.substringAfterLast('.', "").lowercase()) {
                "flac" -> "FLAC"
                "mp3" -> "MP3"
                "m4a", "alac" -> "M4A"
                "aac" -> "AAC"
                "ogg" -> "OGG"
                "opus" -> "OPUS"
                "wav" -> "WAV"
                "aiff" -> "AIFF"
                "wma" -> "WMA"
                else -> "AUDIO"
            }
    }
}
