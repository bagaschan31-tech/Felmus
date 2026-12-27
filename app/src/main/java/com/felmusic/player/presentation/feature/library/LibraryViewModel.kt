package com.felmusic.player.presentation.feature.library

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@Immutable
data class LibraryFormatSpec(
    val codec: String,
    val detail: String
)

@Immutable
data class LibraryUiState(
    val supportedSpecs: List<LibraryFormatSpec> = listOf(
        LibraryFormatSpec("FLAC", "16-bit & 24-bit up to 192 kHz"),
        LibraryFormatSpec("ALAC", "Apple Lossless M4A container"),
        LibraryFormatSpec("WAV / AIFF", "Uncompressed PCM studio masters"),
        LibraryFormatSpec("MediaStore", "Automatic local folder indexing in Phase 2")
    )
)

class LibraryViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(LibraryUiState())
    val uiState: StateFlow<LibraryUiState> = _uiState.asStateFlow()
}
